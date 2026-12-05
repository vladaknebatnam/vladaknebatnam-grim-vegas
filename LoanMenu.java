package com.example.grimvegas;

import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Микрозайм «Быстрые деньги»: алмазы в долг под бешеные проценты. */
public class LoanMenu extends GuiMenu {
    private static final int[] LOAN = {1, 3, 5, 10};
    private static final int[] LOAN_SLOT = {10, 11, 12, 13};
    private static final int INFO = 4, REPAY1 = 14, REPAY5 = 15, REPAY_ALL = 16;

    public static void open(ServerPlayer p) {
        p.openMenu(new SimpleMenuProvider((id, inv, pl) -> new LoanMenu(id, inv),
                Reg.t("Быстрые деньги: микрозаймы", ChatFormatting.YELLOW)));
    }

    private LoanMenu(int id, Inventory inv) {
        super(3, id, inv);
        refresh();
    }

    private int debt() {
        return owner.getAttachedOrElse(ModData.DEBT, 0);
    }

    private void refresh() {
        background("yellow_stained_glass_pane");
        int pct = Config.get().interestPercentPerDay;
        int d = debt();
        set(INFO, Reg.named(Reg.item("paper"), 1,
                Reg.t(d > 0 ? "Ваш долг: " + d + " алм." : "Долгов нет. Пока.", d > 0 ? ChatFormatting.RED : ChatFormatting.GREEN),
                Reg.t("Проценты: " + pct + "% в сутки, сложные", ChatFormatting.GOLD),
                Reg.t("Не платите: придут коллекторы", ChatFormatting.DARK_RED)));
        for (int i = 0; i < LOAN.length; i++) {
            int n = LOAN[i];
            set(LOAN_SLOT[i], Reg.named(Items.DIAMOND, n, Reg.t("Занять " + n + " алм.", ChatFormatting.AQUA),
                    Reg.t("Через сутки долг: " + grow(n, 1, pct), ChatFormatting.YELLOW),
                    Reg.t("Через 3 суток: " + grow(n, 3, pct), ChatFormatting.GOLD),
                    Reg.t("Через неделю: " + grow(n, 7, pct), ChatFormatting.RED)));
        }
        set(REPAY1, Reg.named(Reg.item("emerald"), 1, Reg.t("Погасить 1 алм.", ChatFormatting.GREEN)));
        set(REPAY5, Reg.named(Reg.item("emerald"), 5, Reg.t("Погасить 5 алм.", ChatFormatting.GREEN)));
        set(REPAY_ALL, Reg.glint(Reg.named(Reg.item("emerald_block"), 1, Reg.t("Погасить всё", ChatFormatting.GREEN))));
    }

    private static int grow(int base, int days, int pct) {
        double v = base;
        for (int i = 0; i < days; i++) v = Math.ceil(v * (1 + pct / 100.0));
        return (int) v;
    }

    @Override
    protected void onClick(int slot) {
        for (int i = 0; i < LOAN.length; i++) {
            if (slot == LOAN_SLOT[i]) borrow(LOAN[i]);
        }
        if (slot == REPAY1) repay(1);
        if (slot == REPAY5) repay(5);
        if (slot == REPAY_ALL) repay(debt());
        refresh();
    }

    private void borrow(int n) {
        if (debt() > 0) {
            say(Reg.t("Сначала закройте старый долг. У нас всё честно.", ChatFormatting.RED));
            return;
        }
        Economy.giveDiamonds(owner, n);
        owner.setAttached(ModData.DEBT, n);
        owner.setAttached(ModData.DEBT_TIME, owner.level().getGameTime());
        owner.setAttached(ModData.OVERDUE, 0);
        say(Reg.t("Вы взяли " + n + " алм. Подпись внизу мелким шрифтом. Читать не обязательно.", ChatFormatting.YELLOW));
    }

    private void repay(int want) {
        int d = debt();
        if (d <= 0) {
            say(Reg.t("Платить нечего.", ChatFormatting.GRAY));
            return;
        }
        int pay = Math.min(Math.min(want, d), Economy.count(owner));
        if (pay <= 0) {
            say(Reg.t("У вас нет алмазов, чтобы платить.", ChatFormatting.RED));
            return;
        }
        Economy.take(owner, pay);
        d -= pay;
        owner.setAttached(ModData.DEBT, d);
        if (d == 0) {
            owner.setAttached(ModData.OVERDUE, 0);
            Collectors.dismiss(owner.level().getServer());
            say(Reg.t("Долг закрыт. Коллекторы уехали. До новых встреч!", ChatFormatting.GREEN));
        } else {
            say(Reg.t("Осталось выплатить: " + d + " алм.", ChatFormatting.YELLOW));
        }
    }
}
