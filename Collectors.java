package com.example.grimvegas;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * События коллекторов. Эскалация по числу просроченных суток:
 * 1 = бьют стёкла, 2 = выносят двери, 3 = копают яму, 4+ = ещё и больше громил.
 */
public final class Collectors {
    private Collectors() {}

    private static final Map<UUID, Long> LIVE = new HashMap<>();
    private static final int SCAN = 12;

    public static void visit(ServerPlayer p, int overdue) {
        ServerLevel level = (ServerLevel) p.level();
        int stage = Math.min(overdue, 4);
        p.displayClientMessage(Reg.t("К вам едут коллекторы. Уровень визита: " + stage, ChatFormatting.DARK_RED), false);

        if (Config.get().collectorsBreakBlocks) {
            BlockPos c = p.blockPosition();
            int glass = 0, doors = 0;
            for (int x = -SCAN; x <= SCAN; x++) {
                for (int y = -4; y <= 6; y++) {
                    for (int z = -SCAN; z <= SCAN; z++) {
                        BlockPos pos = c.offset(x, y, z);
                        String id = Reg.id(level.getBlockState(pos).getBlock());
                        if (id.contains("glass") && glass < 60) {
                            level.destroyBlock(pos, false);
                            glass++;
                        } else if (stage >= 2 && id.endsWith("_door") && doors < 8) {
                            level.destroyBlock(pos, true);
                            doors++;
                        }
                    }
                }
            }
            if (stage >= 3) dig(level, p);
        }

        int thugs = 1 + stage;
        for (int i = 0; i < thugs; i++) {
            double a = i * 2 * Math.PI / thugs;
            BlockPos base = BlockPos.containing(p.getX() + Math.cos(a) * 6, p.getY(), p.getZ() + Math.sin(a) * 6);
            BlockPos pos = findFree(level, base);
            Entity e = Reg.entity("vindicator").spawn(level, pos, EntitySpawnReason.EVENT);
            if (e == null) continue;
            e.setCustomName(Reg.t("Коллектор", ChatFormatting.DARK_RED));
            e.setCustomNameVisible(true);
            if (e instanceof Mob m) m.setPersistenceRequired();
            LIVE.put(e.getUUID(), level.getGameTime() + 20 * 60 * 5);
        }
    }

    /** Яма 3x3 глубиной 3 прямо по ходу взгляда игрока. */
    private static void dig(ServerLevel level, ServerPlayer p) {
        Vec3 look = p.getLookAngle();
        int px = (int) Math.floor(p.getX() + Math.round(look.x * 3));
        int pz = (int) Math.floor(p.getZ() + Math.round(look.z * 3));
        int top = p.blockPosition().getY() - 1;
        BlockState air = Reg.block("air").defaultBlockState();
        boolean first = true;
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                for (int d = 0; d < 3; d++) {
                    BlockPos pos = new BlockPos(px + dx, top - d, pz + dz);
                    BlockState st = level.getBlockState(pos);
                    if (st.isAir() || st.getDestroySpeed(level, pos) < 0) continue;
                    if (first) { level.destroyBlock(pos, false); first = false; }
                    else level.setBlock(pos, air, 3);
                }
            }
        }
        p.displayClientMessage(Reg.t("Коллекторы раскопали у вас яму. Аккуратнее.", ChatFormatting.GRAY), false);
    }

    /** Ищет свободное место (2 блока воздуха) рядом с точкой по вертикали. */
    public static BlockPos findFree(ServerLevel level, BlockPos base) {
        for (int dy = 0; dy <= 5; dy++) {
            BlockPos p = base.above(dy);
            if (level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir()) return p;
        }
        return base;
    }

    public static void dismiss(MinecraftServer server) {
        for (UUID id : LIVE.keySet()) {
            for (ServerLevel l : server.getAllLevels()) {
                Entity e = l.getEntity(id);
                if (e != null) e.discard();
            }
        }
        LIVE.clear();
    }

    public static void clean(MinecraftServer server) {
        long now = server.overworld().getGameTime();
        Iterator<Map.Entry<UUID, Long>> it = LIVE.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Long> en = it.next();
            if (now >= en.getValue()) {
                for (ServerLevel l : server.getAllLevels()) {
                    Entity e = l.getEntity(en.getKey());
                    if (e != null) e.discard();
                }
                it.remove();
            }
        }
    }
}
