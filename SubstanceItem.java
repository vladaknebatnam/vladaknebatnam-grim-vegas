package com.example.grimvegas;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Предмет, который применяется по ПКМ: эффекты, побочное действие, перезарядка. */
public class SubstanceItem extends Item {
    private final Supplier<List<MobEffectInstance>> effects;
    private final Consumer<Player> extra;
    private final int cooldownTicks;

    public SubstanceItem(Properties props, int cooldownTicks, Supplier<List<MobEffectInstance>> effects,
                         Consumer<Player> extra) {
        super(props);
        this.effects = effects;
        this.extra = extra;
        this.cooldownTicks = cooldownTicks;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(stack)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            for (MobEffectInstance effect : effects.get()) {
                player.addEffect(effect);
            }
            extra.accept(player);
            player.getCooldowns().addCooldown(stack, cooldownTicks);
            stack.consume(1, player);
        }
        return InteractionResult.SUCCESS;
    }
}
