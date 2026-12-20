package com.majruszlibrary.modhelper;

import com.majruszlibrary.platform.Side;

import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Scanner;
import java.util.function.Predicate;
import java.util.stream.Stream;

class ClassFinder {
    final List< Class< ? > > classes = new ArrayList<>();
    final ModHelper helper;

    public ClassFinder( ModHelper helper ) {
        this.helper = helper;
    }

    public void findClasses() {
        this.addUnique( this.findClassesInClasspath() );
        if( this.classes.isEmpty() ) {
            throw new IllegalStateException( "ClassFinder did not find any classes for mod: " + this.helper.getModId() );
        }
    }

    public < Type > Type getInstance( Predicate< Class< ? > > predicate ) {
        return ( Type )this.getInstances( predicate ).get( 0 );
    }

    public List< ? > getInstances( Predicate< Class< ? > > predicate ) {
        return this.classes.stream()
                .filter( predicate )
                .map( clazz->{
                    try {
                        return clazz.getConstructor().newInstance();
                    } catch( Exception exception ) {
                        return null;
                    }
                } )
                .toList();
    }

    private List< Class< ? > > findClassesInClasspath() {
        List< Class< ? > > result = new ArrayList<>();
        String rootPath = "com/%s".formatted( this.helper.getModId() );
        String rootPackage = "com.%s".formatted( this.helper.getModId() );
        try {
            Enumeration< URL > resources = this.getClass().getClassLoader().getResources( rootPath );
            while( resources.hasMoreElements() ) {
                URL url = resources.nextElement();
                URI uri = url.toURI();
                if( "jar".equals( uri.getScheme() ) ) {
                    FileSystem fs;
                    boolean created = false;
                    try {
                        fs = FileSystems.getFileSystem( uri );
                    } catch( FileSystemNotFoundException exception ) {
                        fs = FileSystems.newFileSystem( uri, Collections.emptyMap() );
                        created = true;
                    }
                    try {
                        result.addAll( this.scanPath( fs.getPath( rootPath ), rootPackage ) );
                    } finally {
                        if( created ) {
                            fs.close();
                        }
                    }
                } else {
                    result.addAll( this.scanPath( Path.of( uri ), rootPackage ) );
                }
            }
        } catch( Exception exception ) {
            this.helper.logError( "Failed to scan classes for %s: %s", this.helper.getModId(), exception.toString() );
        }

        return result;
    }

    private List< Class< ? > > scanPath( Path root, String rootPackage ) {
        List< Class< ? > > result = new ArrayList<>();
        if( !Files.exists( root ) ) {
            return result;
        }

        try( Stream< Path > stream = Files.walk( root ) ) {
            stream.filter( Files::isRegularFile )
                    .filter( path->path.toString().endsWith( ".class" ) )
                    .forEach( path->{
                        String relative = root.relativize( path ).toString().replace( '\\', '.' ).replace( '/', '.' );
                        String className = "%s.%s".formatted( rootPackage, relative.substring( 0, relative.length() - 6 ) );
                        try {
                            Class< ? > clazz = this.tryToLoad( className );
                            if( clazz != null ) {
                                result.add( clazz );
                            }
                        } catch( Exception exception ) {
                            this.helper.logError( "Failed to load class %s: %s", className, exception.toString() );
                        }
                    } );
        } catch( Exception exception ) {
            this.helper.logError( "Failed to walk path %s: %s", root.toString(), exception.toString() );
        }

        return result;
    }

    private Class< ? > tryToLoad( String name ) throws ClassNotFoundException {
        if( name.contains( "mixin" ) ) {
            return null;
        }

        if( Side.isDedicatedServer() ) {
            InputStream stream = this.getClass().getClassLoader().getResourceAsStream( "%s.class".formatted( name.replace( ".", "/" ) ) );
            if( stream != null ) {
                String bytes = new Scanner( stream ).useDelimiter( "\\A" ).next();
                int startIdx = bytes.indexOf( ".java" );
                int endIdx = bytes.indexOf( "(", startIdx );
                endIdx = bytes.indexOf( ")", endIdx );
                if( startIdx != -1 && endIdx == -1 ) {
                    endIdx = bytes.length();
                }
                if( startIdx < endIdx && !Side.canLoadClassOnServer( bytes.substring( startIdx, endIdx ) ) ) {
                    return null;
                }
            }
        }

        return Class.forName( name );
    }

    private void addUnique( List< Class< ? > > classes ) {
        this.classes.addAll( classes.stream().filter( clazz->!this.classes.contains( clazz ) ).toList() );
    }
}
