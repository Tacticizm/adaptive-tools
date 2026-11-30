package com.tacticizm.adaptivetools;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Pickaxe void filter. Matching drops fill the stored count. Overflow is destroyed.
 * Anything that does not match a slot is left for the normal inventory pickup.
 */
public record VoidFilter(List<Slot> slots) {
    public static final Codec<VoidFilter> CODEC = Slot.CODEC.listOf().xmap(VoidFilter::new, VoidFilter::slots);
    public static final VoidFilter EMPTY = new VoidFilter(List.of());

    public record Slot(String item, int count) {
        public static final Codec<Slot> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf("item").forGetter(Slot::item),
                Codec.INT.fieldOf("count").forGetter(Slot::count)
        ).apply(instance, Slot::new));
    }

    public static int slotCount(ToolTier tier) {
        return switch (tier) {
            case TEMPERED_COPPER -> 3;
            case RESONANT_ALLOY -> 5;
            case EMBERSTEEL -> 6;
            case FLUX_ALLOY -> 8;
            case ENDER_ALLOY -> 9;
        };
    }

    public static int stackCap(ToolTier tier) {
        return switch (tier) {
            case TEMPERED_COPPER -> 64;
            case RESONANT_ALLOY -> 256;
            case EMBERSTEEL -> 1024;
            case FLUX_ALLOY -> 2048;
            case ENDER_ALLOY -> 4096;
        };
    }

    public static VoidFilter of(ItemStack stack) {
        VoidFilter stored = stack.get(ModComponents.VOID_FILTER.get());
        return stored == null ? EMPTY : stored;
    }

    /** Returns the drops that should still enter the world. Matching stacks are stored or voided. */
    public static List<ItemStack> absorb(ItemStack tool, ToolTier tier, List<ItemStack> drops) {
        if (!ToolSettings.of(tool, tier).voidFilter()) {
            return drops;
        }
        VoidFilter filter = of(tool);
        List<Slot> slots = new ArrayList<>(filter.slots);
        int limit = stackCap(tier);
        int allowed = slotCount(tier);
        List<ItemStack> kept = new ArrayList<>();
        boolean changed = false;
        for (ItemStack drop : drops) {
            int index = indexOf(slots, drop.getItem());
            if (index < 0 || index >= allowed) {
                kept.add(drop);
                continue;
            }
            Slot slot = slots.get(index);
            int room = Math.max(0, limit - slot.count);
            int stored = Math.min(room, drop.getCount());
            slots.set(index, new Slot(slot.item, slot.count + stored));
            changed = true;
        }
        if (changed) {
            tool.set(ModComponents.VOID_FILTER.get(), new VoidFilter(List.copyOf(slots)));
        }
        return kept;
    }

    public static void remember(ItemStack tool, ToolTier tier, Item item) {
        if (item == null) {
            return;
        }
        List<Slot> slots = new ArrayList<>(of(tool).slots);
        String id = BuiltInRegistries.ITEM.getKey(item).toString();
        for (Slot slot : slots) {
            if (slot.item.equals(id)) {
                return;
            }
        }
        if (slots.size() >= slotCount(tier)) {
            return;
        }
        slots.add(new Slot(id, 0));
        tool.set(ModComponents.VOID_FILTER.get(), new VoidFilter(List.copyOf(slots)));
    }

    public static ItemStack take(ItemStack tool, int index) {
        List<Slot> slots = new ArrayList<>(of(tool).slots);
        if (index < 0 || index >= slots.size()) {
            return ItemStack.EMPTY;
        }
        Slot slot = slots.get(index);
        Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(slot.item));
        if (item == null || slot.count <= 0) {
            slots.remove(index);
            tool.set(ModComponents.VOID_FILTER.get(), new VoidFilter(List.copyOf(slots)));
            return ItemStack.EMPTY;
        }
        int taken = Math.min(64, slot.count);
        int left = slot.count - taken;
        if (left <= 0) {
            slots.set(index, new Slot(slot.item, 0));
        } else {
            slots.set(index, new Slot(slot.item, left));
        }
        tool.set(ModComponents.VOID_FILTER.get(), new VoidFilter(List.copyOf(slots)));
        return new ItemStack(item, taken);
    }

    private static int indexOf(List<Slot> slots, Item item) {
        String id = BuiltInRegistries.ITEM.getKey(item).toString();
        for (int i = 0; i < slots.size(); i++) {
            if (slots.get(i).item.equals(id)) {
                return i;
            }
        }
        return -1;
    }
}
