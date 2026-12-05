package com.example.grimvegas;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Серверное окно на базе обычного сундука: клиенту ничего устанавливать не нужно.
 * Клики по слотам окна перехватываются, предметы из него взять нельзя.
 */
public abstract class GuiMenu extends ChestMenu {
    protected final SimpleContainer box;
    protected final ServerPlayer owner;
    protected final int rows;

    protected GuiMenu(int rows, int syncId, Inventory inv) {
        this(rows, syncId, inv, new SimpleContainer(rows * 9));
    }

    private GuiMenu(int rows, int syncId, Inventory inv, SimpleContainer box) {
        super(rows == 6 ? MenuType.GENERIC_9x6 : MenuType.GENERIC_9x3, syncId, inv, box, rows);
        this.box = box;
        this.rows = rows;
        this.owner = (ServerPlayer) inv.player;
    }

    protected abstract void onClick(int slot);

    /** Вызывается каждый серверный тик, пока окно открыто. */
    public void tick() {}

    @Override
    public void clicked(int slotId, int button, ContainerInput input, Player player) {
        if (slotId >= 0 && slotId < rows * 9) {
            if (input == ContainerInput.PICKUP || input == ContainerInput.QUICK_MOVE) {
                onClick(slotId);
            }
            sendAllDataToRemote(); // откатываем то, что клиент успел «предсказать»
            return;
        }
        super.clicked(slotId, button, input, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack carried, Slot slot) {
        return false;
    }

    protected void set(int slot, ItemStack s) {
        box.setItem(slot, s);
    }

    protected void background(String paneId) {
        ItemStack pane = Reg.named(Reg.item(paneId), 1, Component.literal(" "));
        for (int i = 0; i < rows * 9; i++) set(i, pane.copy());
    }

    protected void say(Component c) {
        owner.displayClientMessage(c, false);
    }
}
