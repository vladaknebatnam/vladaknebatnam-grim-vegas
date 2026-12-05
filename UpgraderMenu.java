package com.example.grimvegas;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Апгрейдер: кладёшь предмет в руку, выбираешь множитель, крутишь колесо.
 * Колесо это кольцо из 26 слотов: зелёные = победа, красные = проигрыш, стрелка бежит по кругу.
 */
public class UpgraderMenu extends GuiMenu {
    // Стоимость предметов в алмазах (по возрастанию)
    private static final String[] LID = {"copper_ingot", "iron_ingot", "gold_ingot", "emerald", "diamond",
            "golden_apple", "ancient_debris", "totem_of_undying", "diamond_block", "netherite_ingot",
            "enchanted_golden_apple", "elytra", "nether_star", "beacon", "netherite_block", "dragon_egg"};
    private static final double[] LVAL = {0.1, 0.2, 0.4, 0.8, 1, 3, 5, 8, 9, 16, 30, 40, 50, 60, 144, 300};
    private static final double[] MULTS = {1.5, 2, 3, 5, 10};
    private static final int[] MULT_SLOT = {29, 30, 31, 32, 33};
    private static final int IN_SLOT = 20, GO_SLOT = 22, OUT_SLOT = 24;
    private static final int[] RING = ring();
    private static final double EDGE = 0.95; // 5% в пользу заведения

    private int sel = 1;
    private int inIdx = -1, tgtIdx = -1;
    private double chance;
    private final boolean[] green = new boolean[RING.length];
    private int cur;
    private boolean spinning, shown, win;
    private int t, nextAt, steps, total;
    private int finalCell;

    public static void open(ServerPlayer p) {
        p.openMenu(new SimpleMenuProvider((id, inv, pl) -> new UpgraderMenu(id, inv),
                Reg.t("Апгрейдер", ChatFormatting.LIGHT_PURPLE)));
    }

    private static int[] ring() {
        int[] r = new int[26];
        int k = 0;
        for (int c = 0; c < 9; c++) r[k++] = c;
        for (int row = 1; row <= 4; row++) r[k++] = row * 9 + 8;
        for (int c = 8; c >= 0; c--) r[k++] = 45 + c;
        for (int row = 4; row >= 1; row--) r[k++] = row * 9;
        return r;
    }

    private UpgraderMenu(int id, Inventory inv) {
        super(6, id, inv);
        refresh();
    }

    private int ladderIndex(ItemStack s) {
        if (s.isEmpty()) return -1;
        String id = Reg.id(s.getItem());
        for (int i = 0; i < LID.length; i++) if (LID[i].equals(id)) return i;
        return -1;
    }

    private void computeTarget() {
        inIdx = ladderIndex(owner.getMainHandItem());
        tgtIdx = -1;
        if (inIdx >= 0) {
            double want = LVAL[inIdx] * MULTS[sel];
            double best = Double.MAX_VALUE;
            for (int i = 0; i < LID.length; i++) {
                if (LVAL[i] > LVAL[inIdx] * 1.15) {
                    double d = Math.abs(Math.log(LVAL[i] / want));
                    if (d < best) { best = d; tgtIdx = i; }
                }
            }
        }
        chance = tgtIdx >= 0 ? Math.min(0.90, EDGE * LVAL[inIdx] / LVAL[tgtIdx]) : 0;
    }

    private void refresh() {
        computeTarget();
        background("gray_stained_glass_pane");
        int g = Math.max(1, Math.min(25, (int) Math.round(chance * RING.length)));
        for (int i = 0; i < RING.length; i++) {
            green[i] = ((i + 1) * g / RING.length) > (i * g / RING.length);
            set(RING[i], wheelPane(green[i]));
        }
        if (shown) drawArrow();

        if (inIdx >= 0) {
            ItemStack in = owner.getMainHandItem().copy();
            in.setCount(1);
            set(IN_SLOT, in);
        } else {
            set(IN_SLOT, Reg.named(Reg.item("barrier"), 1, Reg.t("Возьмите предмет в руку", ChatFormatting.RED),
                    Reg.t("Принимаются: руды, слитки, алмазы,", ChatFormatting.GRAY),
                    Reg.t("яблоки, тотем, незерит и т.п.", ChatFormatting.GRAY)));
        }
        if (tgtIdx >= 0) {
            set(OUT_SLOT, Reg.named(Reg.item(LID[tgtIdx]), 1, Reg.t("Цель апгрейда", ChatFormatting.GOLD),
                    Reg.t(String.format("Шанс: %.1f%%", chance * 100), ChatFormatting.YELLOW)));
        } else {
            set(OUT_SLOT, Reg.named(Reg.item("barrier"), 1, Reg.t("Нет цели", ChatFormatting.RED)));
        }
        set(GO_SLOT, Reg.named(Reg.item("lime_concrete"), 1, Reg.t("ЗАПУСТИТЬ КОЛЕСО", ChatFormatting.GREEN),
                Reg.t("Предмет сгорит в любом случае", ChatFormatting.GRAY)));
        for (int i = 0; i < MULTS.length; i++) {
            ItemStack m = Reg.named(Reg.item("gold_nugget"), 1,
                    Reg.t("Множитель x" + MULTS[i], i == sel ? ChatFormatting.GOLD : ChatFormatting.WHITE));
            set(MULT_SLOT[i], i == sel ? Reg.glint(m) : m);
        }
    }

    private ItemStack wheelPane(boolean win) {
        return win
                ? Reg.named(Reg.item("lime_stained_glass_pane"), 1, Reg.t("Выигрыш", ChatFormatting.GREEN))
                : Reg.named(Reg.item("red_stained_glass_pane"), 1, Reg.t("Проигрыш", ChatFormatting.RED));
    }

    private void drawArrow() {
        set(RING[cur], Reg.glint(Reg.named(Reg.item("arrow"), 1, Reg.t("▼ УКАЗАТЕЛЬ", ChatFormatting.GOLD))));
    }

    @Override
    protected void onClick(int slot) {
        if (spinning) return;
        for (int i = 0; i < MULTS.length; i++) {
            if (slot == MULT_SLOT[i]) { sel = i; shown = false; refresh(); return; }
        }
        if (slot == GO_SLOT) start();
    }

    private void start() {
        computeTarget();
        if (inIdx < 0 || tgtIdx < 0) {
            say(Reg.t("Нужен подходящий предмет в руке и множитель, для которого есть цель.", ChatFormatting.RED));
            return;
        }
        ThreadLocalRandom r = ThreadLocalRandom.current();
        owner.getMainHandItem().shrink(1);
        win = r.nextDouble() < chance;
        List<Integer> cells = new ArrayList<>();
        for (int i = 0; i < RING.length; i++) if (green[i] == win) cells.add(i);
        if (cells.isEmpty()) for (int i = 0; i < RING.length; i++) cells.add(i);
        finalCell = cells.get(r.nextInt(cells.size()));
        cur = r.nextInt(RING.length);
        total = RING.length * 3 + Math.floorMod(finalCell - cur, RING.length);
        steps = 0;
        t = 0;
        nextAt = 1;
        spinning = true;
        shown = true;
        set(IN_SLOT, Reg.named(Reg.item("barrier"), 1, Reg.t("Предмет в колесе", ChatFormatting.GRAY)));
        drawArrow();
    }

    @Override
    public void tick() {
        if (!spinning) return;
        t++;
        if (t < nextAt) return;
        set(RING[cur], wheelPane(green[cur]));
        cur = (cur + 1) % RING.length;
        steps++;
        drawArrow();
        nextAt = t + 1 + (int) (4 * Math.pow((double) steps / total, 3));
        if (steps >= total) finish();
    }

    private void finish() {
        spinning = false;
        if (win) {
            Economy.give(owner, new ItemStack(Reg.item(LID[tgtIdx])));
            say(Reg.t("Апгрейд удался! Вы получили: " + LID[tgtIdx], ChatFormatting.GOLD));
        } else {
            say(Reg.t("Колесо не на вашей стороне. Предмет сгорел.", ChatFormatting.RED));
        }
        refresh();
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (spinning) {
            // не даём обойти колесо закрытием окна: результат применяется сразу
            if (win) Economy.give(owner, new ItemStack(Reg.item(LID[tgtIdx])));
            spinning = false;
        }
    }
}
