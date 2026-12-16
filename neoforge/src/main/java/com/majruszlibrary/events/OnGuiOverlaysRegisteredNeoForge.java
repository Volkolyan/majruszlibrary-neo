package com.majruszlibrary.events;

import com.majruszlibrary.events.base.Events;
import com.mojang.datafixers.util.Pair;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

@EventBusSubscriber( value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD )
public class OnGuiOverlaysRegisteredNeoForge {
    @SubscribeEvent
    public static void registerGui( RegisterGuiLayersEvent event ) {
        for( Pair< String, OnGuiOverlaysRegistered.Renderer > pair : Events.dispatch( new OnGuiOverlaysRegistered() ).getRenderers() ) {
            event.registerBelowAll( ResourceLocation.parse( pair.getFirst() ), new LayeredDraw.Layer() {
                @Override
                public void render( GuiGraphics graphics, DeltaTracker deltaTracker ) {
                    pair.getSecond().render( graphics, deltaTracker.getGameTimeDeltaPartialTick( true ), graphics.guiWidth(), graphics.guiHeight() );
                }
            } );
        }
    }
}
