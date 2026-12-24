package com.majruszlibrary.mixin;

import com.majruszlibrary.events.OnLootingLevelGet;
import com.majruszlibrary.events.base.Events;
import com.majruszlibrary.item.CustomEnchantment;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.stream.Stream;

@Mixin( EnchantmentHelper.class )
public abstract class MixinEnchantmentHelper {
    @Inject(
            at = @At( "RETURN" ),
            cancellable = true,
            method = "getItemEnchantmentLevel(Lnet/minecraft/core/Holder;Lnet/minecraft/world/item/ItemStack;)I"
    )
    private static void getItemEnchantmentLevel( Holder< Enchantment > enchantment, ItemStack itemStack, CallbackInfoReturnable< Integer > callback ) {
        if( !CustomEnchantment.isEnabled( enchantment ) ) {
            callback.setReturnValue( 0 );
        }
    }

    @Inject(
            at = @At( "RETURN" ),
            cancellable = true,
            method = "getEnchantmentLevel(Lnet/minecraft/core/Holder;Lnet/minecraft/world/entity/LivingEntity;)I"
    )
    private static void getEnchantmentLevel( Holder< Enchantment > enchantment, LivingEntity entity, CallbackInfoReturnable< Integer > callback ) {
        if( !CustomEnchantment.isEnabled( enchantment ) ) {
            callback.setReturnValue( 0 );
            return;
        }
        if( enchantment.is( Enchantments.LOOTING ) ) {
            callback.setReturnValue( Events.dispatch( new OnLootingLevelGet( entity, callback.getReturnValue() ) ).getLootingLevel() );
        }
    }

    @Inject(
            at = @At( "RETURN" ),
            cancellable = true,
            method = "getAvailableEnchantmentResults(ILnet/minecraft/world/item/ItemStack;Ljava/util/stream/Stream;)Ljava/util/List;"
    )
    private static void getAvailableEnchantmentResults( int level, ItemStack itemStack, Stream< Holder< Enchantment > > possibleEnchantments, CallbackInfoReturnable< List< EnchantmentInstance > > callback ) {
        List< EnchantmentInstance > filtered = callback.getReturnValue().stream()
                .filter( instance->CustomEnchantment.isEnabled( instance.enchantment ) )
                .collect( java.util.stream.Collectors.toCollection( java.util.ArrayList::new ) );
        callback.setReturnValue( filtered );
    }
}
