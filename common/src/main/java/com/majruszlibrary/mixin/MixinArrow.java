package com.majruszlibrary.mixin;

import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin( Arrow.class )
public abstract class MixinArrow extends MixinProjectile {
    @Inject(
            at = @At( "RETURN" ),
            method = "<init> (Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)V"
    )
    private void initFromShooter( net.minecraft.world.level.Level level, net.minecraft.world.entity.LivingEntity shooter, ItemStack pickupItemStack, ItemStack firedFromWeapon, CallbackInfo callback ) {
        this.majruszlibrary$update( pickupItemStack );
    }
}
