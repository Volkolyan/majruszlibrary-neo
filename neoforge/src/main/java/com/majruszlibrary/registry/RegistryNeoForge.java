package com.majruszlibrary.registry;

import com.majruszlibrary.annotation.Dist;
import com.majruszlibrary.annotation.OnlyIn;
import com.majruszlibrary.modhelper.DataNeoForge;
import com.majruszlibrary.platform.Side;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.brewing.IBrewingRecipe;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jetbrains.annotations.NotNull;


import java.nio.file.Path;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Supplier;

public class RegistryNeoForge implements IRegistryPlatform {
    @Override
    public < Type > void register( RegistryGroup< Type > group ) {
        DataNeoForge data = group.helper.getData( DataNeoForge.class );
        IEventBus modEventBus = DataNeoForge.getEventBus( group.helper.getModId() );
        data.lastDeferredRegister = DeferredRegister.create( group.registry.key(), group.helper.getModId() );
        if( modEventBus != null ) {
            data.lastDeferredRegister.register( modEventBus );
        }
    }

    @Override
    public < Type > void register( RegistryObject< Type > object ) {
        DataNeoForge data = object.group.helper.getData( DataNeoForge.class );
        @SuppressWarnings( "unchecked" )
        DeferredRegister< Type > deferredRegister = ( DeferredRegister< Type > )data.lastDeferredRegister;
        DeferredHolder< Type, Type > holder = deferredRegister.register( object.id, object.newInstance );
        object.set( holder, holder::isBound );
    }

    @Override
    public void register( com.majruszlibrary.modhelper.ModHelper helper, RegistryCallbacks callbacks ) {
        String modId = helper.getModId();
        IEventBus eventBus = DataNeoForge.getEventBus( modId );
        if( eventBus == null ) {
            return;
        }

        eventBus.addListener( ( final RegisterEvent event )->{
            if( event.getRegistryKey().equals( Registries.TRIGGER_TYPE ) ) {
                AtomicInteger index = new AtomicInteger( 0 );
                callbacks.execute( Custom.Advancements.class, new Custom.Advancements() {
                    @Override
                    public < Type extends net.minecraft.advancements.CriterionTrigger< ? > > void register( Type trigger ) {
                        String name = index.getAndIncrement() == 0 ? "basic_trigger" : "basic_trigger_" + index.get();
                        event.register( Registries.TRIGGER_TYPE, ResourceLocation.fromNamespaceAndPath( modId, name ), ()->trigger );
                    }
                } );

            }
        } );


        NeoForge.EVENT_BUS.addListener( ( final RegisterBrewingRecipesEvent event )->{
            callbacks.execute( Custom.PotionRecipe.class, new Custom.PotionRecipe() {
                @Override
                public void register( Supplier< ? extends Potion > input, Supplier< ? extends Item > item, Supplier< ? extends Potion > output ) {
                    Holder< Potion > inputHolder = BuiltInRegistries.POTION.wrapAsHolder( input.get() );
                    Holder< Potion > outputHolder = BuiltInRegistries.POTION.wrapAsHolder( output.get() );
                    event.getBuilder().addRecipe( new IBrewingRecipe() {
                        @Override
                        public boolean isInput( ItemStack itemStack ) {
                            PotionContents contents = itemStack.get( DataComponents.POTION_CONTENTS );
                            return contents != null && contents.is( inputHolder );
                        }

                        @Override
                        public boolean isIngredient( ItemStack itemStack ) {
                            return Ingredient.of( item.get() ).test( itemStack );
                        }

                        @Override
                        public ItemStack getOutput( ItemStack inputStack, ItemStack ingredient ) {
                            return this.isInput( inputStack ) && this.isIngredient( ingredient )
                                    ? PotionContents.createItemStack( inputStack.getItem(), outputHolder )
                                    : ItemStack.EMPTY;
                        }
                    } );
                }
            } );
        } );

        eventBus.addListener( ( EntityAttributeCreationEvent event )->{
            callbacks.execute( Custom.Attributes.class, event::put );
        } );

        eventBus.addListener( ( final RegisterSpawnPlacementsEvent event )->{
            callbacks.execute( Custom.SpawnPlacements.class, new Custom.SpawnPlacements() {
                @Override
                public < Type extends Mob > void register( EntityType< Type > entityType, SpawnPlacementType type, Heightmap.Types heightmap,
                                                           SpawnPlacements.SpawnPredicate< Type > predicate
                ) {
                    event.register( entityType, type, heightmap, predicate, RegisterSpawnPlacementsEvent.Operation.AND );
                }
            } );
        } );

        Side.runOnClient( ()->()->{
            eventBus.addListener( ( final FMLClientSetupEvent event )->{
                callbacks.execute( Custom.ItemProperties.class, ItemProperties::register );
                callbacks.execute( Custom.Renderers.class, EntityRenderers::register );
            } );
            eventBus.addListener( ( final EntityRenderersEvent.RegisterLayerDefinitions event )->{
                callbacks.execute( Custom.ModelLayers.class, event::registerLayerDefinition );
            } );
            eventBus.addListener( ( final RegisterParticleProvidersEvent event )->{
                System.out.println( "[DEBUG-PARTICLES] RegisterParticleProvidersEvent fired for mod: " + modId );
                callbacks.execute( Custom.Particles.class, new CustomParticles( event ) );
            } );
            eventBus.addListener( ( final net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item event )->{
                for( Item item : BuiltInRegistries.ITEM ) {
                    if( com.majruszlibrary.events.base.Events.dispatch( new com.majruszlibrary.events.OnItemRenderColorsGet( new ItemStack( item ) ) ).hasColorsDefined() ) {
                        event.register( ( itemStack, layerIdx )->{
                            com.majruszlibrary.events.OnItemRenderColorsGet data = com.majruszlibrary.events.base.Events.dispatch( new com.majruszlibrary.events.OnItemRenderColorsGet( itemStack ) );
                            return data.hasColorsDefined() ? data.toItemColor().getColor( itemStack, layerIdx ) : 0xffffffff;
                        }, item );
                    }
                }
            } );
        } );
    }

    @Override
    public IAccessor< Item > getItems() {
        return new Accessor<>( BuiltInRegistries.ITEM );
    }

    @Override
    public IAccessor< MobEffect > getEffects() {
        return new Accessor<>( BuiltInRegistries.MOB_EFFECT );
    }

    @Override
    public IAccessor< Enchantment > getEnchantments() {
        return null;
    }

    @Override
    public IAccessor< EntityType< ? > > getEntityTypes() {
        return new Accessor<>( BuiltInRegistries.ENTITY_TYPE );
    }

    @Override
    public IAccessor< SoundEvent > getSoundEvents() {
        return new Accessor<>( BuiltInRegistries.SOUND_EVENT );
    }

    @Override
    public Path getConfigPath() {
        return FMLPaths.CONFIGDIR.get();
    }

    private static class Accessor< Type > implements IAccessor< Type > {
        private final Registry< Type > registry;

        public Accessor( Registry< Type > registry ) {
            this.registry = registry;
        }

        @Override
        public ResourceLocation getId( Type value ) {
            return this.registry.getKey( value );
        }

        @Override
        public Type get( ResourceLocation id ) {
            return this.registry.get( id );
        }

        @Override
        public Iterable< Type > get() {
            return this.registry;
        }

        @Override
        public Holder< Type > getHolder( Type value ) {
            return this.registry.wrapAsHolder( value );
        }

        @Override
        public @NotNull Iterator< Type > iterator() {
            return this.registry.iterator();
        }
    }

    @OnlyIn( Dist.CLIENT )
    private static class CustomParticles implements Custom.Particles {
        final RegisterParticleProvidersEvent event;

        public CustomParticles( final RegisterParticleProvidersEvent event ) {
            this.event = event;
        }

        @Override
        public < Type extends ParticleOptions > void register( ParticleType< Type > type, Function< SpriteSet, ParticleProvider< Type > > factory ) {

            this.event.registerSpriteSet( type, factory::apply );

        }
    }
}

