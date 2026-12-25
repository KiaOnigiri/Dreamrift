package com.windykindy49.dreamrift.waking;

import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.SleepManager;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BarrelBlock;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.ComparatorBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.HopperBlock;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.HoeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.chunk.WorldChunk;

/**
 * What one asks of him for the night, by laying a thing under one's pillow: a hoe, and he gathers the field and sows it; a chest or a barrel, and he sorts the chests; coal, and he smelts
 * the ore; feed, and he feeds the animals; a rod, and he sits by the water. He does it with his hands and no faster than hands do it, for as long as one sleeps, and nothing that one
 * could not do there oneself. What passes through his hands is neither lost nor doubled: whatever he is holding when one wakes is where it belongs before one has opened one's eyes.
 */
public final class Errand {
    /** How far from the bed he goes to do it, and how far for a chest, in blocks. */
    public static int REACH = 20, CHESTS = 14;

    enum Kind {
        FIELD, CHESTS, ORE, HERD, ROD;

        final String id = this.name().toLowerCase(Locale.ROOT);
    }

    // ------------------------------------------------------------------------------------------------ what lies under the pillow

    private static final Map<UUID, WakingCoinEntity> SHOWN = new HashMap<>();
    private static final List<Item> FEED = List.of(Items.WHEAT, Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS, Items.MELON_SEEDS, Items.PUMPKIN_SEEDS, Items.TORCHFLOWER_SEEDS, Items.CARROT, Items.POTATO,
        Items.BEETROOT, Items.HAY_BLOCK, Items.GOLDEN_CARROT, Items.DANDELION, Items.BAMBOO, Items.SEAGRASS, Items.CRIMSON_FUNGUS, Items.WARPED_FUNGUS, Items.SWEET_BERRIES, Items.CACTUS);

    static void init() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> SHOWN.clear());
        net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, entity) -> {
            if (ErrandField.crop(state)) {
                tends(player, pos);
            }
        });
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            if (!world.isClient() && world.getBlockState(hit.getBlockPos()).getBlock() instanceof net.minecraft.block.FarmlandBlock && ErrandField.grows(player.getStackInHand(hand).getItem()) != null) {
                tends(player, hit.getBlockPos().up());
            }
            return ActionResult.PASS;
        });
        UseBlockCallback.EVENT.register((player, world, hand, hit) -> {
            BlockState state = world.getBlockState(hit.getBlockPos());
            if (!(state.getBlock() instanceof BedBlock) || !player.isSneaking() || player.isSpectator() || hand != Hand.MAIN_HAND || WakingWorld.is(world)) {
                return ActionResult.PASS;
            }
            BlockPos pillow = Coin.pillow(state, hit.getBlockPos());
            ItemStack held = player.getMainHandStack();
            if (player instanceof ServerPlayerEntity sp) {
                if (held.isEmpty() ? !feel(sp, pillow) : !lay(sp, held, pillow)) {
                    return ActionResult.PASS;
                }
                sp.swingHand(hand, true);
                return ActionResult.SUCCESS;
            }
            return Waking.stands && !held.isEmpty() && kind(held) != null && SleepManager.headboardNear(world, pillow) ? ActionResult.SUCCESS : ActionResult.PASS;
        });
    }

    /** What is asked for with this, or null if nothing is. */
    static Kind kind(ItemStack stack) {
        if (stack.getItem() instanceof HoeItem) {
            return Kind.FIELD;
        }
        if (stack.getItem() instanceof BlockItem b && (b.getBlock() instanceof ChestBlock || b.getBlock() instanceof BarrelBlock)) {
            return Kind.CHESTS;
        }
        if (stack.isOf(Items.COAL) || stack.isOf(Items.CHARCOAL) || stack.isOf(Items.COAL_BLOCK)) {
            return Kind.ORE;
        }
        if (stack.getItem() instanceof FishingRodItem) {
            return Kind.ROD;
        }
        return FEED.contains(stack.getItem()) ? Kind.HERD : null;
    }

    static ItemStack thing(Dreamer d) {
        return ItemStack.fromNbt(WakingData.peek(d).getCompound("errand").getCompound("thing"));
    }

    private static BlockPos bed(Dreamer d) {
        NbtCompound n = WakingData.peek(d).getCompound("errand");
        return n.contains("bed") ? BlockPos.fromLong(n.getLong("bed")) : null;
    }

    private static String where(Dreamer d) {
        return WakingData.peek(d).getCompound("errand").getString("world");
    }

    /** What is left of it. */
    private static void thing(Dreamer d, ItemStack left) {
        NbtCompound n = WakingData.of(d);
        if (left.isEmpty()) {
            n.remove("errand");
        } else if (n.contains("errand", NbtElement.COMPOUND_TYPE)) {
            n.getCompound("errand").put("thing", left.writeNbt(new NbtCompound()));
        }
    }

    /** Lays it under the pillow. Of tools and boxes one; of what is used up all that is in the hand. */
    private static boolean lay(ServerPlayerEntity player, ItemStack held, BlockPos pillow) {
        Dreamer d = DreamerState.of(player);
        Kind kind = kind(held);
        if (kind == null || !Waking.passed(d) || SleepManager.isAsleep(player) || !SleepManager.headboardNear(player.getWorld(), pillow)) {
            return false;
        }
        ItemStack before = thing(d);
        ItemStack thing = held.split(kind == Kind.ORE || kind == Kind.HERD ? held.getCount() : 1);
        NbtCompound n = new NbtCompound();
        n.putLong("bed", pillow.asLong());
        n.putString("world", player.getWorld().getRegistryKey().getValue().toString());
        n.put("thing", thing.writeNbt(new NbtCompound()));
        WakingData.of(d).put("errand", n);
        if (!before.isEmpty()) {
            give(player, before);
        }
        hide(player.getUuid());
        show(player.getServer(), player.getUuid(), d);
        player.getWorld().playSound(null, pillow, WakingThings.COIN_PILLOW, SoundCategory.BLOCKS, 0.7F, 0.8F);
        player.sendMessage(Text.translatable("message.dreamrift.waking.errand", Text.translatable("errand.dreamrift." + kind.id)), true);
        com.windykindy49.dreamrift.core.Sonnik.learn(player, "waking_errands");
        return true;
    }

    /** Feels under the pillow with an empty hand. */
    private static boolean feel(ServerPlayerEntity player, BlockPos pillow) {
        Dreamer d = DreamerState.of(player);
        if (!pillow.equals(bed(d)) || !player.getWorld().getRegistryKey().getValue().toString().equals(where(d)) || SleepManager.isAsleep(player)) {
            return false;
        }
        ItemStack thing = thing(d);
        thing(d, ItemStack.EMPTY);
        hide(player.getUuid());
        give(player, thing);
        player.getWorld().playSound(null, player.getBlockPos(), WakingThings.COIN_PILLOW, SoundCategory.PLAYERS, 0.7F, 0.9F);
        return true;
    }

    /** Somebody reaches for it. */
    static void take(ServerPlayerEntity player, WakingCoinEntity shown) {
        Dreamer d = DreamerState.of(player);
        if (player.getUuid().equals(shown.owner()) && bed(d) != null) {
            feel(player, bed(d));
        }
    }

    private static void give(ServerPlayerEntity player, ItemStack stack) {
        if (player.getMainHandStack().isEmpty()) {
            player.getInventory().setStack(player.getInventory().selectedSlot, stack);
        } else if (!player.getInventory().insertStack(stack)) {
            player.dropItem(stack, false);
        }
    }

    private static void hide(UUID owner) {
        WakingCoinEntity shown = SHOWN.remove(owner);
        if (shown != null) {
            shown.discard();
        }
    }

    private static void show(MinecraftServer server, UUID owner, Dreamer d) {
        ServerWorld world = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(where(d))));
        if (world != null && world.shouldTickEntity(bed(d))) {
            WakingCoinEntity shown = Coin.put(world, bed(d), owner, true);
            Direction to = world.getBlockState(bed(d)).getOrEmpty(BedBlock.FACING).orElse(Direction.NORTH), side = to.rotateYCounterclockwise();
            // on the other side of the pillow from the coin
            Vec3d at = Vec3d.ofBottomCenter(bed(d)).add(to.getOffsetX() * 0.06 + side.getOffsetX() * 0.34, 0.5, to.getOffsetZ() * 0.06 + side.getOffsetZ() * 0.34);
            shown.refreshPositionAndAngles(at.x, at.y, at.z, to.asRotation(), 0.0F);
            shown.shows(thing(d));
            SHOWN.put(owner, shown);
        }
    }

    static void tick(MinecraftServer server) {
        if (server.getTicks() % 20 != 11) {
            return;
        }
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            Dreamer d = DreamerState.peek(server, player.getUuid());
            BlockPos pillow = d == null ? null : bed(d);
            WakingCoinEntity shown = SHOWN.get(player.getUuid());
            if (pillow == null || Waking.ON == 0) {
                hide(player.getUuid());
                continue;
            }
            ServerWorld world = server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(where(d))));
            if (world == null || !world.shouldTickEntity(pillow)) {
                continue;
            }
            if (!(world.getBlockState(pillow).getBlock() instanceof BedBlock)) {
                // the bed is gone: it lies where the bed was
                hide(player.getUuid());
                drop(world, Vec3d.ofBottomCenter(pillow).add(0.0, 0.3, 0.0), thing(d), null);
                thing(d, ItemStack.EMPTY);
            } else if (shown == null || shown.isRemoved() || shown.getWorld() != world || shown.squaredDistanceTo(Vec3d.ofCenter(pillow)) > 1.5 || !shown.shows().isOf(thing(d).getItem())) {
                hide(player.getUuid());
                show(server, player.getUuid(), d);
            }
        }
    }

    private static void drop(ServerWorld world, Vec3d at, ItemStack stack, UUID owner) {
        if (stack.isEmpty()) {
            return;
        }
        ItemEntity item = new ItemEntity(world, at.x, at.y, at.z, stack, 0.0, 0.0, 0.0);
        item.setNeverDespawn();
        item.setOwner(owner);
        world.spawnEntity(item);
    }

    // ------------------------------------------------------------------------------------------------ the night's work

    /** Something to be done somewhere: he goes there, does it, and it takes him so long. */
    abstract static class Step {
        final double near;
        final int takes;

        Step(double near, int takes) {
            this.near = near;
            this.takes = takes;
        }

        /** Where it is; null if it is not there any more. */
        abstract Vec3d at();

        abstract void act(WakingDoubleEntity self, ServerWorld world);

        /** There is no getting there. */
        void missed() {
        }
    }

    /** A kind of work: he looks about for what there is of it, and then does one thing of it after another. */
    abstract static class Work {
        final Errand e;
        private boolean looked;

        Work(Errand e) {
            this.e = e;
        }

        /** Looks about, a little at a time; true when he has seen all there is. */
        abstract boolean look(ServerWorld world);

        /** What is to be done next, or null. */
        abstract Step next(WakingDoubleEntity self, ServerWorld world);

        /** Whether there is more to come though there is nothing to be done now. */
        boolean waits() {
            return false;
        }

        /** What he holds while he is about it. */
        ItemStack holds() {
            return WakingDoubleEntity.copy(this.e.thing());
        }

        /** It is over, one way or the other. */
        void ends(WakingDoubleEntity self, ServerWorld world) {
        }

        /** Whether anything has come of it. */
        abstract boolean did();

        /** What he has to say of it in the morning. */
        abstract void tell(List<Text> lines);
    }

    final UUID owner;
    final Kind kind;
    final BlockPos bed;
    final Dreamer d;
    private final MinecraftServer server;
    private final ServerPlayerEntity player;
    /** What he has in his hands and pockets that is not his. */
    final SimpleInventory bag = new SimpleInventory(27);
    private final Work work;
    private Step step;
    private int since, pause, walk, there, stuck, idle;
    /** Where he was a second ago. */
    private Vec3d stood = Vec3d.ZERO;
    private BlockPos lid;
    private boolean over, done, full;
    /** Whether something of what he gathered has gone into a chest. */
    private boolean stowed;

    private Errand(ServerPlayerEntity p, Dreamer d, Kind kind, BlockPos bed) {
        this.owner = p.getUuid();
        this.player = p;
        this.server = p.getServer();
        this.d = d;
        this.kind = kind;
        this.bed = bed;
        this.work = switch (kind) {
            case FIELD -> new ErrandField(this);
            case CHESTS -> new ErrandChests(this);
            case ORE -> new ErrandOre(this);
            case HERD -> new ErrandHerd(this);
            case ROD -> new ErrandRod(this);
        };
        // whoever stood here before him tonight and is no more had something in his hands: he has it now
        this.bag.readNbtList(WakingData.peek(d).getList("hands", NbtElement.COMPOUND_TYPE));
        this.bag.addListener(bag -> this.remember());
    }

    /** What is asked of him tonight, if it lies under the pillow one sleeps on. */
    static Errand of(ServerPlayerEntity p, Dreamer d, ServerWorld world) {
        ItemStack thing = thing(d);
        BlockPos bed = bed(d);
        GameMode mode = p.interactionManager.getGameMode();
        if (thing.isEmpty() || bed == null || !d.viaBed || !bed.equals(BlockPos.ofFloored(d.bodyX, d.bodyY, d.bodyZ)) || !world.getRegistryKey().getValue().toString().equals(where(d))
            || mode == GameMode.ADVENTURE || mode == GameMode.SPECTATOR || kind(thing) == null) {
            return null;
        }
        return new Errand(p, d, kind(thing), bed);
    }

    ItemStack thing() {
        return thing(this.d);
    }

    /** So many of it are used up. */
    void use(int n) {
        ItemStack left = this.thing();
        left.decrement(n);
        thing(this.d, left);
        if (left.isEmpty()) {
            hide(this.owner);
        }
    }

    /** The tool wears, though it does not break. */
    void wear(int by) {
        ItemStack tool = this.thing();
        if (tool.isDamageable() && this.server.getOverworld().random.nextInt(1 + net.minecraft.enchantment.EnchantmentHelper.getLevel(net.minecraft.enchantment.Enchantments.UNBREAKING, tool)) == 0) {
            tool.setDamage(Math.min(tool.getMaxDamage() - 1, tool.getDamage() + by));
            thing(this.d, tool);
        }
    }

    /** Whether one may do anything there oneself. */
    boolean may(ServerWorld world, BlockPos at) {
        return world.canPlayerModifyAt(this.player, at);
    }

    /** Whether what stands there is one's own, as far as he can know: what stands by the bed, and what one has opened with one's own hands. */
    boolean own(BlockPos at) {
        return Waking.mayLookInto(this.server, this.d, this.bed, at);
    }

    /** The same of a piece of the field: where one plays alone all of it is one's own; elsewhere what one has sown or cut there oneself. */
    boolean tended(BlockPos at) {
        if (this.server.isSingleplayer()) {
            return true;
        }
        for (long cell : WakingData.peek(this.d).getLongArray("tended")) {
            BlockPos c = BlockPos.fromLong(cell);
            if (Math.abs(c.getX() - (at.getX() >> 3)) <= 1 && Math.abs(c.getZ() - (at.getZ() >> 3)) <= 1 && Math.abs(c.getY() - (at.getY() >> 3)) <= 1) {
                return true;
            }
        }
        return false;
    }

    /** One has put something into the ground there, or taken what grew: the last places are kept, eight blocks to one. */
    private static void tends(net.minecraft.entity.player.PlayerEntity player, BlockPos at) {
        Dreamer d = player instanceof ServerPlayerEntity sp && !WakingWorld.is(sp.getWorld()) && !SleepManager.isAsleep(sp) ? DreamerState.peek(sp.getServer(), sp.getUuid()) : null;
        if (!Waking.open(d)) {
            return;
        }
        long cell = new BlockPos(at.getX() >> 3, at.getY() >> 3, at.getZ() >> 3).asLong();
        long[] had = WakingData.peek(d).getLongArray("tended");
        if (had.length > 0 && had[0] == cell) {
            return;
        }
        List<Long> now = new ArrayList<>(List.of(cell));
        for (long c : had) {
            if (c != cell && now.size() < 48) {
                now.add(c);
            }
        }
        WakingData.of(d).putLongArray("tended", now);
    }

    /** He goes about it. False if there is nothing for him to do now, and he may as well stand where he stands. */
    boolean tick(WakingDoubleEntity self, ServerWorld world, ServerPlayerEntity p, Guard guard) {
        if (this.over || this.done || this.since++ < 50) {
            return false;
        }
        if (this.pause > 0) {
            if (--this.pause == 0) {
                this.shut(world);
            }
            return true;
        }
        if (!this.work.looked) {
            this.work.looked = this.work.look(world);
            return false;
        }
        if (this.step == null) {
            if (this.idle > 0) {
                this.idle--;
                return false;
            }
            this.step = this.next(self, world);
            this.stood = self.getPos();
            this.walk = this.stuck = this.there = 0;
            if (this.step == null) {
                this.done = !this.work.waits();
                this.idle = 30;
                return false;
            }
            self.equipStack(EquipmentSlot.MAINHAND, this.work.holds());
        }
        Vec3d at = this.step.at();
        if (at == null) {
            this.step = null;
            return true;
        }
        Vec3d to = at.subtract(self.getPos());
        double far = to.multiply(1.0, 0.0, 1.0).length();
        if (far <= this.step.near && Math.abs(to.y) < 3.2 && (this.step.near < 1.0 || sees(world, self, at))) {
            self.getNavigation().stop();
            self.face(at, 25.0F);
            self.setBodyYaw(self.getYaw());
            if (++this.there > 4) {
                Step now = this.step;
                this.step = null;
                this.pause = now.takes;
                now.act(self, world);
                if (this.pause <= 0) {
                    this.shut(world);
                }
            }
            return true;
        }
        this.there = 0;
        if (this.walk++ % 20 == 0) {
            self.getNavigation().startMovingTo(at.x, at.y, at.z, 0.85);
        }
        if (this.walk % 20 == 0) {
            this.stuck = self.getPos().isInRange(this.stood, 0.7) ? this.stuck + 1 : 0;
            this.stood = self.getPos();
        }
        if (this.stuck > 2 || this.walk > 900) {
            // a fence without a gate to it, a ditch: whoever lives there knows a way, and where nobody looks it is not asked which
            this.stuck = this.walk = 0;
            Vec3d beside = Guard.watched(world, self, p) ? null : beside(world, at, this.step.near, self);
            if (beside != null) {
                self.getNavigation().stop();
                self.refreshPositionAndAngles(beside.x, beside.y, beside.z, Way.yaw(beside, at), 0.0F);
                this.stood = beside;
            } else {
                this.step.missed();
                this.step = null;
            }
        }
        return true;
    }

    /** Whatever goes into his pockets or out of them is written down at once with everything else of the dreamer's: if the game breaks off in the middle of a night, it is not lost with him. */
    private void remember() {
        NbtCompound n = WakingData.of(this.d);
        if (this.bag.isEmpty()) {
            n.remove("hands");
        } else {
            n.put("hands", this.bag.toNbtList());
        }
    }

    /** One has woken, and something is written down there that nobody holds: it lies by the bed. */
    static void found(ServerPlayerEntity player, Dreamer d) {
        NbtCompound n = WakingData.peek(d);
        if (n.contains("hands")) {
            for (NbtElement e : n.getList("hands", NbtElement.COMPOUND_TYPE)) {
                ItemStack stack = ItemStack.fromNbt((NbtCompound)e);
                if (!stack.isEmpty()) {
                    Hindrance.lay(player, d, stack);
                }
            }
            n.remove("hands");
        }
    }

    private Step next(WakingDoubleEntity self, ServerWorld world) {
        int held = 0;
        for (int i = 0; i < this.bag.size(); i++) {
            held += this.bag.getStack(i).isEmpty() ? 0 : 1;
        }
        boolean room = held < this.bag.size() - 5;
        Step step = room ? this.work.next(self, world) : null;
        if (step != null || held == 0) {
            return step;
        }
        // (whoever sits by the water keeps what he has caught till his pockets are full)
        return room && this.kind == Kind.ROD && this.work.waits() ? null : this.stow(self, world);
    }

    /** Somebody has come for the body: he leaves everything as it is and goes. */
    void pause(WakingDoubleEntity self, ServerWorld world) {
        this.step = null;
        this.pause = 0;
        this.shut(world);
        self.casts(null);
    }

    /** It is over: one wakes, or he is no more. What he holds is put where it belongs at once. */
    void over(WakingDoubleEntity self, ServerWorld world) {
        if (this.over) {
            return;
        }
        this.over = true;
        this.shut(world);
        self.casts(null);
        this.work.ends(self, world);
        if (this.work.did()) {
            WakingBook.mark(this.d, "errand_" + this.kind.id);
        }
        for (int i = 0; i < this.bag.size(); i++) {
            ItemStack stack = this.bag.removeStack(i);
            for (BlockPos box : this.boxes(world, stack)) {
                stack = this.put(world, box, stack);
            }
            this.leave(world, stack);
        }
        WakingData.of(this.d).remove("hands");
    }

    /** There is no room for it anywhere: it lies on the foot of the bed. */
    private void leave(ServerWorld world, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        this.full = true;
        BlockState st = world.getBlockState(this.bed);
        BlockPos foot = st.getBlock() instanceof BedBlock ? this.bed.offset(st.get(BedBlock.FACING).getOpposite()) : this.bed;
        drop(world, Vec3d.ofBottomCenter(foot).add(0.0, 0.62, 0.0), stack, this.owner);
    }

    void tell(List<Text> lines) {
        if (!this.work.looked) {
            // one has woken before he had so much as looked about: there is nothing to say of it
            return;
        }
        this.work.tell(lines);
        if (this.full) {
            lines.add(Text.translatable("note.dreamrift.where.bed"));
        } else if (this.stowed && this.kind != Kind.CHESTS) {
            lines.add(Text.translatable("note.dreamrift.where.chest"));
        }
    }

    /** For checks. */
    String state() {
        return this.kind + (this.over ? " over" : this.done ? " done" : "") + " step " + (this.step == null ? null : this.step.at()) + " pause " + this.pause + " bag " + this.bag.stacks.stream().filter(s -> !s.isEmpty()).toList();
    }

    boolean done() {
        return this.done;
    }

    Work work() {
        return this.work;
    }

    // ------------------------------------------------------------------------------------------------ hands

    static boolean sees(ServerWorld world, WakingDoubleEntity self, Vec3d at) {
        BlockHitResult hit = world.raycast(new net.minecraft.world.RaycastContext(self.getEyePos(), at, net.minecraft.world.RaycastContext.ShapeType.COLLIDER, net.minecraft.world.RaycastContext.FluidHandling.NONE, self));
        return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().getSquaredDistance(at) < 1.2 || hit.getPos().squaredDistanceTo(at) < 0.5;
    }

    /** Where one could stand to reach it. */
    static Vec3d beside(ServerWorld world, Vec3d at, double near, net.minecraft.entity.Entity who) {
        BlockPos middle = BlockPos.ofFloored(at);
        int wide = (int)Math.ceil(near);
        Vec3d best = null;
        double least = 1.0E9;
        for (BlockPos q : BlockPos.iterate(middle.add(-wide, -2, -wide), middle.add(wide, 1, wide))) {
            Vec3d there = Vec3d.ofBottomCenter(q);
            double far = there.subtract(at).multiply(1.0, 0.0, 1.0).length();
            if (far <= near - 0.1 && far + Math.abs(there.y - at.y) * 0.5 < least && Guard.stands(world, q.toImmutable()) && (far < 1.6 || Guard.clear(world, there.add(0.0, 1.5, 0.0), at, who))) {
                least = far + Math.abs(there.y - at.y) * 0.5;
                best = there;
            }
        }
        return best;
    }

    /** Puts it into his pockets; what there is no room for falls at his feet. */
    void pocket(WakingDoubleEntity self, ServerWorld world, ItemStack stack) {
        ItemStack left = this.bag.addStack(stack);
        if (!left.isEmpty()) {
            drop(world, self.getPos().add(0.0, 0.3, 0.0), left, this.owner);
        }
    }

    /** Takes one of these out of his pockets. */
    boolean one(Item of) {
        for (int i = 0; i < this.bag.size(); i++) {
            if (this.bag.getStack(i).isOf(of)) {
                this.bag.removeStack(i, 1);
                return true;
            }
        }
        return false;
    }

    int holds(Item of) {
        return this.bag.count(of);
    }

    // ------------------------------------------------------------------------------------------------ chests

    private List<BlockPos> all;

    /** The chests and barrels about the bed that one could open oneself and that nothing else has to do with, the nearest first. */
    List<BlockPos> boxes(ServerWorld world) {
        if (this.all == null) {
            this.all = new ArrayList<>();
            for (int cx = this.bed.getX() - CHESTS >> 4; cx <= this.bed.getX() + CHESTS >> 4; cx++) {
                for (int cz = this.bed.getZ() - CHESTS >> 4; cz <= this.bed.getZ() + CHESTS >> 4; cz++) {
                    WorldChunk chunk = world.getChunkManager().getWorldChunk(cx, cz);
                    if (chunk == null) {
                        continue;
                    }
                    for (BlockEntity be : chunk.getBlockEntities().values()) {
                        BlockPos at = be.getPos();
                        if (Math.abs(at.getX() - this.bed.getX()) <= CHESTS && Math.abs(at.getZ() - this.bed.getZ()) <= CHESTS && Math.abs(at.getY() - this.bed.getY()) <= 6 && this.mine(world, be)) {
                            this.all.add(at.toImmutable());
                        }
                    }
                }
            }
            this.all.sort(Comparator.comparingDouble(at -> at.getSquaredDistance(this.bed)));
            // the two halves of a large chest are one chest
            List<BlockPos> halves = new ArrayList<>();
            for (BlockPos at : this.all) {
                BlockState st = world.getBlockState(at);
                if (st.getBlock() instanceof ChestBlock && ChestBlock.getDoubleBlockType(st) != net.minecraft.block.DoubleBlockProperties.Type.SINGLE && !halves.contains(at)) {
                    halves.add(at.offset(ChestBlock.getFacing(st)));
                }
            }
            this.all.removeAll(halves);
        }
        this.all.removeIf(at -> inside(world, at) == null);
        return this.all;
    }

    private boolean mine(ServerWorld world, BlockEntity be) {
        BlockPos at = be.getPos();
        BlockState st = be.getCachedState();
        if (!(be instanceof ChestBlockEntity && st.getBlock() instanceof ChestBlock || be instanceof BarrelBlockEntity) || !this.may(world, at) || !this.own(at)) {
            return false;
        }
        for (Direction side : Direction.values()) {
            Block by = world.getBlockState(at.offset(side)).getBlock();
            // what is fed or emptied by something that turns by itself has an order of its own
            if (by instanceof HopperBlock || by instanceof DispenserBlock || by instanceof ComparatorBlock) {
                return false;
            }
        }
        NbtCompound n = be.createNbt();
        return !n.contains("LootTable") && !n.contains("Lock") && !(st.getBlock() instanceof ChestBlock && ChestBlock.isChestBlocked(world, at));
    }

    static Inventory inside(ServerWorld world, BlockPos at) {
        BlockState st = world.getBlockState(at);
        return st.getBlock() instanceof ChestBlock chest ? ChestBlock.getInventory(chest, st, world, at, true) : world.getBlockEntity(at) instanceof BarrelBlockEntity barrel ? barrel : null;
    }

    /** Where this would go: first where there is more of it already, then wherever there is room, the nearest first. */
    private List<BlockPos> boxes(ServerWorld world, ItemStack stack) {
        List<BlockPos> out = new ArrayList<>();
        if (stack.isEmpty()) {
            return out;
        }
        List<BlockPos> boxes = this.boxes(world);
        for (BlockPos at : boxes) {
            if (inside(world, at).count(stack.getItem()) > 0) {
                out.add(at);
            }
        }
        for (BlockPos at : boxes) {
            if (!out.contains(at)) {
                out.add(at);
            }
        }
        return out;
    }

    static boolean room(Inventory box, ItemStack stack) {
        for (int i = 0; i < box.size(); i++) {
            ItemStack in = box.getStack(i);
            if (box.isValid(i, stack) && (in.isEmpty() || ItemStack.canCombine(in, stack) && in.getCount() < Math.min(in.getMaxCount(), box.getMaxCountPerStack()))) {
                return true;
            }
        }
        return false;
    }

    /** Puts it in, and gives back what there was no room for. */
    ItemStack put(ServerWorld world, BlockPos at, ItemStack stack) {
        Inventory box = inside(world, at);
        if (box == null || stack.isEmpty()) {
            return stack;
        }
        int before = stack.getCount();
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < box.size() && !stack.isEmpty(); i++) {
                ItemStack in = box.getStack(i);
                if (!box.isValid(i, stack) || (pass == 0 ? !ItemStack.canCombine(in, stack) : !in.isEmpty())) {
                    continue;
                }
                int most = Math.min(stack.getMaxCount(), box.getMaxCountPerStack()), n = Math.min(stack.getCount(), most - in.getCount());
                if (n <= 0) {
                    continue;
                }
                if (in.isEmpty()) {
                    box.setStack(i, stack.split(n));
                } else {
                    in.increment(n);
                    stack.decrement(n);
                }
            }
        }
        if (stack.getCount() != before) {
            box.markDirty();
            this.stowed = true;
        }
        return stack;
    }

    /** The lid goes up, and down again when he has done. */
    void open(ServerWorld world, BlockPos at) {
        this.shut(world);
        Doings.lid(world, at, true);
        this.lid = at;
    }

    private void shut(ServerWorld world) {
        if (this.lid != null) {
            Doings.lid(world, this.lid, false);
            this.lid = null;
        }
    }

    /** He takes what he has gathered to a chest. */
    private Step stow(WakingDoubleEntity self, ServerWorld world) {
        for (int i = 0; i < this.bag.size(); i++) {
            ItemStack stack = this.bag.getStack(i);
            for (BlockPos at : this.boxes(world, stack)) {
                if (room(inside(world, at), stack)) {
                    return this.into(world, at);
                }
            }
        }
        return new Step(2.2, 10) {
            @Override
            Vec3d at() {
                return Vec3d.ofBottomCenter(Errand.this.bed).add(0.0, 0.6, 0.0);
            }

            @Override
            void act(WakingDoubleEntity self, ServerWorld world) {
                for (int i = 0; i < Errand.this.bag.size(); i++) {
                    Errand.this.leave(world, Errand.this.bag.removeStack(i));
                }
            }

            @Override
            void missed() {
                Errand.this.done = true;
            }
        };
    }

    private Step into(ServerWorld world, BlockPos at) {
        return new Step(2.4, 14) {
            @Override
            Vec3d at() {
                return inside(world, at) == null ? null : Vec3d.ofCenter(at);
            }

            @Override
            void act(WakingDoubleEntity self, ServerWorld world) {
                self.swing();
                Errand.this.open(world, at);
                for (int i = 0; i < Errand.this.bag.size(); i++) {
                    ItemStack stack = Errand.this.bag.getStack(i);
                    List<BlockPos> goes = Errand.this.boxes(world, stack);
                    if (!goes.isEmpty() && (goes.get(0).equals(at) || !room(inside(world, goes.get(0)), stack))) {
                        Errand.this.bag.setStack(i, Errand.this.put(world, at, stack));
                    }
                }
            }

            @Override
            void missed() {
                Errand.this.all.remove(at);
            }
        };
    }

    // ------------------------------------------------------------------------------------------------ words

    /** "Wheat 43, carrot 12": the four there are most of, and how many more. */
    static Text list(Map<? extends Object, Integer> of) {
        List<Map.Entry<Object, Integer>> most = new ArrayList<>();
        of.forEach((k, v) -> most.add(Map.entry(k, v)));
        most.sort(Comparator.comparingInt((Map.Entry<Object, Integer> e) -> e.getValue()).reversed());
        MutableText out = Text.empty();
        for (int i = 0; i < Math.min(4, most.size()); i++) {
            Object what = most.get(i).getKey();
            Text name = what instanceof Item item ? item.getName() : what instanceof net.minecraft.entity.EntityType<?> type ? type.getName() : Text.literal(what.toString());
            if (i > 0) {
                out.append(", ");
            }
            out.append(name).append(" " + most.get(i).getValue());
        }
        return out;
    }

    static String id(Item item) {
        return Registries.ITEM.getId(item).toString();
    }

    static <K> Map<K, Integer> counts() {
        return new LinkedHashMap<>();
    }

    ServerPlayerEntity player() {
        return this.player;
    }
}
