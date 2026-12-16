package com.majruszlibrary.mixin;

import com.majruszlibrary.events.OnLootingLevelGet;
import com.majruszlibrary.events.base.Events;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin( EnchantmentHelper.class )
public abstract class MixinEnchantmentHelper {
    @Inject(
            at = @At( "RETURN" ),
            cancellable = true,
            method = "getEnchantmentLevel (Lnet/minecraft/core/Holder;Lnet/minecraft/world/entity/LivingEntity;)I"
    )
    private static void getEnchantmentLevel( Holder< Enchantment > enchantment, LivingEntity entity, CallbackInfoReturnable< Integer > callback ) {
        if( enchantment.is( Enchantments.LOOTING ) ) {
            callback.setReturnValue( Events.dispatch( new OnLootingLevelGet( entity, callback.getReturnValue() ) ).getLootingLevel() );
        }
    }
}
