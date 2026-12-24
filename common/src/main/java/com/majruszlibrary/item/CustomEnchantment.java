package com.majruszlibrary.item;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

public class CustomEnchantment {
    private static final Map< ResourceKey< Enchantment >, CustomEnchantment > REGISTRY = new ConcurrentHashMap<>();

    private final ResourceKey< Enchantment > key;
    private boolean isCurse = false;
    private boolean isEnabled = true;
    private int maxLevel = 1;
    private CostFormula minLevelCost = level->10;
    private CostFormula maxLevelCost = level->50;
    private Predicate< ResourceKey< Enchantment > > compatibility = enchantment->true;
    private Predicate< ItemStack > enchantability = itemStack->false;

    public CustomEnchantment( ResourceLocation id ) {
        this.key = ResourceKey.create( Registries.ENCHANTMENT, id );
        REGISTRY.put( this.key, this );
    }

    public static boolean isEnabled( Holder< Enchantment > holder ) {
        return holder.unwrapKey()
                .map( REGISTRY::get )
                .map( CustomEnchantment::isEnabled )
                .orElse( true );
    }

    public ResourceKey< Enchantment > getKey() {
        return this.key;
    }

    public int getMaxLevel() {
        return this.maxLevel;
    }

    public int getMinCost( int enchantmentLevel ) {
        return this.minLevelCost.getLevelCost( enchantmentLevel );
    }

    public int getMaxCost( int enchantmentLevel ) {
        return this.maxLevelCost.getLevelCost( enchantmentLevel );
    }

    public boolean canEnchant( ItemStack itemStack ) {
        return this.isEnabled() && this.enchantability.test( itemStack );
    }

    public boolean isCurse() {
        return this.isCurse;
    }

    public boolean checkCompatibility( ResourceKey< Enchantment > enchantment ) {
        return this.compatibility.test( enchantment );
    }

    public CustomEnchantment slots( List< EquipmentSlot > slots ) {
        return this;
    }

    public CustomEnchantment category( Predicate< ItemStack > predicate ) {
        this.enchantability = predicate;
        return this;
    }

    public CustomEnchantment curse() {
        this.isCurse = true;
        return this;
    }

    public CustomEnchantment maxLevel( int level ) {
        this.maxLevel = level;
        return this;
    }

    public CustomEnchantment minLevelCost( CostFormula formula ) {
        this.minLevelCost = formula;
        return this;
    }

    public CustomEnchantment maxLevelCost( CostFormula formula ) {
        this.maxLevelCost = formula;
        return this;
    }

    public CustomEnchantment compatibility( Predicate< ResourceKey< Enchantment > > predicate ) {
        this.compatibility = predicate;
        return this;
    }

    public void setEnabled( boolean isEnabled ) {
        this.isEnabled = isEnabled;
    }

    public boolean isEnabled() {
        return this.isEnabled;
    }

    @FunctionalInterface
    public interface CostFormula {
        int getLevelCost( int level );
    }
}
