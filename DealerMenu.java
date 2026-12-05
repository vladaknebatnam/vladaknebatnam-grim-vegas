package com.example.grimvegas;

import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Барыга: вещества и аптека за алмазы, плюс вызов девушки. */
public class DealerMenu extends GuiMenu {
    private static final int[] SLOT = {10, 11, 12, 13, 14};
    private static final int[] PRICE = {1, 2, 3, 6, 4};
    private static final int GIRL_SLOT = 16;
    public static final int GIRL_PRICE = 8;

    private static Item[] goods() {
        return new Item[]{ModItems.CIGARETTE, ModItems.ALCOHOL, ModItems.JOINT, ModItems.POWDER, ModItems.ANTIBIOTIC};
    }

    public static void open(ServerPlayer p) {
        p.openMenu(new SimpleMenuProvider((id, inv, pl) -> new DealerMenu(id, inv),
                Reg.t("Барыга: берём только алмазы", ChatFormatting.DARK_GRAY)));
    }

    private DealerMenu(int id, Inventory inv) {
        super(3, id, inv);
        background("gray_stained_glass_pane");
        Item[] g = goods();
        for (int i = 0; i < g.length; i++) {
            ItemStack s = new ItemStack(g[i]);
            s.set(net.minecraft.core.component.DataComponents.LORE,
                    new net.minecraft.world.item.component.ItemLore(java.util.List.of(
                            Reg.t("Цена: " + PRICE[i] + " алм.", ChatFormatting.AQUA),
                            Reg.t("Нажмите, чтобы купить", ChatFormatting.GRAY))));
            set(SLOT[i], s);
        }
        set(GIRL_SLOT, Reg.named(Reg.item("red_bed"), 1, Reg.t("Вызвать девушку", ChatFormatting.LIGHT_PURPLE),
                Reg.t("Цена: " + GIRL_PRICE + " алм.", ChatFormatting.AQUA),
                Reg.t("Приедет в течение минуты", ChatFormatting.GRAY),
                Reg.t("Риск подхватить ЗППП, лечится антибиотиком", ChatFormatting.DARK_GREEN)));
    }

    @Override
    protected void onClick(int slot) {
        Item[] g = goods();
        for (int i = 0; i < g.length; i++) {
            if (slot == SLOT[i]) {
                if (!Economy.take(owner, PRICE[i])) {
                    say(Reg.t("Алмазов не хватает. Без денег не вернёмся к разговору.", ChatFormatting.RED));
                    return;
                }
                Economy.give(owner, new ItemStack(g[i]));
                say(Reg.t("Сделка закрыта. Ты нас не видел.", ChatFormatting.GRAY));
                return;
            }
        }
        if (slot == GIRL_SLOT) {
            if (Escort.active(owner)) {
                say(Reg.t("Девушка уже в пути.", ChatFormatting.GRAY));
                return;
            }
            if (!Economy.take(owner, GIRL_PRICE)) {
                say(Reg.t("Алмазов не хватает.", ChatFormatting.RED));
                return;
            }
            Escort.call(owner);
            owner.closeContainer();
        }
    }
}
