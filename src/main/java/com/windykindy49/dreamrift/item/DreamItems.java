package com.windykindy49.dreamrift.item;

import com.windykindy49.dreamrift.core.DreamWorld;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Gaze;
import com.windykindy49.dreamrift.core.PlayerDreams;
import com.windykindy49.dreamrift.core.Rules;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.plane.Plane;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

/** The things by which the dreams of players reach one another: the key, the amulet, the thread, the mirror, the compass, and the shards of memory themselves. */
public final class DreamItems {
    private DreamItems() {
    }

    /** The key to a dream. Its maker turns it once to make it theirs, then gives it to a friend: to that friend the maker's dream is open, sealed or not. */
    public static class Key extends SimpleItems.Described {
        public Key(Settings settings) {
            super(settings);
        }

        public static UUID owner(ItemStack stack) {
            return stack.hasNbt() && stack.getNbt().containsUuid("Owner") ? stack.getNbt().getUuid("Owner") : null;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!(user instanceof ServerPlayerEntity player)) {
                return TypedActionResult.success(stack);
            }
            if (owner(stack) != null) {
                player.sendMessage(Text.translatable("message.dreamrift.key.is", stack.getNbt().getString("OwnerName")).formatted(Formatting.GRAY), true);
                return TypedActionResult.fail(stack);
            }
            if (!SleepManager.isAwakened(player)) {
                player.sendMessage(Text.translatable("message.dreamrift.key.no_dream").formatted(Formatting.GRAY), true);
                return TypedActionResult.fail(stack);
            }
            ItemStack one = stack.split(1);
            one.getOrCreateNbt().putUuid("Owner", player.getUuid());
            one.getNbt().putString("OwnerName", player.getGameProfile().getName());
            if (stack.isEmpty()) {
                stack = one;
            } else if (!player.getInventory().insertStack(one)) {
                player.dropItem(one, false);
            }
            player.sendMessage(Text.translatable("message.dreamrift.key.made").formatted(Formatting.LIGHT_PURPLE), true);
            Sonnik.learn(player, "key");
            return TypedActionResult.success(stack, false);
        }

        @Override
        public Text getName(ItemStack stack) {
            return owner(stack) == null ? super.getName(stack) : Text.translatable("item.dreamrift.dream_key.of", stack.getNbt().getString("OwnerName"));
        }

        @Override
        public boolean hasGlint(ItemStack stack) {
            return owner(stack) != null;
        }
    }

    /** A thread of sleep. Used inside a player's dream, it is tied to them: for three days one can look out of their eyes. */
    public static class SleepThread extends SimpleItems.Described {
        public SleepThread(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!(user instanceof ServerPlayerEntity player)) {
                return TypedActionResult.success(stack);
            }
            Dreamer d = DreamerState.of(player);
            boolean ofCreature = d.guestOf == null && !d.hostType.isEmpty() && d.hostUuid != null;
            if (!SleepManager.isDreaming(player) || !DreamWorld.isDreamWorld(world) || d.guestOf == null && !ofCreature) {
                player.sendMessage(Text.translatable("message.dreamrift.thread.nowhere").formatted(Formatting.GRAY), true);
                return TypedActionResult.fail(stack);
            }
            // (in the dream of a villager or a pet it is tied to them: in a game played alone that is whose eyes there are to look through)
            if (ofCreature ? !PlayerDreams.tieCreature(player, d) : !PlayerDreams.tie(player, d)) {
                return TypedActionResult.fail(stack);
            }
            if (!player.getAbilities().creativeMode) {
                stack.decrement(1);
            }
            return TypedActionResult.success(stack, false);
        }
    }

    /**
     * The viewing mirror. On the plane it shows the waking world at the spot one stands over. Used crouching, it looks instead out of
     * the eyes of the one a thread of sleep is tied to.
     */
    public static class ViewingMirror extends SimpleItems.Described {
        public ViewingMirror(Settings settings) {
            super(settings);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!(user instanceof ServerPlayerEntity player)) {
                return TypedActionResult.success(stack);
            }
            Dreamer d = DreamerState.of(player);
            if (!SleepManager.isDreaming(player) || !Plane.is(world)) {
                player.sendMessage(Text.translatable("message.dreamrift.mirror.plane").formatted(Formatting.GRAY), true);
                return TypedActionResult.fail(stack);
            }
            if (Gaze.resting(player) > 0) {
                player.sendMessage(Text.translatable("message.dreamrift.gaze.rest", (Gaze.resting(player) + 19) / 20).formatted(Formatting.GRAY), true);
                return TypedActionResult.fail(stack);
            }
            if (player.isSneaking()) {
                PlayerDreams.Tied tied = PlayerDreams.tiedAny(player, d);
                if (tied.who() != null && !(tied.who() instanceof ServerPlayerEntity)) {
                    // a villager or a pet: no server's rule stands between a dreamer and a creature
                    if (!Gaze.throughCreature(player, tied.who())) {
                        player.sendMessage(Text.translatable("message.dreamrift.gaze.asleep").formatted(Formatting.GRAY), true);
                        return TypedActionResult.fail(stack);
                    }
                    return TypedActionResult.success(stack, false);
                }
                ServerPlayerEntity target = (ServerPlayerEntity)tied.who();
                String refuse = target == null ? tied.why() == null ? "no_thread" : tied.why() : SleepManager.isAsleep(target) ? "asleep" : Rules.is(Rules.Row.LOOK, "key") && !PlayerDreams.hasKey(player, target.getUuid()) ? "key" : null;
                if (refuse != null || !Gaze.through(player, target)) {
                    player.sendMessage(Text.translatable("message.dreamrift.gaze." + (refuse == null ? "asleep" : refuse)).formatted(Formatting.GRAY), true);
                    return TypedActionResult.fail(stack);
                }
                return TypedActionResult.success(stack, false);
            }
            // the waking world under one's feet: the same spot of the world where the body lies
            ServerWorld below = player.getServer().getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(d.bodyWorld)));
            int x = player.getBlockX(), z = player.getBlockZ();
            if (below == null) {
                player.sendMessage(Text.translatable("message.dreamrift.gaze.nothing").formatted(Formatting.GRAY), true);
                return TypedActionResult.fail(stack);
            }
            below.getChunk(x >> 4, z >> 4);
            int top = below.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z);
            Gaze.at(player, below, new Vec3d(x + 0.5, top + 7.0, z + 0.5), player.getYaw(), 55.0F);
            return TypedActionResult.success(stack, false);
        }
    }

    /** The moon compass. On the plane its needle turns to the one a thread of sleep is tied to, where they stand in the waking world, or else to the nearest rift. */
    public static class MoonCompass extends SimpleItems.Described {
        public MoonCompass(Settings settings) {
            super(settings);
        }

        @Override
        public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
            if (world.isClient() || !(entity instanceof ServerPlayerEntity player) || (player.age + slot) % 20 != 0) {
                return;
            }
            BlockPos to = null;
            int what = 0;
            NbtCompound post = waypost(player, stack);
            if (post != null && Plane.is(world)) {
                to = BlockPos.fromLong(post.getLong("pos"));
                what = 3;
                if (!post.getString("name").startsWith("@") && world.isChunkLoaded(to) && !world.getBlockState(to).isOf(com.windykindy49.dreamrift.registry.ModBlocks.WAYPOST)) {
                    // it has been taken down: the compass lets go of it
                    com.windykindy49.dreamrift.block.PlaneThings.Waypost.forget(DreamerState.of(player), to);
                    stack.getOrCreateNbt().remove("Post");
                    stack.getNbt().remove("PostName");
                    to = null;
                    what = 0;
                }
            } else if (Plane.is(world) && SleepManager.isAsleep(player)) {
                net.minecraft.entity.LivingEntity tied = PlayerDreams.tiedAny(player, DreamerState.of(player)).who();
                if (tied != null && !(tied instanceof ServerPlayerEntity sleeper && SleepManager.isAsleep(sleeper)) && tied.getWorld().getRegistryKey().getValue().toString().equals(DreamerState.of(player).bodyWorld)) {
                    to = tied.getBlockPos();
                    what = 2;
                } else {
                    to = Plane.nearestRiftBut(player.getX(), player.getZ(), 512.0, Plane.ownRift(player.getUuid()));
                    what = to == null ? 0 : 1;
                }
            }
            NbtCompound nbt = stack.getOrCreateNbt();
            if (to == null) {
                if (nbt.contains("To")) {
                    nbt.remove("To");
                    nbt.remove("What");
                }
            } else if (!nbt.contains("To") || nbt.getLong("To") != to.asLong() || nbt.getInt("What") != what) {
                nbt.putLong("To", to.asLong());
                nbt.putInt("What", what);
            }
            if (selected && what != 0) {
                Sonnik.learn(player, "compass");
            }
        }

        /** The waypost this compass has been turned to, out of those its holder knows; null when it is left to find rifts. */
        public static NbtCompound waypost(ServerPlayerEntity player, ItemStack stack) {
            int mode = stack.hasNbt() ? stack.getNbt().getInt("Post") : 0;
            net.minecraft.nbt.NbtList known = com.windykindy49.dreamrift.block.PlaneThings.Waypost.known(DreamerState.of(player));
            return mode <= 0 || mode > known.size() ? null : known.getCompound(mode - 1);
        }

        /** Crouching and using the compass turns it to the next waypost its holder knows, and after the last one back to rifts. */
        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (!user.isSneaking()) {
                return TypedActionResult.pass(stack);
            }
            if (user instanceof ServerPlayerEntity player) {
                net.minecraft.nbt.NbtList known = com.windykindy49.dreamrift.block.PlaneThings.Waypost.known(DreamerState.of(player));
                if (known.isEmpty()) {
                    player.sendMessage(Text.translatable("message.dreamrift.compass.no_posts").formatted(Formatting.GRAY), true);
                    return TypedActionResult.fail(stack);
                }
                int mode = (stack.getOrCreateNbt().getInt("Post") + 1) % (known.size() + 1);
                stack.getNbt().putInt("Post", mode);
                if (mode == 0) {
                    stack.getNbt().remove("PostName");
                    player.sendMessage(Text.translatable("message.dreamrift.compass.rifts").formatted(Formatting.GOLD), true);
                } else {
                    String name = known.getCompound(mode - 1).getString("name");
                    stack.getNbt().putString("PostName", name);
                    player.sendMessage(Text.translatable("message.dreamrift.compass.post", com.windykindy49.dreamrift.plane.PlanePlaces.nameOf(name)).formatted(Formatting.GOLD), true);
                }
                world.playSound(null, player.getBlockPos(), net.minecraft.sound.SoundEvents.ITEM_LODESTONE_COMPASS_LOCK, net.minecraft.sound.SoundCategory.PLAYERS, 0.6F, 1.3F);
            }
            return TypedActionResult.success(stack, world.isClient());
        }

        /** Where the needle points, or null when it has nothing to point at and wanders. */
        public static BlockPos target(ItemStack stack) {
            return stack.hasNbt() && stack.getNbt().contains("To") ? BlockPos.fromLong(stack.getNbt().getLong("To")) : null;
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
            super.appendTooltip(stack, world, tooltip, context);
            int what = stack.hasNbt() ? stack.getNbt().getInt("What") : 0;
            if (what == 3) {
                tooltip.add(Text.translatable("item.dreamrift.moon_compass.to.3", com.windykindy49.dreamrift.plane.PlanePlaces.nameOf(stack.getNbt().getString("PostName"))).formatted(Formatting.GOLD));
            } else if (what != 0) {
                tooltip.add(Text.translatable("item.dreamrift.moon_compass.to." + what).formatted(Formatting.GOLD));
            }
        }

        @Override
        public boolean allowNbtUpdateAnimation(PlayerEntity player, Hand hand, ItemStack oldStack, ItemStack newStack) {
            return false;
        }
    }

    /** A shard of someone's memory, carried out of their dream. In the waking world it is read. */
    public static class Shard extends Item {
        public Shard(Settings settings) {
            super(settings);
        }

        public static ItemStack of(NbtCompound data) {
            ItemStack stack = new ItemStack(ModItems.MEMORY_SHARD);
            stack.getOrCreateNbt().put("Memory", data.copy());
            return stack;
        }

        public static NbtCompound data(ItemStack stack) {
            return stack.hasNbt() ? stack.getNbt().getCompound("Memory") : new NbtCompound();
        }

        private static Text place(NbtCompound data) {
            BlockPos pos = BlockPos.fromLong(data.getLong("Pos"));
            String world = data.getString("World");
            return Text.translatable("item.dreamrift.memory_shard.at", pos.getX(), pos.getY(), pos.getZ(), world.replace("minecraft:", ""));
        }

        /** What a shard says, line by line. */
        public static List<Text> read(NbtCompound data) {
            List<Text> lines = new ArrayList<>();
            String kind = data.getString("Kind"), owner = data.getString("Owner");
            lines.add(Text.translatable("item.dreamrift.memory_shard." + kind + ".says", owner).formatted(Formatting.GOLD));
            switch (kind) {
                case PlayerDreams.BED, PlayerDreams.DEATH, com.windykindy49.dreamrift.core.Uninvited.CAMP -> lines.add(place(data).copy().formatted(Formatting.WHITE));
                case PlayerDreams.CHEST -> {
                    lines.add(place(data).copy().formatted(Formatting.WHITE));
                    for (NbtElement e : data.getList("Items", NbtElement.STRING_TYPE)) {
                        String[] parts = e.asString().split(" ", 2);
                        Item item = Registries.ITEM.get(new Identifier(parts[1]));
                        lines.add(Text.literal("  " + parts[0] + " × ").append(item.getName()).formatted(Formatting.GRAY));
                    }
                    if (data.getList("Items", NbtElement.STRING_TYPE).isEmpty()) {
                        lines.add(Text.translatable("item.dreamrift.memory_shard.empty").formatted(Formatting.GRAY));
                    }
                }
                case com.windykindy49.dreamrift.core.Remembered.PLACE -> {
                    lines.add(Text.translatable("memory.dreamrift.place." + data.getString("Place")).formatted(Formatting.WHITE));
                    lines.add(Text.translatable("item.dreamrift.memory_shard.place.fold", com.windykindy49.dreamrift.core.Remembered.FOLD).formatted(Formatting.GRAY));
                }
                case PlayerDreams.KILLS -> {
                    MutableText who = Text.empty();
                    int n = 0;
                    for (NbtElement e : data.getList("Kills", NbtElement.STRING_TYPE)) {
                        String s = e.asString();
                        if (n++ > 0) {
                            who.append(", ");
                        }
                        who.append(s.startsWith("@") ? Text.literal(s.substring(1)) : Registries.ENTITY_TYPE.get(new Identifier(s)).getName());
                    }
                    lines.add(who.formatted(Formatting.WHITE));
                }
                default -> {
                }
            }
            return lines;
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);
            if (user instanceof ServerPlayerEntity player) {
                for (Text line : read(data(stack))) {
                    player.sendMessage(line, false);
                }
                Sonnik.learn(player, "shards");
            }
            return TypedActionResult.success(stack, world.isClient());
        }

        @Override
        public Text getName(ItemStack stack) {
            NbtCompound data = data(stack);
            return data.contains("Kind") ? Text.translatable("item.dreamrift.memory_shard.named", Text.translatable("item.dreamrift.memory_shard." + data.getString("Kind")), data.getString("Owner"))
                : super.getName(stack);
        }

        @Override
        public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
            tooltip.add(Text.translatable("item.dreamrift.memory_shard.hint").formatted(Formatting.GRAY));
        }
    }
}
