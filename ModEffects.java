package com.example.grimvegas;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class ModEffects {
    public static final Holder<MobEffect> EUPHORIA =
            register("euphoria", new GrimEffect(GrimEffect.Kind.EUPHORIA, MobEffectCategory.BENEFICIAL, 0xFF66CC));
    public static final Holder<MobEffect> COMEDOWN =
            register("comedown", new GrimEffect(GrimEffect.Kind.COMEDOWN, MobEffectCategory.HARMFUL, 0x556B55));
    public static final Holder<MobEffect> STI =
            register("sti", new GrimEffect(GrimEffect.Kind.STI, MobEffectCategory.HARMFUL, 0xB5C21E));

    private static Holder<MobEffect> register(String name, MobEffect effect) {
        return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT,
                Identifier.fromNamespaceAndPath(GrimVegas.MOD_ID, name), effect);
    }

    public static void init() {}
}
