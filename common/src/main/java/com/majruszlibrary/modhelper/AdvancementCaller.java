package com.majruszlibrary.modhelper;

import com.majruszlibrary.registry.Custom;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

class AdvancementCaller extends SimpleCriterionTrigger< AdvancementCaller.Instance > {
    static final Codec< Instance > CODEC = RecordCodecBuilder.create( instance->instance.group(
            EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf( "player" ).forGetter( Instance::player ),
            Codec.STRING.fieldOf( "type" ).forGetter( Instance::achievementId )
    ).apply( instance, Instance::new ) );

    public AdvancementCaller( ModHelper helper ) {
        helper.create( Custom.Advancements.class, advancements->advancements.register( this ) );
    }

    @Override
    public Codec< Instance > codec() {
        return CODEC;
    }

    public void trigger( ServerPlayer player, String achievementId ) {
        this.trigger( player, instance->instance.achievementId.equals( achievementId ) );
    }

    record Instance( Optional< ContextAwarePredicate > player, String achievementId ) implements SimpleCriterionTrigger.SimpleInstance {}
}

