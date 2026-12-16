package com.majruszlibrary.events;

import com.majruszlibrary.events.base.Events;
import com.mojang.datafixers.util.Pair;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber( value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD )
public class OnGuiOverlaysRegisteredForge {
	@SubscribeEvent
	public static void registerGui( RegisterGuiOverlaysEvent event ) {
		for( Pair< String, OnGuiOverlaysRegistered.Renderer > pair : Events.dispatch( new OnGuiOverlaysRegistered() ).getRenderers() ) {
			event.registerBelowAll( pair.getFirst(), new IGuiOverlay() {
				@Override
				public void render( ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight ) {
					pair.getSecond().render( graphics, partialTick, screenWidth, screenHeight );
				}
			} );
		}
	}
}
