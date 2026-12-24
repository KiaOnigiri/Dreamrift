package com.windykindy49.dreamrift;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.registry.ModBlocks;
import com.windykindy49.dreamrift.registry.ModEntities;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Property;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.GameMode;
import net.minecraft.world.GameRules;

/** A showroom for the camera, by daylight: every item in chests, every block on steps, walls of what is built with, every creature in a row, the book. Never shipped. */
public final class DevTextures {
    private static final int LOOK = 130;                 // how long each view stands: two pictures of each
    private static ServerPlayerEntity viewer;
    private static int t = -1;
    private static final int Y = 150;
    private static final List<Runnable> VIEWS = new ArrayList<>();

    private DevTextures() {
    }

    public static void init() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            if (viewer == null) {
                viewer = handler.player;
                t = 0;
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(DevTextures::tick);
    }

    private static void put(ServerWorld w, int x, int y, int z, BlockState s) {
        w.setBlockState(new BlockPos(x, y, z), s, Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
    }

    /** The state a block shows itself best in: lit, facing the one who looks. */
    private static BlockState shown(Block b) {
        BlockState s = b.getDefaultState();
        for (Property<?> p : s.getProperties()) {
            if (p instanceof BooleanProperty lit && (p.getName().equals("lit") || p.getName().equals("on") || p.getName().equals("working"))) {
                s = s.with(lit, true);
            }
            if (p instanceof DirectionProperty d && d.getValues().contains(Direction.NORTH)) {
                s = s.with(d, Direction.NORTH);
            }
        }
        return s;
    }

    private static void look(double x, double y, double z, float yaw, float pitch) {
        VIEWS.add(() -> {
            viewer.closeHandledScreen();
            viewer.teleport(viewer.getServerWorld(), x, y, z, yaw, pitch);
        });
    }

    private static void still(ServerWorld w, EntityType<?> type, double x, double y, double z, float yaw) {
        Entity e = type.create(w);
        if (e == null) {
            return;
        }
        e.refreshPositionAndAngles(x, y, z, yaw, 0.0F);
        e.setNoGravity(true);
        if (e instanceof MobEntity m) {
            m.setAiDisabled(true);
            m.setPersistent();
            m.bodyYaw = yaw;
            m.headYaw = yaw;
        }
        w.spawnEntity(e);
    }

    private static void tick(MinecraftServer server) {
        if (viewer == null || t < 0) {
            return;
        }
        t++;
        ServerWorld w = server.getOverworld();
        if (t == 20) {
            stage(server, w);
        }
        if (t >= 100 && (t - 100) % LOOK == 0) {
            int i = (t - 100) / LOOK;
            if (i < VIEWS.size()) {
                Dreamrift.LOG.info("GALLERY view " + i);
                VIEWS.get(i).run();
            } else {
                Dreamrift.LOG.info("GALLERY DONE");
                server.stop(false);
            }
        }
    }

    private static void stage(MinecraftServer server, ServerWorld w) {
        w.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false, server);
        w.getGameRules().get(GameRules.DO_DAYLIGHT_CYCLE).set(false, server);
        w.getGameRules().get(GameRules.RANDOM_TICK_SPEED).set(0, server);
        w.setTimeOfDay(4500L);
        w.setWeather(100000, 0, false, false);
        viewer.changeGameMode(GameMode.SPECTATOR);
        for (int x = -8; x <= 60; x++) {
            for (int z = -10; z <= 46; z++) {
                put(w, x, Y - 1, z, Blocks.SMOOTH_STONE.getDefaultState());
            }
        }
        // the blocks, on steps that rise away from the one who looks
        List<Block> all = Registries.BLOCK.stream().filter(b -> Registries.BLOCK.getId(b).getNamespace().equals("dreamrift")).toList();
        int cols = 12;
        for (int i = 0; i < all.size(); i++) {
            int c = i % cols, r = i / cols;
            for (int d = 0; d < 2; d++) {
                put(w, c * 2, Y + r - 1, 3 + r * 2 + d, Blocks.WHITE_CONCRETE.getDefaultState());
                put(w, c * 2 + 1, Y + r - 1, 3 + r * 2 + d, Blocks.WHITE_CONCRETE.getDefaultState());
            }
            put(w, c * 2, Y + r, 3 + r * 2, shown(all.get(i)));
        }
        for (int k = 0; k < 4; k++) {
            look(2.5 + k * 6, Y + 3.2, -2.2, 0.0F, 8.0F);
        }
        look(11.5, Y + 6, -6.0, 0.0F, 14.0F);
        // what is built with, in walls of five by five
        Block[] walls = {ModBlocks.DREAMSTONE, ModBlocks.SLEEP_PLANKS, ModBlocks.SLEEP_LOG, ModBlocks.CLOUD_WOOL, ModBlocks.SHIFTING_BRICK, ModBlocks.GNAWED_DREAMSTONE, ModBlocks.DREAM_LODE, ModBlocks.ONIRITE_ORE,
            ModBlocks.SLEEP_LEAVES, ModBlocks.BELLY_WALL, ModBlocks.CRYPT_SEAL, ModBlocks.DREAM_GLAZE};
        for (int i = 0; i < walls.length; i++) {
            for (int x = 0; x < 5; x++) {
                for (int y = 0; y < 5; y++) {
                    put(w, 30 + i % 6 * 5 + x, Y + y, 4 + i / 6 * 20, walls[i].getDefaultState());
                }
            }
        }
        for (int row = 0; row < 2; row++) {
            for (int k = 0; k < 3; k++) {
                look(35.0 + k * 10, Y + 1.0, -1.4 + row * 20, 0.0F, 0.0F);
            }
        }
        // the creatures, in rows of six, turned to the one who looks
        List<EntityType<?>> who = List.of(ModEntities.SANDMAN, ModEntities.SLEEPLESS, ModEntities.SLEEPWALKER, ModEntities.FIRST_DREAMER, ModEntities.UNINVITED, ModEntities.CRYPT_GUARD,
            ModEntities.WOVEN_GUARDIAN, ModEntities.RAG_GUARDIAN, ModEntities.NIGHTMARE, ModEntities.NIGHT_TERROR, ModEntities.WANDERING_NIGHTMARE, ModEntities.PASSERBY,
            ModEntities.DREAM_MOTH, ModEntities.DROWSER, ModEntities.RIFT, ModEntities.RAFT, ModEntities.MEMORY_SHARD, ModEntities.LOST_DREAM);
        for (int i = 0; i < who.size(); i++) {
            still(w, who.get(i), 1.5 + i % 6 * 2.4, Y + (i / 6 == 2 && i % 6 < 2 ? 0.8 : 0.0), 24.0 + i / 6 * 7, 180.0F);
        }
        for (int r = 0; r < 3; r++) {
            for (int k = 0; k < 2; k++) {
                look(3.9 + k * 7.2, Y + 0.2, 20.4 + r * 7, 0.0F, 6.0F);
            }
        }
        still(w, ModEntities.DREAM_EATER, 24.0, Y, 30.0, 180.0F);
        look(24.0, Y + 1.5, 22.0, 0.0F, 8.0F);
        still(w, ModEntities.SKY_WHALE, -40.0, Y + 8, 10.0, 90.0F);
        look(-14.0, Y + 12.0, 10.0, 90.0F, 6.0F);
        // the items, a chest of them at a time
        List<Item> items = Registries.ITEM.stream().filter(i -> Registries.ITEM.getId(i).getNamespace().equals("dreamrift")).toList();
        for (int from = 0; from < items.size(); from += 54) {
            int start = from;
            VIEWS.add(() -> {
                SimpleInventory inv = new SimpleInventory(54);
                for (int i = 0; i < 54 && start + i < items.size(); i++) {
                    inv.setStack(i, new ItemStack(items.get(start + i)));
                }
                viewer.changeGameMode(GameMode.CREATIVE);
                viewer.closeHandledScreen();
                viewer.openHandledScreen(new SimpleNamedScreenHandlerFactory((id, mine, p) -> GenericContainerScreenHandler.createGeneric9x6(id, mine, inv), Text.literal("Dreamrift " + start)));
            });
        }
        // the signs of its effects, and what is worn and held
        VIEWS.add(() -> {
            viewer.closeHandledScreen();
            for (StatusEffect e : Registries.STATUS_EFFECT) {
                if (Registries.STATUS_EFFECT.getId(e).getNamespace().equals("dreamrift") && !Registries.STATUS_EFFECT.getId(e).getPath().startsWith("dose") && !e.isInstant()
                    && !Registries.STATUS_EFFECT.getId(e).getPath().contains("sleep") && !Registries.STATUS_EFFECT.getId(e).getPath().equals("drowsiness")) {
                    viewer.addStatusEffect(new StatusEffectInstance(e, 6000, 0, false, false, true));
                }
            }
            viewer.getInventory().setStack(0, new ItemStack(ModItems.DREAMSTONE_PICKAXE));
            viewer.getInventory().selectedSlot = 0;
            viewer.teleport(w, 11.5, Y + 1.0, -4.0, 0.0F, 4.0F);
        });
        // one who wears the cloak and the boots, one who wears the mantle and the mask
        for (int k = 0; k < 2; k++) {
            net.minecraft.entity.decoration.ArmorStandEntity a = new net.minecraft.entity.decoration.ArmorStandEntity(w, -4.5, Y, 24.0 + k * 0.0 + (k == 0 ? 0 : 2.2));
            a.refreshPositionAndAngles(-5.6 + k * 2.2, Y, 24.0, 180.0F, 0.0F);
            a.equipStack(EquipmentSlot.CHEST, new ItemStack(k == 0 ? ModItems.MIDNIGHT_CLOAK : ModItems.WEAVER_MANTLE));
            if (k == 0) {
                a.equipStack(EquipmentSlot.FEET, new ItemStack(ModItems.CLOUD_BOOTS));
            } else {
                a.equipStack(EquipmentSlot.HEAD, new ItemStack(ModItems.SLEEPWALKER_MASK));
            }
            w.spawnEntity(a);
        }
        VIEWS.add(() -> {
            viewer.clearStatusEffects();
            viewer.changeGameMode(GameMode.SPECTATOR);
            viewer.teleport(w, -4.5, Y + 0.1, 21.4, 0.0F, 6.0F);
        });
        // the book: its first page, and a chapter
        VIEWS.add(() -> {
            Dreamer d = DreamerState.of(viewer);
            for (String entry : Sonnik.ENTRIES) {
                d.known.add(entry.startsWith("page_") ? "story." + entry.substring(5) : "entry." + entry);
            }
            viewer.changeGameMode(GameMode.CREATIVE);
            viewer.setExperienceLevel(98);
            Sonnik.open(viewer);
        });
        VIEWS.add(() -> {
            viewer.closeHandledScreen();
            viewer.setExperienceLevel(0);
            Sonnik.open(viewer);
        });
    }
}
