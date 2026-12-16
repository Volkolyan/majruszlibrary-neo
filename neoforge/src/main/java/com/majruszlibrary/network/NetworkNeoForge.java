package com.majruszlibrary.network;

import com.majruszlibrary.data.Serializables;
import com.majruszlibrary.modhelper.DataNeoForge;
import com.majruszlibrary.modhelper.ModHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class NetworkNeoForge implements INetworkPlatform {
    final String protocolVersion = "1";
    final Map< NetworkObject< ? >, CustomPacketPayload.Type< ? > > types = new ConcurrentHashMap<>();

    @Override
    public void register( ModHelper helper, List< NetworkObject< ? > > objects ) {
        IEventBus modEventBus = DataNeoForge.getEventBus( helper.getModId() );
        if( modEventBus == null ) {
            return;
        }

        for( NetworkObject< ? > object : objects ) {
            this.types.put( object, new CustomPacketPayload.Type<>( object.id ) );
        }

        modEventBus.addListener( ( final RegisterPayloadHandlersEvent event )->{
            PayloadRegistrar registrar = event.registrar( this.protocolVersion );
            objects.forEach( object->this.registerObject( registrar, object ) );
        } );
    }

    @Override
    public < Type > void sendToServer( NetworkObject< Type > object, Type message ) {
        CustomPacketPayload.Type< Payload< Type > > type = this.getType( object );
        if( type != null ) {
            PacketDistributor.sendToServer( new Payload<>( type, message ) );
        }
    }

    @Override
    public < Type > void sendToClients( NetworkObject< Type > object, Type message, List< ServerPlayer > players ) {
        CustomPacketPayload.Type< Payload< Type > > type = this.getType( object );
        if( type != null ) {
            Payload< Type > payload = new Payload<>( type, message );
            players.forEach( player->PacketDistributor.sendToPlayer( player, payload ) );
        }
    }

    @SuppressWarnings( "unchecked" )
    private < Type > CustomPacketPayload.Type< Payload< Type > > getType( NetworkObject< Type > object ) {
        return ( CustomPacketPayload.Type< Payload< Type > > )this.types.get( object );
    }

    private < Type > void registerObject( PayloadRegistrar registrar, NetworkObject< Type > object ) {
        CustomPacketPayload.Type< Payload< Type > > type = this.getType( object );
        StreamCodec< RegistryFriendlyByteBuf, Payload< Type > > codec = StreamCodec.of(
                ( buffer, payload )->Serializables.write( payload.message(), buffer ),
                buffer->new Payload<>( type, Serializables.read( object.instance.get(), buffer ) )
        );

        registrar.playBidirectional( type, codec, ( Payload< Type > payload, IPayloadContext context )->{
            context.enqueueWork( ()->{
                if( context.player() instanceof ServerPlayer sender ) {
                    object.broadcastOnServer( payload.message(), sender );
                } else {
                    object.broadcastOnClient( payload.message() );
                }
            } );
        } );
    }

    private record Payload< Type >( CustomPacketPayload.Type< Payload< Type > > payloadType, Type message ) implements CustomPacketPayload {
        @Override
        public CustomPacketPayload.Type< ? extends CustomPacketPayload > type() {
            return this.payloadType;
        }
    }
}
