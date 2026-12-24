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
            if (site.ticks >= 200) {
                site.ticks = 0;
                if (world.getBlockEntity(site.barrelPos) instanceof BarrelBlockEntity barrel) {
                    List<Item> loot = Registries.ITEM.stream()
                        .filter(item -> item != Items.AIR)
                        .toList();
                    if (!loot.isEmpty()) {
                        Item item = loot.get(world.random.nextInt(loot.size()));
                        int slot = world.random.nextInt(barrel.size());
                        barrel.setStack(slot, new ItemStack(item));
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
            ServerWorld serverWorld = (ServerWorld) world;

            // 10x10 clearing, with the barrel in the center.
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
