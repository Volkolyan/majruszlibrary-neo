package com.majruszlibrary.network;

import com.majruszlibrary.data.Serializables;
import com.majruszlibrary.modhelper.ModHelper;
import com.majruszlibrary.platform.Side;
import io.netty.buffer.Unpooled;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NetworkFabric implements INetworkPlatform {
    private static final Map< NetworkObject< ? >, CustomPacketPayload.Type< WrappedPayload > > TYPES = new HashMap<>();

    @Override
    public void register( ModHelper helper, List< NetworkObject< ? > > objects ) {
        objects.forEach( this::registerPayload );
        Side.runOnClient( ()->()->objects.forEach( this::registerClientReceiver ) );
    }

    @Override
    public < Type > void sendToServer( NetworkObject< Type > object, Type message ) {
        ClientPlayNetworking.send( this.createPayload( object, message ) );
    }

    @Override
    public < Type > void sendToClients( NetworkObject< Type > object, Type message, List< ServerPlayer > players ) {
        WrappedPayload payload = this.createPayload( object, message );
        players.forEach( player->ServerPlayNetworking.send( player, payload ) );
    }

    private < Type > void registerPayload( NetworkObject< Type > object ) {
        CustomPacketPayload.Type< WrappedPayload > type = new CustomPacketPayload.Type<>( object.id );
        TYPES.put( object, type );
        StreamCodec< FriendlyByteBuf, WrappedPayload > codec = StreamCodec.of(
                ( buf, payload )->buf.writeBytes( payload.data().copy() ),
                buf->{
                    byte[] bytes = new byte[ buf.readableBytes() ];
                    buf.readBytes( bytes );
                    return new WrappedPayload( type, new FriendlyByteBuf( Unpooled.wrappedBuffer( bytes ) ) );
                }
        );

        PayloadTypeRegistry.playC2S().register( type, codec );
        PayloadTypeRegistry.playS2C().register( type, codec );

        ServerPlayNetworking.registerGlobalReceiver( type, ( payload, context )->{
            Type message = Serializables.read( object.instance.get(), payload.data() );
            context.server().execute( ()->object.broadcastOnServer( message, context.player() ) );
        } );
    }

    @Environment( EnvType.CLIENT )
    private < Type > void registerClientReceiver( NetworkObject< Type > object ) {
        CustomPacketPayload.Type< WrappedPayload > type = TYPES.get( object );
        ClientPlayNetworking.registerGlobalReceiver( type, ( payload, context )->{
            Type message = Serializables.read( object.instance.get(), payload.data() );
            context.client().execute( ()->object.broadcastOnClient( message ) );
        } );
    }

    private < Type > WrappedPayload createPayload( NetworkObject< Type > object, Type message ) {
        FriendlyByteBuf buf = new FriendlyByteBuf( Unpooled.buffer() );
        Serializables.write( message, buf );
        return new WrappedPayload( TYPES.get( object ), buf );
    }

    private record WrappedPayload( CustomPacketPayload.Type< WrappedPayload > payloadType, FriendlyByteBuf data ) implements CustomPacketPayload {
        @Override
        public Type< ? extends CustomPacketPayload > type() {
            return this.payloadType;
        }
    }
}
