package com.majruszlibrary.mixin.fabric;

import com.majruszlibrary.events.OnItemDamaged;
import com.majruszlibrary.events.base.Events;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin( value = ItemStack.class, priority = 1100 )
public abstract class MixinItemStackFabric {
    @Inject(
            at = @At( "RETURN" ),
            method = "hurtAndBreak (ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;Ljava/util/function/Consumer;)V"
    )
    private void hurtAndBreak( int damage, ServerLevel level, @Nullable ServerPlayer player, Consumer< Item > onBreak, CallbackInfo callback ) {
        ItemStack itemStack = ( ItemStack )( Object )this;
        if( !itemStack.isDamageableItem() ) {
            return;
        }

        int extraDamage = Events.dispatch( new OnItemDamaged( player, itemStack, damage ) ).getExtraDamage();
        if( extraDamage != 0 ) {
            int newDamage = itemStack.getDamageValue() + extraDamage;
            itemStack.setDamageValue( newDamage );
            if( newDamage >= itemStack.getMaxDamage() ) {
                Item item = itemStack.getItem();
                itemStack.shrink( 1 );
                onBreak.accept( item );
            }
        }
    }
}
