package com.majruszlibrary.events;

import com.majruszlibrary.events.base.Events;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber( value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD )
public class OnGameInitializedForge {
	@SubscribeEvent
	public static void initialize( FMLClientSetupEvent event ) {
		event.enqueueWork( ()->Events.dispatch( new OnGameInitialized() ) );
	}
}
