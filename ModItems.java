package com.example.grimvegas;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public class ModItems {
    private static final Consumer<Player> NOTHING = p -> {};

    // 20 тиков = 1 секунда
    public static final Item CIGARETTE = substance("cigarette", 600, 64, () -> List.of(
            new MobEffectInstance(MobEffects.SPEED, 20 * 20, 0),
            new MobEffectInstance(MobEffects.HUNGER, 10 * 20, 0)), NOTHING);

    public static final Item ALCOHOL = substance("alcohol", 1200, 16, () -> List.of(
            new MobEffectInstance(MobEffects.RESISTANCE, 60 * 20, 0),
            new MobEffectInstance(MobEffects.NAUSEA, 15 * 20, 0),
            new MobEffectInstance(ModEffects.COMEDOWN, 150 * 20, 0)), NOTHING);

    public static final Item JOINT = substance("joint", 1200, 16, () -> List.of(
            new MobEffectInstance(ModEffects.EUPHORIA, 60 * 20, 0),
            new MobEffectInstance(MobEffects.HUNGER, 30 * 20, 1),
            new MobEffectInstance(ModEffects.COMEDOWN, 120 * 20, 0)), NOTHING);

    public static final Item POWDER = substance("powder", 2400, 16, () -> List.of(
            new MobEffectInstance(ModEffects.EUPHORIA, 45 * 20, 1),
            new MobEffectInstance(MobEffects.HASTE, 45 * 20, 1),
            new MobEffectInstance(ModEffects.COMEDOWN, 180 * 20, 1)), NOTHING);

    public static final Item ANTIBIOTIC = substance("antibiotic", 100, 16, List::of, p -> {
        if (p.hasEffect(ModEffects.STI)) {
            p.removeEffect(ModEffects.STI);
            p.displayClientMessage(Reg.t("Вы вылечились. Больше без защиты не надо.", ChatFormatting.GREEN), false);
        } else {
            p.displayClientMessage(Reg.t("Лекарство без диагноза. Зря потратились.", ChatFormatting.GRAY), false);
        }
    });

    private static Item substance(String name, int cooldown, int stack,
                                  Supplier<List<MobEffectInstance>> effects, Consumer<Player> extra) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath(GrimVegas.MOD_ID, name));
        Item.Properties props = new Item.Properties().setId(key).stacksTo(stack);
        return Registry.register(BuiltInRegistries.ITEM, key, new SubstanceItem(props, cooldown, effects, extra));
    }

    public static void init() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(entries -> {
            entries.accept(CIGARETTE);
            entries.accept(ALCOHOL);
            entries.accept(JOINT);
            entries.accept(POWDER);
            entries.accept(ANTIBIOTIC);
        });
    }
}
