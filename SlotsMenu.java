package com.example.grimvegas;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Игровой автомат: три барабана, ставка в алмазах. Возврат игроку около 72%. */
public class SlotsMenu extends GuiMenu {
    private static final String[] SYM = {"diamond", "emerald", "gold_ingot", "iron_ingot", "redstone", "lapis_lazuli"};
    private static final String[] SYM_NAME = {"Алмаз", "Изумруд", "Золото", "Железо", "Редстоун", "Лазурит"};
    private static final int[] REEL = {11, 13, 15};
    private static final int[] BET_SLOT = {19, 21, 23, 25};
    private static final int[] BETS = {1, 2, 5, 10};
    private static final int[] STOP = {24, 38, 52};

    private boolean spinning;
    private boolean paid = true;
    private int t;
    private int bet;
    private int mult;
    private final int[] fin = new int[3];

    public static void open(ServerPlayer p) {
        p.openMenu(new SimpleMenuProvider((id, inv, pl) -> new SlotsMenu(id, inv),
                Reg.t("Золотая жила: автомат", ChatFormatting.GOLD)));
    }

    private SlotsMenu(int id, Inventory inv) {
        super(3, id, inv);
        background("black_stained_glass_pane");
        for (int r : REEL) set(r, symbol(-1));
        for (int i = 0; i < BETS.length; i++) {
            set(BET_SLOT[i], Reg.named(Items.DIAMOND, BETS[i],
                    Reg.t("Ставка: " + BETS[i] + " алм.", ChatFormatting.AQUA),
                    Reg.t("Нажмите, чтобы крутить", ChatFormatting.GRAY)));
        }
        set(4, Reg.named(Reg.item("book"), 1, Reg.t("Выплаты", ChatFormatting.GOLD),
                Reg.t("3 алмаза: x25", ChatFormatting.AQUA),
                Reg.t("3 изумруда: x10", ChatFormatting.GREEN),
                Reg.t("3 золота: x5", ChatFormatting.YELLOW),
                Reg.t("3 железа: x3", ChatFormatting.GRAY),
                Reg.t("Любая пара: ставка назад", ChatFormatting.WHITE)));
    }

    private ItemStack symbol(int i) {
        if (i < 0) return Reg.named(Reg.item("barrier"), 1, Reg.t("?", ChatFormatting.DARK_GRAY));
        return Reg.named(Reg.item(SYM[i]), 1, Reg.t(SYM_NAME[i], ChatFormatting.WHITE));
    }

    @Override
    protected void onClick(int slot) {
        for (int i = 0; i < BETS.length; i++) {
            if (slot == BET_SLOT[i]) spin(BETS[i]);
        }
    }

    private void spin(int amount) {
        if (spinning) return;
        if (!Economy.take(owner, amount)) {
            say(Reg.t("Не хватает алмазов на такую ставку.", ChatFormatting.RED));
            return;
        }
        bet = amount;
        spinning = true;
        paid = false;
        t = 0;
        roll();
    }

    private void roll() {
        ThreadLocalRandom r = ThreadLocalRandom.current();
        double x = r.nextDouble();
        if (x < 0.005) { all(0); mult = 25; }
        else if (x < 0.015) { all(1); mult = 10; }
        else if (x < 0.035) { all(2); mult = 5; }
        else if (x < 0.085) { all(3); mult = 3; }
        else if (x < 0.335) {
            int a = r.nextInt(SYM.length);
            int b = (a + 1 + r.nextInt(SYM.length - 1)) % SYM.length;
            int odd = r.nextInt(3);
            for (int i = 0; i < 3; i++) fin[i] = (i == odd) ? b : a;
            mult = 1;
        } else {
            List<Integer> idx = new ArrayList<>();
            for (int i = 0; i < SYM.length; i++) idx.add(i);
            Collections.shuffle(idx);
            for (int i = 0; i < 3; i++) fin[i] = idx.get(i);
            mult = 0;
        }
    }

    private void all(int s) {
        fin[0] = fin[1] = fin[2] = s;
    }

    @Override
    public void tick() {
        if (!spinning) return;
        t++;
        ThreadLocalRandom r = ThreadLocalRandom.current();
        for (int k = 0; k < 3; k++) {
            if (t == STOP[k]) set(REEL[k], symbol(fin[k]));
            else if (t < STOP[k] && t % 2 == 0) set(REEL[k], symbol(r.nextInt(SYM.length)));
        }
        if (t >= STOP[2] + 10) finish();
    }

    private void finish() {
        if (paid) return;
        paid = true;
        spinning = false;
        for (int k = 0; k < 3; k++) set(REEL[k], symbol(fin[k]));
        int win = bet * mult;
        if (win > 0) {
            Economy.giveDiamonds(owner, win);
            say(Reg.t("Выигрыш: " + win + " алм. (x" + mult + ")",
                    mult > 1 ? ChatFormatting.GOLD : ChatFormatting.WHITE));
        } else {
            say(Reg.t("Не повезло. Минус " + bet + " алм. Казино благодарит.", ChatFormatting.RED));
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (spinning) finish(); // закрыл окно посреди прокрутки: результат всё равно засчитывается
    }
}
