package com.majruszlibrary.mixin.fabric;

import com.majruszlibrary.mixininterfaces.fabric.IMixinLootTable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootDataType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin( LootDataType.class )
public abstract class MixinLootDataType< T > {
    @Inject(
            at = @At( "RETURN" ),
            method = "deserialize (Lnet/minecraft/resources/ResourceLocation;Lcom/mojang/serialization/DynamicOps;Ljava/lang/Object;)Ljava/util/Optional;"
    )
    private void deserialize( ResourceLocation id, @Coerce Object ops, @Coerce Object data, CallbackInfoReturnable< Optional< T > > callback ) {
        Optional< T > optional = callback.getReturnValue();
        if( optional.isPresent() && optional.get() instanceof IMixinLootTable lootTable ) {
            lootTable.majruszlibrary$set( id );
        }
    }
}
