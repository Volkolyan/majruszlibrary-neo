package com.majruszlibrary.mixin.fabric;

import com.majruszlibrary.mixininterfaces.IMixinLivingEntity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin( LivingEntity.class )
public abstract class MixinLivingEntity {
    @ModifyArg(
            method = "travel (Lnet/minecraft/world/phys/Vec3;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;moveRelative (FLnet/minecraft/world/phys/Vec3;)V",
                    ordinal = 0
            ),
            index = 0
    )
    private float modifySwimSpeed( float speed ) {
        return speed * ( this instanceof IMixinLivingEntity entity ? entity.majruszlibrary$getSwimSpeedMultiplier() : 1.0f );
    }

    @ModifyArg(
            method = "jumpInLiquid (Lnet/minecraft/tags/TagKey;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/phys/Vec3;add (DDD)Lnet/minecraft/world/phys/Vec3;"
            ),
            index = 1
    )
    private double jumpInLiquid( double y ) {
        return y * ( this instanceof IMixinLivingEntity entity ? entity.majruszlibrary$getSwimSpeedMultiplier() : 1.0f );
    }

    @ModifyArg(
            method = "goDownInWater ()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/phys/Vec3;add (DDD)Lnet/minecraft/world/phys/Vec3;"
            ),
            index = 1
    )
    private double goDownInWater( double y ) {
        return y * ( this instanceof IMixinLivingEntity entity ? entity.majruszlibrary$getSwimSpeedMultiplier() : 1.0f );
    }
}
