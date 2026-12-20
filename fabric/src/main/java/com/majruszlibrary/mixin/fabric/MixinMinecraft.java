package com.majruszlibrary.mixin.fabric;

import com.majruszlibrary.events.OnGameInitialized;
import com.majruszlibrary.events.base.Events;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin( Minecraft.class )
public abstract class MixinMinecraft {
    @Inject(
            at = @At( "HEAD" ),
            method = "onGameLoadFinished (Lnet/minecraft/client/Minecraft$GameLoadCookie;)V"
    )
    private void onGameLoadFinished( @Coerce Object cookie, CallbackInfo callback ) {
        Events.dispatch( new OnGameInitialized() );
    }
}
