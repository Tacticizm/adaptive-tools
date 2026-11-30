package com.tacticizm.adaptivetools.wireless;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import com.tacticizm.adaptivetools.ModBlocks;

public class GeneratorMenu extends AbstractContainerMenu {
    private final GeneratorBlockEntity generator;
    public static final int THEME = 1;
    private final SimpleContainerData data = new SimpleContainerData(5);

    public GeneratorMenu(int id, Inventory inventory, GeneratorBlockEntity generator) {
        super(ModBlocks.GENERATOR_MENU.get(), id);
        this.generator = generator;
        addSlot(new Slot(generator.fuel, 0, 56, 53));
        addPlayerSlots(inventory);
        addDataSlots(data);
    }

    private void addPlayerSlots(Inventory inventory) {
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, 142));
        }
    }

    public int energy() {
        return data.get(0);
    }

    public int capacity() {
        return data.get(1);
    }

    public int burn() {
        return data.get(2);
    }

    public int burnTotal() {
        return data.get(3);
    }

    public boolean dark() {
        return data.get(4) != 0;
    }

    @Override
    public void broadcastChanges() {
        data.set(0, generator == null ? 0 : generator.energy());
        data.set(1, GeneratorBlockEntity.CAPACITY);
        data.set(2, generator == null ? 0 : generator.burnTime());
        data.set(3, generator == null ? 0 : Math.max(1, generator.burnTotal()));
        data.set(4, generator != null && generator.darkUi() ? 1 : 0);
        super.broadcastChanges();
    }

    @Override
    public boolean stillValid(Player player) {
        return generator != null && !generator.isRemoved()
                && player.distanceToSqr(generator.getBlockPos().getX() + 0.5, generator.getBlockPos().getY() + 0.5, generator.getBlockPos().getZ() + 0.5) <= 64.0;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == THEME && generator != null) {
            generator.toggleTheme();
            return true;
        }
        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
