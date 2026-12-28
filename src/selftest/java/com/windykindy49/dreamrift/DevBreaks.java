package com.windykindy49.dreamrift;

import static com.windykindy49.dreamrift.DevSelfTest.after;
import static com.windykindy49.dreamrift.DevSelfTest.check;
import static com.windykindy49.dreamrift.DevSelfTest.until;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

/**
 * Everything of the mod that can be set down as a block is set down as a player does it, and broken again: by the tool it is meant for and by the bare hand, at each of its parts. What
 * lies there afterwards, how long it takes, and whether anything is left standing or lost that was in it is written to breaks.csv.
 */
public final class DevBreaks {
    private static final int SITES = 12, APART = 48, R = 5, HIGH = 140, X = 2000, Z = 2000;
    /** By its tool, by hand, by one who creates, with its support gone, by something that goes off, and by a piston from two sides. */
    private static final String TOOLS = "thcsepq";
    private static final String[] WAYS = {"floor", "grass", "wall", "ceiling", "sand", "farmland", "water", "post", "put"};
    /** What gives something else than itself, and what nobody can break: the seal, the altar and the like are only to be had by one who creates. */
    private static final java.util.Set<String> OTHERWISE = java.util.Set.of("dream_lode", "onirite_ore", "sleep_leaves", "offering_bowl", "crypt_seal", "vigil_brazier", "black_altar", "trial_board");
    private static ServerWorld w;
    private static ServerPlayerEntity p;
    private static final ArrayDeque<Item> TODO = new ArrayDeque<>();
    private static final Site[] ALL = new Site[SITES];
    private static final List<String> ROWS = new ArrayList<>(), BAD = new ArrayList<>();

    private DevBreaks() {
    }

    /** One thing after another is tried out here. */
    private static final class Site {
        final BlockPos o;
        BlockItem item;
        int way, part, tool, wait;
        List<BlockPos> parts = List.of();
        BlockState there;
        String filled = "", whole = "";
        Item in;
        int inCount;
        final StringBuilder said = new StringBuilder();

        Site(int i) {
            this.o = new BlockPos(X + i % 4 * APART, HIGH, Z + i / 4 * APART);
        }

        Box box() {
            return new Box(this.o).expand(R + 3.0);
        }

        void base(String way) {
            for (BlockPos q : BlockPos.iterate(this.o.add(-R, -2, -R), this.o.add(R, 7, R))) {
                BlockState st = Blocks.AIR.getDefaultState();
                if (q.getY() == this.o.getY() - 2 || q.getY() == this.o.getY() - 1) {
                    st = q.getY() < this.o.getY() - 1 ? Blocks.STONE.getDefaultState() : switch (way) {
                        case "grass" -> Blocks.GRASS_BLOCK.getDefaultState();
                        case "sand" -> Blocks.SAND.getDefaultState();
                        case "farmland" -> Blocks.FARMLAND.getDefaultState();
                        default -> Blocks.STONE.getDefaultState();
                    };
                } else if (way.equals("water") && q.getY() < this.o.getY() + 5) {
                    st = Math.abs(q.getX() - this.o.getX()) == R || Math.abs(q.getZ() - this.o.getZ()) == R ? Blocks.GLASS.getDefaultState() : Blocks.WATER.getDefaultState();
                } else if (way.equals("wall") && q.getX() == this.o.getX() + 1 && q.getY() < this.o.getY() + 5) {
                    st = Blocks.STONE.getDefaultState();
                } else if (way.equals("ceiling") && q.getY() == this.o.getY() + 4) {
                    st = Blocks.STONE.getDefaultState();
                } else if (way.equals("post") && q.getX() == this.o.getX() && q.getZ() == this.o.getZ() && q.getY() == this.o.getY()) {
                    st = Blocks.OAK_FENCE.getDefaultState();
                }
                if (w.getBlockState(q) != st) {
                    w.setBlockState(q, st, Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
                }
            }
            w.getOtherEntities(p, this.box(), e -> !(e instanceof PlayerEntity)).forEach(Entity::discard);
        }

        /** Sets it down as one does it with a click, and finds out what stands there now. */
        boolean set(String way) {
            this.base(way);
            ItemStack stack = new ItemStack(this.item);
            p.getInventory().clear();
            p.setStackInHand(Hand.MAIN_HAND, stack);
            p.setPosition(this.o.getX() - 2.5, this.o.getY() + (way.equals("water") ? 1.0 : 0.0), this.o.getZ() + 0.5);
            p.setYaw(-90.0F);
            p.setHeadYaw(-90.0F);
            p.setPitch(way.equals("ceiling") ? -60.0F : way.equals("wall") ? 0.0F : 50.0F);
            BlockPos on = switch (way) {
                case "wall" -> this.o.add(1, 2, 0);
                case "ceiling" -> this.o.add(0, 4, 0);
                case "post" -> this.o;
                default -> this.o.down();
            };
            Direction face = way.equals("wall") ? Direction.WEST : way.equals("ceiling") ? Direction.DOWN : Direction.UP;
            Map<BlockPos, BlockState> was = new TreeMap<>(Comparator.comparingLong(BlockPos::asLong));
            BlockPos.iterate(this.o.add(-R, -2, -R), this.o.add(R, 7, R)).forEach(q -> was.put(q.toImmutable(), w.getBlockState(q)));
            try {
                p.interactionManager.interactBlock(p, w, stack, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(on).add(Vec3d.of(face.getVector()).multiply(0.5)), face, on, false));
            } catch (RuntimeException e) {
                Dreamrift.LOG.info("SELFTEST note: " + Registries.ITEM.getId(this.item) + " by " + way + " threw " + e);
            }
            if (way.equals("put") && w.getBlockState(this.o).isAir()) {
                BlockState st = this.item.getBlock().getDefaultState();
                w.setBlockState(this.o, st, Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                this.item.getBlock().onPlaced(w, this.o, st, p, new ItemStack(this.item));
            }
            this.parts = was.entrySet().stream().filter(e -> w.getBlockState(e.getKey()) != e.getValue() && !w.getBlockState(e.getKey()).isAir() && !w.getBlockState(e.getKey()).isOf(e.getValue().getBlock()))
                .map(Map.Entry::getKey).filter(q -> Registries.BLOCK.getId(w.getBlockState(q).getBlock()).getNamespace().equals("dreamrift")).toList();
            return !this.parts.isEmpty();
        }

        String more() {
            StringBuilder b = new StringBuilder(" ");
            for (BlockPos q : this.parts) {
                BlockState st = w.getBlockState(q);
                b.append(w.getBlockEntity(q) != null ? 'E' : "NDBIP".charAt(st.getPistonBehavior().ordinal()));
            }
            this.whole = b.toString().trim();
            net.fabricmc.fabric.api.registry.FlammableBlockRegistry.Entry e = net.fabricmc.fabric.api.registry.FlammableBlockRegistry.getDefaultInstance().get(this.item.getBlock());
            return b + (e == null || e.getBurnChance() == 0 && e.getSpreadChance() == 0 ? "" : " burns " + e.getBurnChance() + "/" + e.getSpreadChance());
        }

        ItemStack best(BlockState st) {
            Item it = st.isIn(BlockTags.PICKAXE_MINEABLE) ? Items.IRON_PICKAXE : st.isIn(BlockTags.AXE_MINEABLE) ? Items.IRON_AXE : st.isIn(BlockTags.SHOVEL_MINEABLE) ? Items.IRON_SHOVEL
                : st.isIn(BlockTags.WOOL) ? Items.SHEARS : st.isIn(BlockTags.HOE_MINEABLE) ? Items.IRON_HOE : st.isIn(BlockTags.SWORD_EFFICIENT) ? Items.IRON_SWORD : null;
            return it == null ? ItemStack.EMPTY : new ItemStack(it);
        }

        String time(BlockState st, BlockPos at, ItemStack by) {
            p.getInventory().clear();
            p.setStackInHand(Hand.MAIN_HAND, by);
            p.getInventory().updateItems();
            p.setOnGround(true);
            // (one stands in no water, and is under nothing)
            Vec3d was = p.getPos();
            p.setPosition(was.x, was.y + 30.0, was.z);
            float d = st.calcBlockBreakingDelta(p, w, at);
            p.setPosition(was);
            return d <= 0.0F ? "never" : d >= 1.0F ? "0" : String.format(Locale.ROOT, "%.2f", Math.ceil(1.0 / d) / 20.0);
        }

        /** Lays something into it, if it takes anything, so that one sees whether that comes out again. */
        void fill() {
            this.filled = "";
            this.in = null;
            this.inCount = 0;
            for (BlockPos q : this.parts) {
                BlockEntity be = w.getBlockEntity(q);
                if (be instanceof Inventory inv && inv.size() > 0) {
                    int n = 0;
                    for (int i = 0; i < inv.size(); i++) {
                        if (inv.getStack(i).isEmpty() && inv.isValid(i, new ItemStack(Items.EMERALD))) {
                            inv.setStack(i, new ItemStack(Items.EMERALD));
                            n++;
                        }
                    }
                    if (n > 0) {
                        this.in = Items.EMERALD;
                        this.inCount += n;
                        this.filled = "inventory";
                    }
                }
            }
            if (this.in != null) {
                return;
            }
            for (Item it : new Item[]{Items.EMERALD, Items.APPLE, Items.BOOK, Items.POPPY, Items.IRON_SWORD, Items.BONE, Items.STRING}) {
                for (BlockPos q : this.parts) {
                    if (w.getBlockState(q).isAir() || w.getBlockEntity(q) == null) {
                        continue;
                    }
                    ItemStack give = new ItemStack(it, 1);
                    p.getInventory().clear();
                    p.setStackInHand(Hand.MAIN_HAND, give);
                    BlockState was = w.getBlockState(q);
                    try {
                        was.onUse(w, p, Hand.MAIN_HAND, new BlockHitResult(Vec3d.ofCenter(q), Direction.WEST, q, false));
                    } catch (RuntimeException e) {
                        Dreamrift.LOG.info("SELFTEST note: " + Registries.ITEM.getId(this.item) + " clicked with " + it + " threw " + e);
                    }
                    if (p.currentScreenHandler != p.playerScreenHandler) {
                        p.closeHandledScreen();
                    }
                    if (p.getInventory().count(it) == 0 && w.getEntitiesByClass(ItemEntity.class, this.box(), e -> e.getStack().isOf(it)).isEmpty()) {
                        this.in = it;
                        this.inCount = 1;
                        this.filled = "click " + Registries.ITEM.getId(it).getPath();
                        return;
                    }
                }
            }
        }

        void next() {
            if (this.wait > 0) {
                if (--this.wait == 0) {
                    this.count();
                }
                return;
            }
            if (this.item == null) {
                Item i = TODO.poll();
                if (i == null) {
                    return;
                }
                this.item = (BlockItem)i;
                this.part = this.tool = 0;
                this.said.setLength(0);
                for (this.way = 0; this.way < WAYS.length && !this.set(WAYS[this.way]); this.way++) {
                }
                Block b = this.item.getBlock();
                String id = Registries.ITEM.getId(this.item).getPath();
                if (this.way == WAYS.length) {
                    ROWS.add(id + ";NOT SET;;" + b.getHardness() + ";" + b.getBlastResistance() + ";" + b.getDefaultState().isToolRequired() + ";" + tags(b.getDefaultState()) + ";" + sound(b.getDefaultState()) + ";;;");
                    this.item = null;
                    return;
                }
                BlockState st = w.getBlockState(this.parts.get(0));
                this.said.append(id).append(';').append(WAYS[this.way]).append(';').append(this.parts.size()).append(';').append(st.getHardness(w, this.parts.get(0))).append(';').append(b.getBlastResistance()).append(';')
                    .append(st.isToolRequired()).append(';').append(tags(st)).append(';').append(sound(st)).append(this.more()).append(';').append(this.time(st, this.parts.get(0), ItemStack.EMPTY)).append(';').append(this.time(st, this.parts.get(0), this.best(st))).append(';');
            }
            // broken at this part, with this in the hand
            this.set(WAYS[this.way]);
            if (this.part >= this.parts.size()) {
                this.said.append("[parts differ]");
                this.done();
                return;
            }
            this.fill();
            BlockPos at = this.parts.get(this.part);
            this.there = w.getBlockState(at);
            p.getInventory().clear();
            p.setStackInHand(Hand.MAIN_HAND, this.tool == 0 ? this.best(this.there) : ItemStack.EMPTY);
            if (this.there.getHardness(w, at) < 0.0F) {
                this.said.append("cannot be broken");
                this.done();
                return;
            }
            if (this.tool == 2) {
                p.changeGameMode(GameMode.CREATIVE);
            }
            if (this.tool < 3) {
                p.interactionManager.tryBreakBlock(at);
                this.wait = 6;
            } else if (this.tool == 4) {
                // something goes off right beside it
                p.setInvulnerable(true);
                w.createExplosion(null, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 4.0F, net.minecraft.world.World.ExplosionSourceType.TNT);
                p.setInvulnerable(false);
                this.wait = 6;
            } else if (this.tool >= 5) {
                // a piston runs into it: once it is pushed against what it stands on, hangs from or leans against, and once from the side
                Direction to = WAYS[this.way].equals("wall") ? Direction.EAST : WAYS[this.way].equals("ceiling") ? Direction.UP : Direction.DOWN;
                for (Direction d : this.tool == 5 ? new Direction[]{to} : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST}) {
                    BlockPos from = at.offset(d.getOpposite());
                    while (this.parts.contains(from)) {
                        from = from.offset(d.getOpposite());
                    }
                    BlockPos behind = from.offset(d.getOpposite());
                    if (!this.parts.contains(behind) && w.getBlockState(from).isReplaceable() && w.getBlockState(behind).isReplaceable()) {
                        w.setBlockState(from, Blocks.PISTON.getDefaultState().with(net.minecraft.state.property.Properties.FACING, d), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                        w.setBlockState(behind, Blocks.REDSTONE_BLOCK.getDefaultState(), Block.NOTIFY_ALL);
                        break;
                    }
                }
                this.wait = 14;
            } else {
                // what it stood on, hung from or leant against is gone
                String by = WAYS[this.way];
                for (BlockPos q : BlockPos.iterate(this.o.add(-R, -2, -R), this.o.add(R, 7, R))) {
                    BlockState st = w.getBlockState(q);
                    if (by.equals("wall") ? q.getX() == this.o.getX() + 1 && q.getY() >= this.o.getY() : by.equals("ceiling") ? q.getY() == this.o.getY() + 4 : by.equals("post") ? st.isOf(Blocks.OAK_FENCE) : q.getY() == this.o.getY() - 1) {
                        if (!st.isAir() && !this.parts.contains(q)) {
                            w.setBlockState(q.toImmutable(), Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
                        }
                    }
                }
                this.wait = 14;
            }
            p.changeGameMode(GameMode.SURVIVAL);
        }

        void count() {
            Map<String, Integer> out = new TreeMap<>();
            for (ItemEntity e : w.getEntitiesByClass(ItemEntity.class, this.box(), e -> true)) {
                Identifier id = Registries.ITEM.getId(e.getStack().getItem());
                out.merge(id.getNamespace().equals("dreamrift") ? id.getPath() : id.toString(), e.getStack().getCount(), Integer::sum);
            }
            // (a piston may have moved it: it is looked for all about)
            long left = (this.tool >= 5 ? BlockPos.stream(this.o.add(-R, -2, -R), this.o.add(R, 7, R)).map(BlockPos::toImmutable) : this.parts.stream()).filter(q -> Registries.BLOCK.getId(w.getBlockState(q).getBlock()).getNamespace().equals("dreamrift")).count();
            List<String> live = w.getOtherEntities(p, this.box(), e -> !(e instanceof ItemEntity) && !(e instanceof PlayerEntity) && !(e instanceof net.minecraft.entity.ExperienceOrbEntity)).stream()
                .map(e -> Registries.ENTITY_TYPE.getId(e.getType()).getPath()).toList();
            this.said.append(this.part).append(TOOLS.charAt(this.tool)).append(out).append(left > 0 ? " left " + left : "").append(live.isEmpty() ? "" : " alive " + live)
                .append(this.in == null ? "" : " in it " + this.inCount + " by " + this.filled).append(" | ");
            String id = Registries.ITEM.getId(this.item).getPath();
            if (!OTHERWISE.contains(id)) {
                int own = out.getOrDefault(id, 0), others = out.entrySet().stream().filter(e -> !e.getKey().equals(id) && !e.getKey().contains(":")).mapToInt(Map.Entry::getValue).sum();
                boolean kept = this.in == null || out.getOrDefault(Registries.ITEM.getId(this.in).toString(), 0) == this.inCount;
                boolean right = switch (this.tool) {
                    case 0 -> own == 1 && others == 0 && left == 0 && kept;
                    case 1 -> (own == 1 || own == 0 && this.there.isToolRequired()) && others == 0 && left == 0 && kept;
                    case 2 -> own == 0 && others == 0 && left == 0 && kept;
                    default -> own == 0 && left == this.parts.size() || own == 1 && left == 0 && kept;
                };
                if (!right) {
                    BAD.add(id + " " + this.part + TOOLS.charAt(this.tool) + " " + out + " left " + left + (kept ? "" : ", and what was in it is not all there"));
                }
                if (this.part == 0 && this.tool == 0 && this.parts.size() > 1 && this.whole.contains("N")) {
                    BAD.add(id + ": a piston takes one part of it away from the other (" + this.whole + ")");
                }
            }
            if (++this.tool >= TOOLS.length() || this.tool == 3 && this.part > 0) {
                this.tool = 0;
                if (++this.part >= Math.min(6, this.parts.size())) {
                    this.done();
                }
            }
        }

        void done() {
            ROWS.add(this.said.toString());
            this.item = null;
        }
    }

    private static final Place[] PLACES = new Place[SITES];

    /** One thing after another that comes out of the hand as something that is not a block. */
    private static final class Place {
        final Site at;
        Item item;
        int t, hits, way;
        List<Entity> made = List.of();
        String said = "";

        Place(Site at) {
            this.at = at;
        }

        private List<Entity> all() {
            return w.getOtherEntities(p, this.at.box(), e -> !(e instanceof PlayerEntity) && Registries.ENTITY_TYPE.getId(e.getType()).getNamespace().equals("dreamrift"));
        }

        private boolean put(int how) {
            this.at.base(how == 1 ? "wall" : how == 2 ? "water" : "floor");
            ItemStack stack = new ItemStack(this.item);
            p.getInventory().clear();
            p.setStackInHand(Hand.MAIN_HAND, stack);
            p.setPosition(this.at.o.getX() - 2.5, this.at.o.getY() + (how == 2 ? 5.0 : 0.0), this.at.o.getZ() + 0.5);
            p.setYaw(-90.0F);
            p.setHeadYaw(-90.0F);
            p.setPitch(how == 1 ? 0.0F : 50.0F);
            p.setOnGround(true);
            BlockPos on = how == 1 ? this.at.o.add(1, 2, 0) : how == 2 ? this.at.o.up(4) : this.at.o.down();
            Direction face = how == 1 ? Direction.WEST : Direction.UP;
            try {
                BlockHitResult hit = new BlockHitResult(Vec3d.ofCenter(on).add(Vec3d.of(face.getVector()).multiply(0.5)), face, on, false);
                if (!p.interactionManager.interactBlock(p, w, stack, Hand.MAIN_HAND, hit).isAccepted() && THROWN.contains(Registries.ITEM.getId(this.item).getPath())) {
                    p.interactionManager.interactItem(p, w, stack, Hand.MAIN_HAND);
                }
            } catch (RuntimeException e) {
                Dreamrift.LOG.info("SELFTEST note: " + Registries.ITEM.getId(this.item) + " threw " + e);
            }
            if (p.currentScreenHandler != p.playerScreenHandler) {
                p.closeHandledScreen();
            }
            this.made = this.all();
            return !this.made.isEmpty();
        }

        void next() {
            if (this.item == null) {
                this.item = TODO.poll();
                if (this.item == null) {
                    return;
                }
                this.way = 0;
                while (this.way < 3 && !this.put(this.way)) {
                    this.way++;
                }
                if (this.way == 3) {
                    this.item = null;
                    return;
                }
                this.said = Registries.ITEM.getId(this.item).getPath() + ";ENTITY;" + this.made.stream().map(e -> Registries.ENTITY_TYPE.getId(e.getType()).getPath()).toList() + ";left in hand " + p.getInventory().count(this.item);
                this.t = this.hits = 0;
                return;
            }
            this.t++;
            if (this.t % 14 == 0 && this.hits < 14 && this.made.stream().anyMatch(e -> !e.isRemoved())) {
                this.hits++;
                p.getInventory().clear();
                p.setPosition(this.at.o.getX() - 1.5, this.at.o.getY() + (this.way == 2 ? 5.0 : 0.0), this.at.o.getZ() + 0.5);
                this.made.stream().filter(e -> !e.isRemoved()).forEach(e -> {
                    e.timeUntilRegen = 0;
                    e.damage(p.getDamageSources().playerAttack(p), 4.0F);
                });
            }
            if (this.t > 14 * 15 || this.made.stream().allMatch(Entity::isRemoved) && this.t > this.hits * 14 + 8) {
                Map<String, Integer> out = new TreeMap<>();
                for (ItemEntity e : w.getEntitiesByClass(ItemEntity.class, this.at.box(), e -> true)) {
                    out.merge(Registries.ITEM.getId(e.getStack().getItem()).toString().replace("dreamrift:", ""), e.getStack().getCount(), Integer::sum);
                }
                for (int i = 0; i < p.getInventory().size(); i++) {
                    if (!p.getInventory().getStack(i).isEmpty()) {
                        out.merge("in hand " + Registries.ITEM.getId(p.getInventory().getStack(i).getItem()).getPath(), 1, Integer::sum);
                    }
                }
                ROWS.add(this.said + ";by " + this.hits + " blows " + out + " still there " + this.all().stream().map(e -> Registries.ENTITY_TYPE.getId(e.getType()).getPath()).toList());
                this.at.base("floor");
                this.item = null;
            }
        }
    }

    /** What is used into the air, and not against something. */
    private static final java.util.Set<String> THROWN = java.util.Set.of("raft", "dream_raft", "bed_ship_bottle", "deep_bell", "bed_car", "bed_plane", "bed_plough", "bed_top", "bed_bear", "bed_blanket");

    /** Whether a fire beside it has eaten it after so long that hardly any plank would be left. */
    private static boolean burns(ServerWorld world, BlockPos at, Block what) {
        net.minecraft.world.GameRules.BooleanRule rule = world.getGameRules().get(net.minecraft.world.GameRules.DO_FIRE_TICK);
        boolean was = rule.get(), gone = false;
        rule.set(true, world.getServer());
        for (BlockPos q : BlockPos.iterate(at.add(-5, -2, -5), at.add(5, 7, 5))) {
            world.setBlockState(q, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
        }
        world.setBlockState(at.down(), Blocks.NETHERRACK.getDefaultState(), Block.NOTIFY_LISTENERS);
        world.setBlockState(at.east().down(), Blocks.STONE.getDefaultState(), Block.NOTIFY_LISTENERS);
        world.setBlockState(at.east(), what.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
        for (int i = 0; i < 900 && !gone; i++) {
            world.setBlockState(at, Blocks.FIRE.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
            world.getBlockState(at).scheduledTick(world, at, world.random);
            gone = !world.getBlockState(at.east()).isOf(what);
        }
        for (BlockPos q : BlockPos.iterate(at.add(-5, -2, -5), at.add(5, 7, 5))) {
            world.setBlockState(q, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
        }
        rule.set(was, world.getServer());
        return gone;
    }

    private static int gives(BlockState st, ItemStack by, Item what) {
        return Block.getDroppedStacks(st, w, ALL[0].o, null, p, by).stream().filter(g -> g.isOf(what)).mapToInt(ItemStack::getCount).sum();
    }

    private static String tags(BlockState st) {
        StringBuilder s = new StringBuilder();
        if (st.isIn(BlockTags.PICKAXE_MINEABLE)) {
            s.append("pickaxe ");
        }
        if (st.isIn(BlockTags.AXE_MINEABLE)) {
            s.append("axe ");
        }
        if (st.isIn(BlockTags.SHOVEL_MINEABLE)) {
            s.append("shovel ");
        }
        if (st.isIn(BlockTags.HOE_MINEABLE)) {
            s.append("hoe ");
        }
        if (st.isIn(BlockTags.SWORD_EFFICIENT)) {
            s.append("sword ");
        }
        if (st.isIn(BlockTags.WOOL)) {
            s.append("shears ");
        }
        if (st.isIn(BlockTags.NEEDS_STONE_TOOL)) {
            s.append("stone+ ");
        }
        if (st.isIn(BlockTags.NEEDS_IRON_TOOL)) {
            s.append("iron+ ");
        }
        if (st.isIn(BlockTags.NEEDS_DIAMOND_TOOL)) {
            s.append("diamond+ ");
        }
        return s.toString().trim();
    }

    private static String sound(BlockState st) {
        return st.getSoundGroup().getBreakSound().getId().getPath().replace("block.", "").replace(".break", "");
    }

    public static void script(MinecraftServer server) {
        after(5, () -> {
            w = server.getOverworld();
            p = DevSelfTest.fake(server, "Breaker");
            p.changeGameMode(GameMode.SURVIVAL);
            p.setNoGravity(true);
            for (int i = 0; i < SITES; i++) {
                ALL[i] = new Site(i);
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        w.setChunkForced((ALL[i].o.getX() >> 4) + dx, (ALL[i].o.getZ() >> 4) + dz, true);
                    }
                }
            }
            p.teleport(w, X, HIGH + 2, Z, 0.0F, 0.0F);
            Registries.ITEM.stream().filter(i -> i instanceof BlockItem && Registries.ITEM.getId(i).getNamespace().equals("dreamrift")).forEach(TODO::add);
            Dreamrift.LOG.info("SELFTEST note: " + TODO.size() + " things that are set down");
        });
        after(60, () -> { });
        until("everything has been set down and broken", 60000, () -> {
            boolean busy = false;
            for (Site s : ALL) {
                s.next();
                busy |= s.item != null || s.wait > 0;
            }
            return !busy && TODO.isEmpty();
        });
        // what is set down and is no block: it is struck till it gives way, by one who plays and by one who creates
        after(2, () -> {
            Registries.ITEM.stream().filter(i -> !(i instanceof BlockItem) && Registries.ITEM.getId(i).getNamespace().equals("dreamrift") && !Registries.ITEM.getId(i).getPath().endsWith("spawn_egg")).forEach(TODO::add);
            for (int i = 0; i < SITES; i++) {
                PLACES[i] = new Place(ALL[i]);
            }
        });
        until("everything that is set down and is no block has been struck", 60000, () -> {
            boolean busy = false;
            for (Place s : PLACES) {
                s.next();
                busy |= s.item != null;
            }
            return !busy && TODO.isEmpty();
        });
        after(2, () -> {
            // and what there is of blocks that nobody holds in the hand
            Registries.BLOCK.stream().filter(b -> Registries.BLOCK.getId(b).getNamespace().equals("dreamrift") && Item.fromBlock(b) == Items.AIR).forEach(b -> {
                BlockState st = b.getDefaultState();
                List<String> drops = List.of();
                try {
                    p.getInventory().clear();
                    drops = Block.getDroppedStacks(st, w, ALL[0].o, null, p, new ItemStack(Items.NETHERITE_PICKAXE)).stream().map(s -> s.getCount() + " " + Registries.ITEM.getId(s.getItem())).toList();
                } catch (RuntimeException e) {
                    drops = List.of("threw " + e.getClass().getSimpleName());
                }
                ROWS.add(Registries.BLOCK.getId(b).getPath() + ";NO ITEM;;" + b.getHardness() + ";" + b.getBlastResistance() + ";" + st.isToolRequired() + ";" + tags(st) + ";" + sound(st) + ";;;" + drops + " table " + b.getLootTableId());
            });
            // and what each state of a thing gives, for there may be more than one of it in a block
            List<String> states = new ArrayList<>();
            Registries.ITEM.stream().filter(i -> i instanceof BlockItem && Registries.ITEM.getId(i).getNamespace().equals("dreamrift")).forEach(i -> {
                Block b = ((BlockItem)i).getBlock();
                StringBuilder say = new StringBuilder(Registries.ITEM.getId(i).getPath());
                for (net.minecraft.state.property.Property<?> prop : b.getStateManager().getProperties()) {
                    say.append(" | ").append(prop.getName());
                    for (BlockState st : b.getStateManager().getStates()) {
                        // (this one property away from how it stands by default)
                        if (b.getStateManager().getProperties().stream().allMatch(q -> q == prop || st.get(q).equals(b.getDefaultState().get(q)))) {
                            int n = 0;
                            try {
                                for (ItemStack got : Block.getDroppedStacks(st, w, ALL[0].o, null, p, new ItemStack(Items.NETHERITE_PICKAXE))) {
                                    n += got.isOf(i) ? got.getCount() : 0;
                                }
                            } catch (RuntimeException e) {
                                n = -1;
                            }
                            say.append(' ').append(st.get(prop)).append('=').append(n);
                        }
                    }
                }
                states.add(say.toString());
            });
            try {
                Files.write(Path.of("states.txt"), states);
                Files.write(Path.of("breaks.csv"), ROWS);
            } catch (IOException e) {
                Dreamrift.LOG.error("breaks.csv", e);
            }
            for (Site s : ALL) {
                s.base("floor");
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        w.setChunkForced((s.o.getX() >> 4) + dx, (s.o.getZ() >> 4) + dz, false);
                    }
                }
            }
            server.getPlayerManager().remove(p);
            BAD.forEach(b -> Dreamrift.LOG.info("SELFTEST note: broken otherwise than one would think: " + b));
            check("things have been set down and broken: " + ROWS.size(), ROWS.size() > 300);
            check("each comes back as one and whole, with what was in it, at whichever part it is struck; to one who creates nothing comes back; and nothing is left hanging", BAD.isEmpty());
            check("whatever is hard to break has a tool for it", () -> Registries.BLOCK.stream().filter(b -> Registries.BLOCK.getId(b).getNamespace().equals("dreamrift") && Item.fromBlock(b) != Items.AIR && b.getHardness() >= 1.0F)
                .filter(b -> tags(b.getDefaultState()).isEmpty()).peek(b -> Dreamrift.LOG.info("SELFTEST note: no tool for " + b)).count() == 0);
            check("leaves are had by shears, and ore by a soft touch", () -> {
                ItemStack soft = new ItemStack(Items.DIAMOND_PICKAXE);
                soft.addEnchantment(net.minecraft.enchantment.Enchantments.SILK_TOUCH, 1);
                BlockState leaves = com.windykindy49.dreamrift.registry.ModBlocks.SLEEP_LEAVES.getDefaultState(), ore = com.windykindy49.dreamrift.registry.ModBlocks.ONIRITE_ORE.getDefaultState();
                return gives(leaves, new ItemStack(Items.SHEARS), leaves.getBlock().asItem()) == 1 && gives(leaves, soft, leaves.getBlock().asItem()) == 1 && gives(ore, soft, ore.getBlock().asItem()) == 1
                    && gives(ore, new ItemStack(Items.DIAMOND_PICKAXE), com.windykindy49.dreamrift.registry.ModItems.RAW_ONIRITE) == 1;
            });
            check("planks, cloth, paper and carpets of the mod burn awake as the game's own do", () -> List.of("hotel_panel_walnut", "sleep_planks", "hotel_velvet", "hotel_wallpaper_damask_red", "hotel_runner_red", "deep_linen", "sleep_leaves").stream()
                .allMatch(id -> burns(w, ALL[0].o, Registries.BLOCK.get(Dreamrift.id(id)))));
            check("what burns keeps nothing in it, and lava lights it", () -> {
                StringBuilder wrong = new StringBuilder();
                int n = 0;
                for (Block b : Registries.BLOCK) {
                    if (Registries.BLOCK.getId(b).getNamespace().equals(Dreamrift.ID) && net.fabricmc.fabric.api.registry.FlammableBlockRegistry.getDefaultInstance().get(b).getSpreadChance() > 0) {
                        n++;
                        if (b instanceof net.minecraft.block.BlockEntityProvider || !b.getDefaultState().isBurnable()) {
                            wrong.append(' ').append(Registries.BLOCK.getId(b).getPath());
                        }
                    }
                }
                Dreamrift.LOG.info("SELFTEST note: {} things burn;{}", n, wrong);
                return n > 150 && wrong.isEmpty();
            });
            check("wood of the mod heats a furnace as planks do, cloth as wool does, and a door does not vanish in it unasked", () -> List.of("hotel_panel_walnut", "sleep_planks", "sleep_log", "hotel_table", "hotel_velvet", "hotel_runner_red", "deep_linen").stream()
                .allMatch(id -> net.minecraft.block.entity.AbstractFurnaceBlockEntity.canUseAsFuel(new ItemStack(Registries.BLOCK.get(Dreamrift.id(id)))))
                && !net.minecraft.block.entity.AbstractFurnaceBlockEntity.canUseAsFuel(new ItemStack(com.windykindy49.dreamrift.hotel.HotelBlocks.WARDROBE)));
            check("a curtain in a doorway burns whole: no half is left hanging", () -> {
                BlockPos o = ALL[0].o;
                Block p = com.windykindy49.dreamrift.hotel.HotelBlocks.PORTIERE;
                net.minecraft.world.GameRules.BooleanRule rule = w.getGameRules().get(net.minecraft.world.GameRules.DO_FIRE_TICK);
                boolean was = rule.get();
                rule.set(true, server);
                for (BlockPos q : BlockPos.iterate(o.add(-5, -2, -5), o.add(5, 7, 5))) {
                    w.setBlockState(q, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
                }
                w.setBlockState(o.east().down(), Blocks.STONE.getDefaultState(), Block.NOTIFY_LISTENERS);
                w.setBlockState(o, Blocks.NETHERRACK.getDefaultState(), Block.NOTIFY_LISTENERS);
                w.setBlockState(o.east(), p.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                w.setBlockState(o.east().up(), p.getDefaultState().with(net.minecraft.state.property.Properties.DOUBLE_BLOCK_HALF, net.minecraft.block.enums.DoubleBlockHalf.UPPER), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                for (int i = 0; i < 900 && w.getBlockState(o.east().up()).isOf(p); i++) {
                    w.setBlockState(o.up(), Blocks.FIRE.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
                    w.getBlockState(o.up()).scheduledTick(w, o.up(), w.random);
                }
                boolean gone = !w.getBlockState(o.east().up()).isOf(p) && !w.getBlockState(o.east()).isOf(p);
                for (BlockPos q : BlockPos.iterate(o.add(-5, -2, -5), o.add(5, 7, 5))) {
                    w.setBlockState(q, Blocks.AIR.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE | Block.SKIP_DROPS);
                }
                w.getEntitiesByType(net.minecraft.entity.EntityType.ITEM, new net.minecraft.util.math.Box(o).expand(8.0), e -> true).forEach(net.minecraft.entity.Entity::discard);
                rule.set(was, server);
                return gone;
            });
            check("in every world of the mod its things are spared, in none of the game's", () -> {
                BlockState st = com.windykindy49.dreamrift.hotel.HotelBlocks.VELVET.getDefaultState();
                boolean right = true;
                for (ServerWorld any : server.getWorlds()) {
                    right &= com.windykindy49.dreamrift.core.Burning.spared(any, st) == any.getRegistryKey().getValue().getNamespace().equals(Dreamrift.ID)
                        && !com.windykindy49.dreamrift.core.Burning.spared(any, Blocks.OAK_PLANKS.getDefaultState());
                }
                return right;
            });
            check("doors, beds and what keeps something in it do not, as there", () -> List.of("hotel_door_walnut", "hotel_bed", "sleep_bed", "hotel_wardrobe", "hotel_suitcase_large", "twin_chest", "stone_owl").stream()
                .noneMatch(id -> burns(w, ALL[0].o, Registries.BLOCK.get(Dreamrift.id(id)))));
            check("in a dream nothing of the mod burns, though the game's own planks do", () -> {
                ServerWorld dreams = com.windykindy49.dreamrift.core.DreamWorld.world(server);
                BlockPos there = new BlockPos(30000, 200, 30000);
                dreams.getChunk(there);
                return burns(dreams, there, Blocks.OAK_PLANKS) && !burns(dreams, there, com.windykindy49.dreamrift.registry.ModBlocks.SLEEP_PLANKS) && !burns(dreams, there, com.windykindy49.dreamrift.hotel.HotelBlocks.VELVET);
            });
            check("a lantern gives its pollen, a clam its pearl, and incense that has burnt is no new one", () -> {
                BlockState lantern = com.windykindy49.dreamrift.registry.ModBlocks.MOTH_LANTERN.getDefaultState().with(com.windykindy49.dreamrift.block.MothLanternBlock.POLLEN, 3);
                BlockState clam = com.windykindy49.dreamrift.deep.DeepThings.CLAM.getDefaultState().with(com.windykindy49.dreamrift.deep.block.DeepBlocks.Clam.PEARL, true);
                BlockState cone = com.windykindy49.dreamrift.registry.ModBlocks.SLEEP_INCENSE.getDefaultState();
                ItemStack old = Block.getDroppedStacks(cone.with(com.windykindy49.dreamrift.block.SleepBlocks.Incense.BURNT, 2), w, ALL[0].o, null, p, ItemStack.EMPTY).get(0), fresh = Block.getDroppedStacks(cone, w, ALL[0].o, null, p, ItemStack.EMPTY).get(0);
                return gives(lantern, ItemStack.EMPTY, com.windykindy49.dreamrift.registry.ModItems.DREAM_POLLEN) == 3 && gives(clam, ItemStack.EMPTY, com.windykindy49.dreamrift.deep.DeepThings.PEARL) == 1
                    && !fresh.hasNbt() && old.hasNbt() && old.getSubNbt("BlockStateTag") != null && "2".equals(old.getSubNbt("BlockStateTag").getString("burnt"));
            });
        });
    }
}
