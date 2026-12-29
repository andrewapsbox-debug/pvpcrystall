package ru.autoobsidian;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class AutoObsidian implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (!level.isClientSide() || !(player instanceof LocalPlayer local)) return InteractionResult.PASS;
            if (hand != InteractionHand.MAIN_HAND || !player.getMainHandItem().is(Items.END_CRYSTAL)) {
                return InteractionResult.PASS;
            }

            BlockState state = level.getBlockState(hit.getBlockPos());
            Block block = state.getBlock();
            if (block == Blocks.OBSIDIAN || block == Blocks.BEDROCK) return InteractionResult.PASS;

            // сундуки, верстаки и т. п. должны открываться как обычно
            if (state.getMenuProvider(level, hit.getBlockPos()) != null && !player.isSecondaryUseActive()) {
                return InteractionResult.PASS;
            }

            Inventory inventory = player.getInventory();
            int crystalSlot = inventory.getSelectedSlot();
            for (int slot = 0; slot < 9; slot++) {
                if (inventory.getItem(slot).is(Items.OBSIDIAN)) {
                    inventory.setSelectedSlot(slot);
                    Minecraft.getInstance().gameMode.useItemOn(local, InteractionHand.MAIN_HAND, hit);
                    inventory.setSelectedSlot(crystalSlot);
                    return InteractionResult.FAIL;
                }
            }
            return InteractionResult.PASS;
        });
    }
}
