package com.tacticizm.adaptivetools;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.ItemAbilities;

/** Default axe right-click includes the vanilla shears uses. Extra shears tricks are ability points. */
public final class AxeShearing {
    private AxeShearing() {}

    public static InteractionResult useOn(AdaptiveAxeItem axe, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        BlockState next = modified(state, context);
        if (next == null) {
            return InteractionResult.PASS;
        }
        if (player != null && !ToolBilling.canAfford(stack, player, axe.tier(), true)) {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide()) {
            level.setBlock(pos, next, 11);
            if (player != null) {
                ToolBilling.pay(stack, player, axe.tier(), true);
            }
        }
        return InteractionResult.SUCCESS;
    }

    public static InteractionResult mob(AdaptiveAxeItem axe, ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof Sheep sheep) || sheep.isSheared() || sheep.isBaby()) {
            return InteractionResult.PASS;
        }
        if (!ToolBilling.canAfford(stack, player, axe.tier(), true)) {
            return InteractionResult.FAIL;
        }
        Level level = player.level();
        if (level instanceof ServerLevel server) {
            sheep.shear(server, SoundSource.PLAYERS, stack);
            ToolSettings settings = ToolSettings.of(stack, axe.tier());
            if (settings.areaShear() && (axe.tier() == ToolTier.FLUX_ALLOY || axe.tier() == ToolTier.ENDER_ALLOY)) {
                AABB area = sheep.getBoundingBox().inflate(4.0);
                for (Sheep other : server.getEntitiesOfClass(Sheep.class, area, found -> found != sheep && !found.isSheared() && !found.isBaby())) {
                    if (!ToolBilling.canAfford(stack, player, axe.tier(), true)) {
                        break;
                    }
                    other.shear(server, SoundSource.PLAYERS, stack);
                    ToolBilling.pay(stack, player, axe.tier(), true);
                }
            }
        }
        ToolBilling.pay(stack, player, axe.tier(), true);
        return InteractionResult.SUCCESS;
    }

    private static BlockState modified(BlockState state, UseOnContext context) {
        for (var ability : List.of(ItemAbilities.AXE_STRIP, ItemAbilities.AXE_SCRAPE, ItemAbilities.AXE_WAX_OFF, ItemAbilities.SHEARS_CARVE, ItemAbilities.SHEARS_HARVEST)) {
            BlockState next = state.getToolModifiedState(context, ability, false);
            if (next != null) {
                return next;
            }
        }
        return null;
    }

    public static void payBreak(ItemStack stack, Player player, ToolTier tier) {
        if (player != null) {
            stack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
        }
    }
}
