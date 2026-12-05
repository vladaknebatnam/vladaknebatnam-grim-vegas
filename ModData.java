package com.example.grimvegas;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

/** Сохраняемые данные: долг игрока и точка, где построен городок. */
public final class ModData {
    private ModData() {}

    public static final AttachmentType<Integer> DEBT = AttachmentRegistry.<Integer>create(
            id("debt"), b -> b.persistent(Codec.INT).copyOnDeath());
    public static final AttachmentType<Long> DEBT_TIME = AttachmentRegistry.<Long>create(
            id("debt_time"), b -> b.persistent(Codec.LONG).copyOnDeath());
    public static final AttachmentType<Integer> OVERDUE = AttachmentRegistry.<Integer>create(
            id("overdue"), b -> b.persistent(Codec.INT).copyOnDeath());
    public static final AttachmentType<BlockPos> CITY_ORIGIN = AttachmentRegistry.<BlockPos>create(
            id("city_origin"), b -> b.persistent(BlockPos.CODEC));

    private static Identifier id(String n) {
        return Identifier.fromNamespaceAndPath(GrimVegas.MOD_ID, n);
    }

    public static void init() {}
}
