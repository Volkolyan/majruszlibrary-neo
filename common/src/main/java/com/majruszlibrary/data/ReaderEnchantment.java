package com.majruszlibrary.data;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.enchantment.Enchantment;


class ReaderEnchantment extends ReaderStringCustom< ResourceKey< Enchantment > > {
    @Override
    public ResourceKey< Enchantment > convert( String id ) {
        return ResourceKey.create( Registries.ENCHANTMENT, ResourceLocation.parse( id ) );
    }

    @Override
    public String convert( ResourceKey< Enchantment > enchantment ) {
        return enchantment.location().toString();
    }
}
