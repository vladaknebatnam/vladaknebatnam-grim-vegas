package com.example.grimvegas;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;

public final class Events {
    private Events() {}

    private static int tick;

    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tick++;
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                if (p.containerMenu instanceof GuiMenu g) g.tick();
            }
            if (tick % 20 == 0) Debt.tick(server);
            if (tick % 40 == 0) {
                Collectors.clean(server);
                Escort.clean(server);
                City.maybeBuild(server);
            }
        });

        // ПКМ по NPC. На клиенте пропускаем: сервер получит пакет и решит сам.
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() || !(player instanceof ServerPlayer sp)) return InteractionResult.PASS;
            var tags = entity.getTags();
            boolean loan = tags.contains(City.TAG_LOAN);
            boolean dealer = tags.contains(City.TAG_DEALER);
            boolean girl = tags.contains(Escort.TAG);
            if (!loan && !dealer && !girl) return InteractionResult.PASS;
            if (hand == InteractionHand.MAIN_HAND) {
                if (loan) LoanMenu.open(sp);
                else if (dealer) DealerMenu.open(sp);
                else Escort.interact(sp, entity);
            }
            return InteractionResult.SUCCESS;
        });

        // ПКМ по автомату или апгрейдеру внутри казино
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (level.isClientSide() || hand != InteractionHand.MAIN_HAND || !(player instanceof ServerPlayer sp)) {
                return InteractionResult.PASS;
            }
            ServerLevel sl = (ServerLevel) level;
            BlockPos o = sl.getAttached(ModData.CITY_ORIGIN);
            if (o == null) return InteractionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            if (!City.inCasino(o, pos)) return InteractionResult.PASS;
            String id = Reg.id(level.getBlockState(pos).getBlock());
            if (id.equals("crying_obsidian")) {
                SlotsMenu.open(sp);
                return InteractionResult.SUCCESS;
            }
            if (id.equals("smithing_table")) {
                UpgraderMenu.open(sp);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });
    }
}
