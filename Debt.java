package com.example.grimvegas;

import net.minecraft.ChatFormatting;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** Начисление процентов и запуск коллекторов. */
public final class Debt {
    private Debt() {}

    public static void tick(MinecraftServer server) {
        long now = server.overworld().getGameTime();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            int debt = p.getAttachedOrElse(ModData.DEBT, 0);
            if (debt <= 0) continue;
            long last = p.getAttachedOrElse(ModData.DEBT_TIME, now);
            if (now - last < 24000L) continue;

            int overdue = p.getAttachedOrElse(ModData.OVERDUE, 0) + 1;
            debt = (int) Math.ceil(debt * (1 + Config.get().interestPercentPerDay / 100.0));
            p.setAttached(ModData.DEBT, debt);
            p.setAttached(ModData.DEBT_TIME, now);
            p.setAttached(ModData.OVERDUE, overdue);
            p.displayClientMessage(Reg.t("Проценты капнули. Ваш долг: " + debt + " алм.", ChatFormatting.RED), false);
            Collectors.visit(p, overdue);
        }
    }
}
