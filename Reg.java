package com.example.grimvegas;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.Block;

/** Поиск ванильных объектов по строковому id: переживает переименования констант между версиями. */
public final class Reg {
    private Reg() {}

    public static Item item(String id) {
        return BuiltInRegistries.ITEM.getValue(Identifier.parse("minecraft:" + id));
    }

    public static Block block(String id) {
        return BuiltInRegistries.BLOCK.getValue(Identifier.parse("minecraft:" + id));
    }

    public static EntityType<?> entity(String id) {
        return BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse("minecraft:" + id));
    }

    public static String id(Block b) {
        return BuiltInRegistries.BLOCK.getKey(b).getPath();
    }

    public static String id(Item i) {
        return BuiltInRegistries.ITEM.getKey(i).getPath();
    }

    /** Текст без курсива по умолчанию. */
    public static Component t(String s, ChatFormatting f) {
        return Component.literal(s).withStyle(f).withStyle(st -> st.withItalic(false));
    }

    public static ItemStack named(Item it, int count, Component name, Component... lore) {
        ItemStack s = new ItemStack(it, count);
        s.set(DataComponents.CUSTOM_NAME, name);
        if (lore.length > 0) s.set(DataComponents.LORE, new ItemLore(List.of(lore)));
        return s;
    }

    public static ItemStack glint(ItemStack s) {
        s.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
        return s;
    }
}
