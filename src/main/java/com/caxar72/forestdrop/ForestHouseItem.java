
package com.caxar72.forestdrop;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ForestHouseItem extends Item {

    public ForestHouseItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {
        World world = context.getWorld();

        if (world.isClient()) {
            return ActionResult.SUCCESS;
        }

        BlockPos base = context.getBlockPos().offset(context.getSide());
        PlayerEntity player = context.getPlayer();

        if (player == null) return ActionResult.FAIL;

        // Проверяем свободное место
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                for (int y = 0; y <= 4; y++) {
                    if (!world.getBlockState(base.add(x, y, z))
                            .isReplaceable()) {
                        return ActionResult.FAIL;
                    }
                }
            }
        }

        // Пол
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                world.setBlockState(base.add(x, 0, z),
                    Blocks.OAK_PLANKS.getDefaultState(), Block.NOTIFY_ALL);
            }
        }

        // Стены
        for (int y = 1; y <= 3; y++) {
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    if (x == -2 || x == 2 || z == -2 || z == 2) {
                        if (!(x == 0 && z == -2 && y <= 2)) {
                            world.setBlockState(base.add(x, y, z),
                                Blocks.OAK_PLANKS.getDefaultState(),
                                Block.NOTIFY_ALL);
                        }
                    }
                }
            }
        }

        // Окна
        world.setBlockState(base.add(-2, 2, 0),
            Blocks.GLASS.getDefaultState(), Block.NOTIFY_ALL);
        world.setBlockState(base.add(2, 2, 0),
            Blocks.GLASS.getDefaultState(), Block.NOTIFY_ALL);

        // Крыша
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                world.setBlockState(base.add(x, 4, z),
                    Blocks.OAK_STAIRS.getDefaultState(), Block.NOTIFY_ALL);
            }
        }

        // Дверной проём и дверь
        world.setBlockState(base.add(0, 1, -2),
            Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
        world.setBlockState(base.add(0, 2, -2),
            Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
ForestHouseManager.registerHouse(base);
        if (!player.getAbilities().creativeMode) {
            context.getStack().decrement(1);
            
        }

        return ActionResult.SUCCESS;
    }
}
