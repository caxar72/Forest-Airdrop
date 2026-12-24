package com.caxar72.forestdrop;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemUsageContext;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class ForestAirdrop implements ModInitializer {
    public static final String MOD_ID = "forest_airdrop";
    private static final Identifier ITEM_ID = Identifier.of(MOD_ID, "forest_airdrop");

    public static final Item FOREST_AIRDROP = Registry.register(
        Registries.ITEM,
        ITEM_ID,
        new AirdropItem(new Item.Settings()
            .maxCount(16)
            .registryKey(RegistryKey.of(RegistryKeys.ITEM, ITEM_ID)))
    );

    private static final List<DropSite> ACTIVE_SITES = new ArrayList<>();

    // Curated rare loot. Repeated entries make common rewards more likely,
    // while netherite and totems remain deliberately rare.
    private static final List<Item> LOOT = List.of(
        Items.DIAMOND, Items.DIAMOND, Items.DIAMOND,
        Items.EMERALD, Items.EMERALD,
        Items.GOLD_INGOT, Items.GOLD_INGOT,
        Items.DIAMOND_BLOCK,
        Items.ENCHANTED_GOLDEN_APPLE,
        Items.TOTEM_OF_UNDYING,
        Items.NETHERITE_INGOT,
        Items.ANCIENT_DEBRIS,
        Items.HEART_OF_THE_SEA,
        Items.ECHO_SHARD
    );

    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(ForestAirdrop::tickSites);
    }

    private static void tickSites(MinecraftServer server) {
        Iterator<DropSite> it = ACTIVE_SITES.iterator();
        while (it.hasNext()) {
            DropSite site = it.next();
            ServerWorld world = server.getWorld(site.dimension);
            if (world == null) {
                it.remove();
                continue;
            }

            site.ticks++;
            if (site.ticks >= 200) { // 10 seconds at 20 ticks per second
                site.ticks = 0;
                if (world.getBlockEntity(site.barrelPos) instanceof BarrelBlockEntity barrel) {
                    List<Integer> emptySlots = new ArrayList<>();
                    for (int slot = 0; slot < barrel.size(); slot++) {
                        if (barrel.getStack(slot).isEmpty()) emptySlots.add(slot);
                    }

                    // Never overwrite or destroy loot already in the barrel.
                    if (!emptySlots.isEmpty()) {
                        int slot = emptySlots.get(world.random.nextInt(emptySlots.size()));
                        Item item = LOOT.get(world.random.nextInt(LOOT.size()));
                        barrel.setStack(slot, new ItemStack(item, 1));
                        barrel.markDirty();
                        world.updateListeners(site.barrelPos, world.getBlockState(site.barrelPos),
                            world.getBlockState(site.barrelPos), Block.NOTIFY_ALL);
                    }
                } else {
                    it.remove();
                }
            }
        }
    }

    private static final class DropSite {
        final RegistryKey<World> dimension;
        final BlockPos barrelPos;
        int ticks;

        DropSite(RegistryKey<World> dimension, BlockPos barrelPos) {
            this.dimension = dimension;
            this.barrelPos = barrelPos.toImmutable();
        }
    }

    public static class AirdropItem extends Item {
        public AirdropItem(Settings settings) { super(settings); }

        @Override
        public ActionResult useOnBlock(ItemUsageContext context) {
            World world = context.getWorld();
            if (world.isClient()) return ActionResult.SUCCESS;

            BlockPos center = context.getBlockPos().offset(context.getSide());

            // Create a 10x10 grassy clearing with flowers.
            for (int x = -5; x < 5; x++) {
                for (int z = -5; z < 5; z++) {
                    BlockPos ground = center.add(x, -1, z);
                    BlockPos above = center.add(x, 0, z);
                    BlockPos above2 = center.add(x, 1, z);
                    if (world.getBlockState(ground).isSolidBlock(world, ground)) {
                        world.setBlockState(ground, Blocks.GRASS_BLOCK.getDefaultState(), Block.NOTIFY_ALL);
                        world.setBlockState(above, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
                        world.setBlockState(above2, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
                        if (!(x == 0 && z == 0) && world.random.nextFloat() < 0.20f) {
                            Block flower = world.random.nextBoolean() ? Blocks.DANDELION : Blocks.POPPY;
                            world.setBlockState(above, flower.getDefaultState(), Block.NOTIFY_ALL);
                        }
                    }
                }
            }

            world.setBlockState(center, Blocks.BARREL.getDefaultState(), Block.NOTIFY_ALL);

            // Mossy decoration around the barrel base (the barrel itself stays usable).
            BlockPos[] mossPositions = {
                center.add(1, 0, 0), center.add(-1, 0, 0),
                center.add(0, 0, 1), center.add(0, 0, -1)
            };
            for (BlockPos mossPos : mossPositions) {
                BlockPos mossGround = mossPos.down();
                if (world.getBlockState(mossGround).isSolidBlock(world, mossGround)) {
                    world.setBlockState(mossPos, Blocks.MOSS_CARPET.getDefaultState(), Block.NOTIFY_ALL);
                }
            }

            if (world.getBlockEntity(center) instanceof BarrelBlockEntity barrel) {
                barrel.clear();
                ACTIVE_SITES.add(new DropSite(world.getRegistryKey(), center));
                barrel.markDirty();
            }

            PlayerEntity player = context.getPlayer();
            if (player != null && !player.getAbilities().creativeMode) {
                context.getStack().decrement(1);
            }

            world.playSound(null, center, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                SoundCategory.BLOCKS, 1.0f, 1.2f);
            return ActionResult.SUCCESS;
        }
    }
}
