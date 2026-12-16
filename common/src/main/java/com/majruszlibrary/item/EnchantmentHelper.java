package com.majruszlibrary.item;

import com.majruszlibrary.platform.Side;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.Optional;

public class EnchantmentHelper {
    public static Optional< Holder.Reference< Enchantment > > getHolder( RegistryAccess registryAccess, ResourceKey< Enchantment > key ) {
        return registryAccess.registryOrThrow( Registries.ENCHANTMENT ).getHolder( key );
    }

    public static Optional< Holder.Reference< Enchantment > > getHolder( ResourceKey< Enchantment > key ) {
        if( Side.getServer() != null ) {
            return getHolder( Side.getServer().registryAccess(), key );
        }
        if( Side.isLogicalClient() && Side.getLocalLevel() != null ) {
            return getHolder( Side.getLocalLevel().registryAccess(), key );
        }
        return Optional.empty();
    }

    public static int getLevel( ResourceKey< Enchantment > enchantment, ItemStack itemStack ) {
        return getHolder( enchantment )
                .map( holder->net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel( holder, itemStack ) )
                .orElse( 0 );
    }

    public static int getLevel( ResourceKey< Enchantment > enchantment, LivingEntity entity ) {
        return getHolder( entity.level().registryAccess(), enchantment )
                .map( holder->net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantmentLevel( holder, entity ) )
                .orElse( 0 );
    }

    public static int getLevelSum( ResourceKey< Enchantment > enchantment, Iterable< ItemStack > itemStacks ) {
        int sum = 0;
        for( ItemStack itemStack : itemStacks ) {
            sum += EnchantmentHelper.getLevel( enchantment, itemStack );
        }

        return sum;
    }

    public static int getLevelSum( ResourceKey< Enchantment > enchantment, LivingEntity entity ) {
        return getHolder( entity.level().registryAccess(), enchantment )
                .map( holder->{
                    int sum = 0;
                    for( ItemStack itemStack : holder.value().getSlotItems( entity ).values() ) {
                        sum += net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel( holder, itemStack );
                    }
                    return sum;
                } )
                .orElse( 0 );
    }

    public static int getLevelSum( ResourceKey< Enchantment > enchantment, LivingEntity entity, Iterable< EquipmentSlot > slots ) {
        int sum = 0;
        for( EquipmentSlot slot : slots ) {
            sum += EnchantmentHelper.getLevel( enchantment, entity.getItemBySlot( slot ) );
        }

        return sum;
    }

    public static boolean has( ResourceKey< Enchantment > enchantment, ItemStack itemStack ) {
        return EnchantmentHelper.getLevel( enchantment, itemStack ) > 0;
    }

    public static boolean has( ResourceKey< Enchantment > enchantment, LivingEntity entity ) {
        return EnchantmentHelper.getLevel( enchantment, entity ) > 0;
    }

    public static boolean increaseLevel( ResourceKey< Enchantment > enchantment, ItemStack itemStack ) {
        return getHolder( enchantment ).map( holder->{
            ItemEnchantments current = itemStack.getOrDefault( DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY );
            int level = current.getLevel( holder );
            if( level >= holder.value().getMaxLevel() ) {
                return false;
            }

            ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable( current );
            mutable.set( holder, level + 1 );
            itemStack.set( DataComponents.ENCHANTMENTS, mutable.toImmutable() );
            return true;
        } ).orElse( false );
    }

    public static boolean remove( ResourceKey< Enchantment > enchantment, ItemStack itemStack ) {
        return getHolder( enchantment ).map( holder->{
            ItemEnchantments current = itemStack.getOrDefault( DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY );
            if( current.getLevel( holder ) <= 0 ) {
                return false;
            }

            ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable( current );
            mutable.set( holder, 0 );
            itemStack.set( DataComponents.ENCHANTMENTS, mutable.toImmutable() );
            return true;
        } ).orElse( false );
    }

    public static ResourceKey< Enchantment > createKey( ResourceLocation id ) {
        return ResourceKey.create( Registries.ENCHANTMENT, id );
    }
}
