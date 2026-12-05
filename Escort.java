package com.example.grimvegas;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** Вызов девушки. Без откровенных сцен: пришла, ушла, остался бафф (и, возможно, ЗППП). */
public final class Escort {
    private Escort() {}

    public static final String TAG = "grimvegas_escort";
    private record Visit(UUID player, long expire) {}
    private static final Map<UUID, Visit> LIVE = new HashMap<>();

    public static boolean active(ServerPlayer p) {
        for (Visit v : LIVE.values()) if (v.player.equals(p.getUUID())) return true;
        return false;
    }

    public static void call(ServerPlayer p) {
        ServerLevel level = (ServerLevel) p.level();
        Vec3 look = p.getLookAngle();
        BlockPos base = BlockPos.containing(p.getX() + look.x * 2, p.getY(), p.getZ() + look.z * 2);
        BlockPos pos = Collectors.findFree(level, base);
        Entity e = Reg.entity("villager").spawn(level, pos, EntitySpawnReason.EVENT);
        if (e == null) {
            Economy.giveDiamonds(p, DealerMenu.GIRL_PRICE);
            p.displayClientMessage(Reg.t("Никто не приехал. Алмазы возвращены.", ChatFormatting.GRAY), false);
            return;
        }
        e.addTag(TAG);
        e.setCustomName(Reg.t("Мадам Роза", ChatFormatting.LIGHT_PURPLE));
        e.setCustomNameVisible(true);
        e.setInvulnerable(true);
        if (e instanceof Mob m) {
            m.setNoAi(true);
            m.setPersistenceRequired();
        }
        LIVE.put(e.getUUID(), new Visit(p.getUUID(), level.getGameTime() + 20 * 90));
        p.displayClientMessage(Reg.t("Мадам Роза приехала. Нажмите на неё правой кнопкой (у вас минута).",
                ChatFormatting.LIGHT_PURPLE), false);
    }

    /** Игрок нажал на девушку. */
    public static void interact(ServerPlayer p, Entity girl) {
        Visit v = LIVE.get(girl.getUUID());
        if (v == null || !v.player.equals(p.getUUID())) {
            p.displayClientMessage(Reg.t("Она ждёт не вас.", ChatFormatting.GRAY), false);
            return;
        }
        LIVE.remove(girl.getUUID());
        girl.discard();
        p.displayClientMessage(Reg.t("Вы уединились на часок. Подробностей не будет.", ChatFormatting.LIGHT_PURPLE), false);
        p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 30, 1));
        p.addEffect(new MobEffectInstance(MobEffects.LUCK, 20 * 300, 0));
        if (ThreadLocalRandom.current().nextInt(100) < Config.get().stiChancePercent) {
            p.addEffect(new MobEffectInstance(ModEffects.STI, 20 * 60 * 10, 0));
            p.displayClientMessage(Reg.t("Через время появился подозрительный зуд. Нужен антибиотик (у барыги).",
                    ChatFormatting.DARK_GREEN), false);
        }
    }

    public static void clean(MinecraftServer server) {
        long now = server.overworld().getGameTime();
        Iterator<Map.Entry<UUID, Visit>> it = LIVE.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Visit> en = it.next();
            if (now >= en.getValue().expire) {
                for (ServerLevel l : server.getAllLevels()) {
                    Entity e = l.getEntity(en.getKey());
                    if (e != null) e.discard();
                }
                it.remove();
            }
        }
    }
}
