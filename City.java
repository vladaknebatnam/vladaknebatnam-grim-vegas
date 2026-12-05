package com.example.grimvegas;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/**
 * Городок рядом со спавном: казино, офис микрозаймов, подворотня барыги.
 * Строится кодом один раз, когда первый игрок стоит на земле в Верхнем мире.
 * Координаты задаются смещением от точки o (где стоял игрок).
 */
public final class City {
    private City() {}

    // Смещения по X/Z от точки o: [x1, x2, z1, z2]
    private static final int[] CASINO = {10, 24, -6, 6};
    private static final int[] LOAN = {10, 20, 10, 18};
    private static final int[] SHACK = {10, 16, -16, -10};

    public static final String TAG_LOAN = "grimvegas_loan";
    public static final String TAG_DEALER = "grimvegas_dealer";

    public static boolean inCasino(BlockPos o, BlockPos p) { return in(o, p, CASINO); }

    private static boolean in(BlockPos o, BlockPos p, int[] b) {
        return p.getX() >= o.getX() + b[0] && p.getX() <= o.getX() + b[1]
                && p.getZ() >= o.getZ() + b[2] && p.getZ() <= o.getZ() + b[3]
                && Math.abs(p.getY() - o.getY()) < 12;
    }

    public static void maybeBuild(MinecraftServer server) {
        if (!Config.get().buildCity) return;
        ServerLevel ow = server.overworld();
        if (ow.getAttached(ModData.CITY_ORIGIN) != null) return;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (p.level() == ow && p.onGround()) {
                BlockPos o = p.blockPosition();
                build(ow, o);
                ow.setAttached(ModData.CITY_ORIGIN, o);
                p.displayClientMessage(Reg.t("Рядом со спавном выросли казино, «Быстрые деньги» и подворотня. Идите на восток.",
                        ChatFormatting.GOLD), false);
                return;
            }
        }
    }

    // ---------------------------------------------------------------- строительство

    public static void build(ServerLevel l, BlockPos o) {
        int y = o.getY();
        int ox = o.getX(), oz = o.getZ();

        // площадь между спавном и зданиями
        clear(l, ox + 4, y, oz - 18, ox + 9, y + 6, oz + 20);
        fill(l, ox + 4, y - 4, oz - 18, ox + 9, y - 1, oz + 20, "stone_bricks");

        casino(l, ox + CASINO[0], y, oz + CASINO[2]);
        loanOffice(l, ox + LOAN[0], y, oz + LOAN[2]);
        shack(l, ox + SHACK[0], y, oz + SHACK[2]);
    }

    private static void casino(ServerLevel l, int x0, int y, int z0) {
        clear(l, x0 - 1, y, z0 - 1, x0 + 15, y + 9, z0 + 13);
        fill(l, x0 - 1, y - 5, z0 - 1, x0 + 15, y - 2, z0 + 13, "stone_bricks");
        fill(l, x0, y - 1, z0, x0 + 14, y - 1, z0 + 12, "polished_blackstone");
        fill(l, x0, y, z0, x0 + 14, y + 5, z0 + 12, "polished_blackstone_bricks");
        fill(l, x0 + 1, y, z0 + 1, x0 + 13, y + 4, z0 + 11, "air");
        fill(l, x0, y + 6, z0, x0 + 14, y + 6, z0 + 12, "polished_blackstone");
        // угловые колонны
        for (int cx : new int[]{x0, x0 + 14}) for (int cz : new int[]{z0, z0 + 12}) {
            fill(l, cx, y, cz, cx, y + 5, cz, "gold_block");
        }
        // вход (запад) и золотая рамка
        fill(l, x0, y, z0 + 5, x0, y + 3, z0 + 7, "air");
        fill(l, x0, y, z0 + 4, x0, y + 3, z0 + 4, "gold_block");
        fill(l, x0, y, z0 + 8, x0, y + 3, z0 + 8, "gold_block");
        fill(l, x0, y + 4, z0 + 4, x0, y + 4, z0 + 8, "gold_block");
        // красная дорожка
        fill(l, x0 + 1, y, z0 + 6, x0 + 13, y, z0 + 6, "red_carpet");
        // свет
        for (int lx : new int[]{3, 7, 11}) for (int lz : new int[]{2, 6, 10}) {
            fill(l, x0 + lx, y + 4, z0 + lz, x0 + lx, y + 4, z0 + lz, "sea_lantern");
        }
        // игровые автоматы у дальней стены
        for (int lz : new int[]{2, 4, 8, 10}) {
            fill(l, x0 + 13, y, z0 + lz, x0 + 13, y, z0 + lz, "crying_obsidian");
            fill(l, x0 + 13, y + 1, z0 + lz, x0 + 13, y + 1, z0 + lz, "gold_block");
        }
        // апгрейдеры
        fill(l, x0 + 7, y, z0 + 1, x0 + 7, y, z0 + 1, "smithing_table");
        fill(l, x0 + 7, y, z0 + 11, x0 + 7, y, z0 + 11, "smithing_table");
        title(l, x0 - 0.5, y + 4.2, z0 + 6.5, "КАЗИНО «ЗОЛОТАЯ ЖИЛА»", ChatFormatting.GOLD);
        title(l, x0 + 7.5, y + 1.0, z0 + 1.5, "АПГРЕЙДЕР", ChatFormatting.LIGHT_PURPLE);
        title(l, x0 + 7.5, y + 1.0, z0 + 11.5, "АПГРЕЙДЕР", ChatFormatting.LIGHT_PURPLE);
        title(l, x0 + 12.5, y + 2.2, z0 + 6.5, "СЛОТЫ", ChatFormatting.AQUA);
    }

    private static void loanOffice(ServerLevel l, int x1, int y, int z1) {
        clear(l, x1 - 1, y, z1 - 1, x1 + 11, y + 8, z1 + 9);
        fill(l, x1 - 1, y - 5, z1 - 1, x1 + 11, y - 2, z1 + 9, "stone_bricks");
        fill(l, x1, y - 1, z1, x1 + 10, y - 1, z1 + 8, "smooth_stone");
        fill(l, x1, y, z1, x1 + 10, y + 4, z1 + 8, "stone_bricks");
        fill(l, x1 + 1, y, z1 + 1, x1 + 9, y + 3, z1 + 7, "air");
        fill(l, x1, y + 5, z1, x1 + 10, y + 5, z1 + 8, "yellow_concrete");
        for (int cx : new int[]{x1, x1 + 10}) for (int cz : new int[]{z1, z1 + 8}) {
            fill(l, cx, y, cz, cx, y + 4, cz, "yellow_concrete");
        }
        // окна из стекла (их бьют коллекторы)
        fill(l, x1, y + 1, z1 + 2, x1, y + 2, z1 + 3, "glass");
        fill(l, x1, y + 1, z1 + 5, x1, y + 2, z1 + 6, "glass");
        for (int cz : new int[]{z1, z1 + 8}) {
            fill(l, x1 + 3, y + 1, cz, x1 + 4, y + 2, cz, "glass");
            fill(l, x1 + 7, y + 1, cz, x1 + 8, y + 2, cz, "glass");
        }
        // дверь (её выносят)
        fill(l, x1, y, z1 + 4, x1, y + 1, z1 + 4, "air");
        door(l, x1, y, z1 + 4, "oak_door", Direction.WEST);
        // стойка и свет
        fill(l, x1 + 6, y, z1 + 1, x1 + 6, y, z1 + 7, "polished_andesite");
        fill(l, x1 + 3, y + 3, z1 + 4, x1 + 3, y + 3, z1 + 4, "sea_lantern");
        fill(l, x1 + 8, y + 3, z1 + 4, x1 + 8, y + 3, z1 + 4, "sea_lantern");
        npc(l, x1 + 8, y, z1 + 4, TAG_LOAN, "Кредитор", ChatFormatting.YELLOW);
        title(l, x1 - 0.5, y + 3.4, z1 + 4.5, "МИКРОЗАЙМЫ «БЫСТРЫЕ ДЕНЬГИ»", ChatFormatting.YELLOW);
        title(l, x1 - 0.5, y + 3.0, z1 + 4.5, "Алмазы за 5 минут!", ChatFormatting.GRAY);
    }

    private static void shack(ServerLevel l, int x2, int y, int z2) {
        clear(l, x2 - 1, y, z2 - 1, x2 + 7, y + 6, z2 + 7);
        fill(l, x2 - 1, y - 5, z2 - 1, x2 + 7, y - 2, z2 + 7, "stone_bricks");
        fill(l, x2, y - 1, z2, x2 + 6, y - 1, z2 + 6, "coarse_dirt");
        fill(l, x2, y, z2, x2 + 6, y + 3, z2 + 6, "cobblestone");
        fill(l, x2 + 1, y, z2 + 1, x2 + 5, y + 2, z2 + 5, "air");
        fill(l, x2, y + 3, z2, x2 + 6, y + 3, z2 + 6, "spruce_planks");
        fill(l, x2, y, z2 + 3, x2, y + 1, z2 + 3, "air"); // проём без двери
        fill(l, x2 + 5, y, z2 + 1, x2 + 5, y, z2 + 1, "barrel");
        fill(l, x2 + 3, y + 3, z2 + 3, x2 + 3, y + 3, z2 + 3, "shroomlight");
        npc(l, x2 + 4, y, z2 + 3, TAG_DEALER, "Барыга", ChatFormatting.DARK_GRAY);
        title(l, x2 - 0.5, y + 2.2, z2 + 3.5, "Подворотня", ChatFormatting.DARK_GRAY);
    }

    // ---------------------------------------------------------------- помощники

    private static void fill(ServerLevel l, int x1, int y1, int z1, int x2, int y2, int z2, String block) {
        BlockState st = Reg.block(block).defaultBlockState();
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++)
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++)
                for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++)
                    l.setBlock(new BlockPos(x, y, z), st, 2);
    }

    private static void clear(ServerLevel l, int x1, int y1, int z1, int x2, int y2, int z2) {
        fill(l, x1, y1, z1, x2, y2, z2, "air");
    }

    private static void door(ServerLevel l, int x, int y, int z, String id, Direction facing) {
        Block b = Reg.block(id);
        BlockState lo = b.defaultBlockState()
                .trySetValue(BlockStateProperties.HORIZONTAL_FACING, facing)
                .trySetValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER);
        BlockState up = lo.trySetValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER);
        l.setBlock(new BlockPos(x, y, z), lo, 2);
        l.setBlock(new BlockPos(x, y + 1, z), up, 2);
    }

    private static void title(ServerLevel l, double x, double y, double z, String text, ChatFormatting color) {
        Entity e = Reg.entity("armor_stand").spawn(l, BlockPos.containing(x, y, z), EntitySpawnReason.EVENT);
        if (e == null) return;
        e.setPos(x, y, z);
        e.setInvisible(true);
        e.setNoGravity(true);
        e.setInvulnerable(true);
        e.setCustomName(Reg.t(text, color));
        e.setCustomNameVisible(true);
    }

    private static void npc(ServerLevel l, int x, int y, int z, String tag, String name, ChatFormatting color) {
        Entity e = Reg.entity("villager").spawn(l, new BlockPos(x, y, z), EntitySpawnReason.EVENT);
        if (e == null) return;
        e.setPos(x + 0.5, y, z + 0.5);
        e.addTag(tag);
        e.setCustomName(Reg.t(name, color));
        e.setCustomNameVisible(true);
        e.setInvulnerable(true);
        e.setSilent(true);
        if (e instanceof Mob m) {
            m.setNoAi(true);
            m.setPersistenceRequired();
        }
    }
}
