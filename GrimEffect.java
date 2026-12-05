package com.example.grimvegas;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/** Один класс на все кастомные эффекты; поведение выбирается по Kind. */
public class GrimEffect extends MobEffect {
    public enum Kind { EUPHORIA, COMEDOWN, STI }

    private final Kind kind;

    public GrimEffect(Kind kind, MobEffectCategory category, int color) {
        super(category, color);
        this.kind = kind;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return switch (kind) {
            case EUPHORIA, COMEDOWN -> duration % 10 == 0;
            case STI -> duration % 100 == 0;
        };
    }

    @Override
    public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
        switch (kind) {
            case EUPHORIA -> {
                entity.addEffect(new MobEffectInstance(MobEffects.SPEED, 30, amplifier, true, false));
                entity.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 30, amplifier, true, false));
            }
            case COMEDOWN -> {
                if (!entity.hasEffect(ModEffects.EUPHORIA)) {
                    entity.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, amplifier, true, false));
                    entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 30, amplifier, true, false));
                }
            }
            case STI -> {
                if (entity.getHealth() > 4.0F) {
                    entity.hurtServer(level, level.damageSources().magic(), 1.0F);
                }
            }
        }
        return true;
    }
}
