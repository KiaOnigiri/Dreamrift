package com.windykindy49.dreamrift.hotel;

import com.mojang.authlib.GameProfile;
import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.hotel.entity.PapererEntity;
import com.windykindy49.dreamrift.hotel.room.AsleepRoom;
import com.windykindy49.dreamrift.hotel.room.BehindRoom;
import com.windykindy49.dreamrift.hotel.room.DollhouseRoom;
import com.windykindy49.dreamrift.hotel.room.PartyRoom;
import com.windykindy49.dreamrift.hotel.room.Untrue;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOutboundHandlerAdapter;
import io.netty.channel.ChannelPromise;
import io.netty.channel.embedded.EmbeddedChannel;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkSide;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.c2s.play.CustomPayloadC2SPacket;
import net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

/**
 * A guest without a game behind them, for the checks: they walk through the rooms as a player would, find the way round the furniture on the real shapes of the
 * blocks, lay hands on things, and know the rule of every room.
 */
public final class HotelBot {
    public static final double WALK = 0.2158, RUN = 0.2806, TIPTOE = 0.0648, SWIM = 0.13;
    private static final List<HotelBot> ALL = new ArrayList<>();

    private record Step(String what, int most, BooleanSupplier run) {
    }

    public final ServerPlayerEntity p;
    /** What the hotel has told this guest's game, by channel, the last word of each last. */
    public final Map<String, List<byte[]>> heard = new HashMap<>();
    /** What this guest has been told in words: messages of the game and lines of others, the last one last; and what all of them have been told, and whether in the chat. */
    public final List<net.minecraft.text.Text> told = new ArrayList<>();
    static final List<net.minecraft.network.packet.s2c.play.GameMessageS2CPacket> TOLD = new ArrayList<>();
    /** What their game takes them to know and to be under. */
    public int level;
    public final Set<net.minecraft.entity.effect.StatusEffect> under = new java.util.HashSet<>();
    /** How wide their game takes the world to be. */
    public double edge;
    private final Deque<Step> todo = new ArrayDeque<>();
    private int inStep;
    private List<Vec3d> path;
    private Vec3d goal;
    private int at;
    /** The way is one through water that hangs in a room, not one on foot. */
    private boolean swims;
    private Vec3d put;
    /** Whether it minds who looks in on it, and what it has to do for that: the bed it goes to, for how many ticks it has been about it. */
    public boolean minds = true;
    HotelWays.Bed bed;
    int minded;
    /** Cells it does not set foot in. */
    Set<BlockPos> avoid = Set.of();
    public double speed = WALK;
    public boolean backwards;
    /** What went wrong on the way, in words. */
    public final List<String> trouble = new ArrayList<>();
    /** The rooms they have been through, in order. */
    public final List<String> went = new ArrayList<>();
    private Room last;
    public int carried;

    private HotelBot(ServerPlayerEntity p) {
        this.p = p;
    }

    // ------------------------------------------------------------------------------------------------ who they are

    /** The hands of a bot for a player who has come by themselves. */
    static HotelBot of(ServerPlayerEntity player) {
        return new HotelBot(player);
    }

    public static HotelBot join(MinecraftServer server, String name) {
        ServerPlayerEntity player = new ServerPlayerEntity(server, server.getOverworld(), new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()), name));
        HotelBot bot = new HotelBot(player);
        ClientConnection wire = new ClientConnection(NetworkSide.SERVERBOUND);
        EmbeddedChannel pipe = new EmbeddedChannel();
        // nothing that is sent is kept, but what the hotel says
        pipe.pipeline().addLast("ears", new ChannelOutboundHandlerAdapter() {
            @Override
            public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) {
                if (msg instanceof CustomPayloadS2CPacket c && c.getChannel().getNamespace().equals("dreamrift") && c.getChannel().getPath().matches("(hotel|own|wing)_.*")) {
                    PacketByteBuf b = c.getData();
                    byte[] all = new byte[b.readableBytes()];
                    b.getBytes(b.readerIndex(), all);
                    bot.heard.computeIfAbsent(c.getChannel().getPath(), k -> new ArrayList<>()).add(all);
                }
                if (msg instanceof net.minecraft.network.packet.s2c.play.WorldBorderInitializeS2CPacket e) {
                    bot.edge = e.getSizeLerpTarget();
                } else if (msg instanceof net.minecraft.network.packet.s2c.play.WorldBorderSizeChangedS2CPacket e) {
                    bot.edge = e.getSizeLerpTarget();
                }
                if (msg instanceof net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket l) {
                    bot.sentTo = l.getTeleportId();
                }
                // (a game makes itself another body for every world, and that one knows only what it is told)
                if (msg instanceof net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket) {
                    bot.level = 0;
                    bot.under.clear();
                } else if (msg instanceof net.minecraft.network.packet.s2c.play.ExperienceBarUpdateS2CPacket x) {
                    // (the names of the two are changed about: this one is the level)
                    bot.level = x.getExperience();
                } else if (msg instanceof net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket x && x.getEntityId() == player.getId()) {
                    bot.under.add(x.getEffectId());
                }
                if (msg instanceof net.minecraft.network.packet.s2c.play.GameMessageS2CPacket m) {
                    bot.told.add(m.content());
                    TOLD.add(m);
                }
                promise.setSuccess();
            }
        });
        pipe.pipeline().addLast("packet_handler", wire);
        pipe.pipeline().fireChannelActive();
        server.getPlayerManager().onPlayerConnect(wire, player);
        player.changeGameMode(GameMode.SURVIVAL);
        PacketByteBuf names = PacketByteBufs.create();
        StringBuilder all = new StringBuilder();
        for (Identifier id : new Identifier[]{HotelNet.WIPE, HotelNet.TREMBLE, HotelNet.NUMBER, HotelNet.RULES, HotelNet.BOOK, HotelNet.SKY, HotelNet.STRUGGLE, HotelNet.BUTTONS, HotelNet.PLACE, HotelNet.FLIP, HotelNet.FLOORS, HotelNet.WHOM, HotelNet.TIME, HotelNet.NOTE}) {
            all.append(all.length() == 0 ? "" : "\0").append(id);
        }
        for (Identifier id : HotelOpen.CHANNELS) {
            all.append(all.length() == 0 ? "" : "\0").append(id);
        }
        names.writeBytes(all.toString().getBytes(java.nio.charset.StandardCharsets.US_ASCII));
        player.networkHandler.onCustomPayload(new CustomPayloadC2SPacket(new Identifier("minecraft", "register"), names));
        ALL.add(bot);
        return bot;
    }

    public void leaveGame() {
        this.p.networkHandler.onDisconnected(net.minecraft.text.Text.literal("left"));
        ALL.remove(this);
    }

    /** The last thing said on a channel, or null. */
    public PacketByteBuf word(String channel) {
        List<byte[]> l = this.heard.get(channel);
        return l == null || l.isEmpty() ? null : new PacketByteBuf(io.netty.buffer.Unpooled.wrappedBuffer(l.get(l.size() - 1)));
    }

    /** The key of a text, or the text itself if it has none. */
    static String key(Object text) {
        return text instanceof net.minecraft.text.Text t ? t.getContent() instanceof net.minecraft.text.TranslatableTextContent c ? c.getKey() : t.getString() : String.valueOf(text);
    }

    /** What stood in the holes of the last message of this name (message.dreamrift.hotel.…), or null if it was never sent. */
    public List<String> told(String name) {
        for (int i = this.told.size() - 1; i >= 0; i--) {
            if (key(this.told.get(i)).equals("message.dreamrift.hotel." + name)) {
                return java.util.Arrays.stream(((net.minecraft.text.TranslatableTextContent)this.told.get(i).getContent()).getArgs()).map(HotelBot::key).toList();
            }
        }
        return null;
    }

    /** Whether the Porter has said this line, in the chat and under his own name. */
    public boolean porterSaid(String line) {
        return this.told.stream().anyMatch(t -> t.getContent() instanceof net.minecraft.text.TranslatableTextContent c && c.getKey().equals("chat.type.text")
            && key(c.getArgs()[0]).equals("entity.dreamrift.hotel_porter") && key(c.getArgs()[1]).equals("hotel.dreamrift.porter." + line));
    }

    public Lodger lodger() {
        return Stay.lodger(this.p);
    }

    public Room room() {
        Lodger l = this.lodger();
        return l == null ? null : l.room;
    }

    // ------------------------------------------------------------------------------------------------ the tick

    static void tickAll() {
        for (HotelBot b : new ArrayList<>(ALL)) {
            b.tick();
        }
    }

    static void forget() {
        ALL.clear();
    }

    private void tick() {
        Lodger l = this.lodger();
        if (l != null && l.room != this.last && l.room != null) {
            this.last = l.room;
            this.went.add(l.room.toString());
        }
        this.diary(l);
        if (l != null && l.heldBy instanceof PapererEntity) {
            // tear loose
            this.p.setSneaking(!this.p.isSneaking());
            this.path = null;
            return;
        }
        if (l != null && (l.crossing != null || l.heldBy != null)) {
            this.path = null;
            return;
        }
        Step s = this.todo.peek();
        if (s == null) {
            return;
        }
        if (this.minds && (HotelWays.minds(this) || HotelWays3.minds(this))) {
            return;
        }
        this.inStep++;
        boolean done;
        try {
            done = s.run.getAsBoolean();
        } catch (Throwable e) {
            Dreamrift.LOG.error("SELFTEST note: the bot stumbled over " + s.what, e);
            this.trouble.add(s.what + ": " + e);
            done = true;
        }
        if (!done && this.inStep > s.most) {
            this.trouble.add("too long: " + s.what + " at " + this.p.getPos() + " in " + this.room());
            done = true;
        }
        if (done && this.todo.peek() == s) {
            this.todo.poll();
            this.inStep = 0;
            this.path = null;
        }
    }

    /** What they were about of late, to be read when somebody has put them out. */
    private final Deque<String> diary = new ArrayDeque<>();

    /** Says what the last ten seconds were like, if there is still something to be done. */
    void tell() {
        if (!this.todo.isEmpty()) {
            Dreamrift.LOG.info("SELFTEST note: still at '" + this.todo.peek().what + "':" + String.join("", this.diary));
        }
    }

    private void diary(Lodger l) {
        if (l == null) {
            if (!this.diary.isEmpty() && !this.todo.isEmpty()) {
                Dreamrift.LOG.info("SELFTEST note: put out in the middle of '" + this.todo.peek().what + "':" + String.join("", this.diary));
            }
            this.diary.clear();
            return;
        }
        if (l.room != null && l.stay.ticks % 5 == 0) {
            Vec3d q = this.p.getPos().subtract(Vec3d.of(l.room.at));
            StringBuilder b = new StringBuilder(String.format(java.util.Locale.ROOT, "\n    %d %s %.1f %.1f %.1f%s%s%s '%s'", l.stay.ticks, l.room, q.x, q.y, q.z, l.lies() ? " lies" : "", l.heldBy != null ? " held" : "", l.crossing() ? " crosses" : "",
                this.todo.isEmpty() ? "" : this.todo.peek().what));
            for (Entity e : this.p.getWorld().getOtherEntities(this.p, l.room.space().expand(3.0), e -> e instanceof com.windykindy49.dreamrift.hotel.entity.MatronEntity || e instanceof com.windykindy49.dreamrift.hotel.entity.EchoEntity || e instanceof com.windykindy49.dreamrift.hotel.entity.NeighbourEntity)) {
                b.append(e instanceof com.windykindy49.dreamrift.hotel.entity.MatronEntity m ? String.format(java.util.Locale.ROOT, "; she %.1f off at %.1f %.1f %.1f, state %d %s", m.distanceTo(this.p), m.getX() - l.room.at.getX(), m.getY() - l.room.at.getY(), m.getZ() - l.room.at.getZ(), m.state(), m.mind()) : String.format(java.util.Locale.ROOT, "; %s %.1f off", e instanceof com.windykindy49.dreamrift.hotel.entity.EchoEntity ? "echo" : "neighbour", e.distanceTo(this.p)));
            }
            this.diary.addLast(b.toString());
            while (this.diary.size() > 40) {
                this.diary.removeFirst();
            }
        }
    }

    public boolean idle() {
        return this.todo.isEmpty();
    }

    public void stop() {
        this.todo.clear();
        this.inStep = 0;
        this.path = null;
    }

    public HotelBot then(String what, int most, BooleanSupplier run) {
        this.todo.add(new Step(what, most, run));
        return this;
    }

    public HotelBot now(String what, Runnable run) {
        return this.then(what, 1, () -> {
            run.run();
            return true;
        });
    }

    public HotelBot rest(int ticks) {
        int[] n = {ticks};
        return this.then("rest", ticks + 5, () -> --n[0] <= 0);
    }

    // ------------------------------------------------------------------------------------------------ feet

    public void moveTo(Vec3d at, float yaw, float pitch) {
        this.p.refreshPositionAndAngles(at.x, at.y, at.z, yaw, pitch);
        this.p.setHeadYaw(yaw);
        this.p.setOnGround(true);
        this.p.getServerWorld().getChunkManager().updatePosition(this.p);
        this.put = this.p.getPos();
        this.brush();
    }

    /** The last place the server has sent this one to, by its number, if that has not been answered yet; -1 if it has. */
    private int sentTo = -1;

    /** Stands somewhere, as the game of somebody who plays has it: whatever the server has said of where they are is answered first. */
    public void stand(Vec3d at, float yaw) {
        this.answer();
        this.moveTo(at, yaw, 0.0F);
        this.p.networkHandler.syncWithPlayerPosition();
    }

    private void answer() {
        if (this.sentTo >= 0) {
            int n = this.sentTo;
            this.sentTo = -1;
            this.p.networkHandler.onTeleportConfirm(new net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket(n));
        }
    }

    /** Makes a step the way the game of somebody who plays tells the server of one. */
    public void stride(Vec3d to) {
        this.answer();
        this.p.networkHandler.onPlayerMove(new net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround(to.x, to.y, to.z, true));
        this.put = this.p.getPos();
    }

    /** What one stands in notices it. A player's own steps see to that; nobody's steps move this one. */
    private void brush() {
        ServerWorld w = this.p.getServerWorld();
        Box b = this.p.getBoundingBox().contract(1.0E-7);
        for (BlockPos q : BlockPos.iterate(BlockPos.ofFloored(b.minX, b.minY, b.minZ), BlockPos.ofFloored(b.maxX, b.maxY, b.maxZ))) {
            w.getBlockState(q).onEntityCollision(w, q, this.p);
            if (this.p.getWorld() != w) {
                this.put = this.p.getPos();
                return;
            }
        }
    }

    public void look(Vec3d at) {
        Vec3d d = at.subtract(this.p.getEyePos());
        float yaw = (float)(MathHelper.atan2(d.z, d.x) * 180.0 / Math.PI) - 90.0F;
        float pitch = (float)(-(MathHelper.atan2(d.y, d.horizontalLength()) * 180.0 / Math.PI));
        this.p.setYaw(MathHelper.wrapDegrees(yaw));
        this.p.setPitch(pitch);
        this.p.setHeadYaw(this.p.getYaw());
    }

    /** Turns to another side of the world. */
    public void turn(float yaw) {
        this.p.setYaw(yaw);
        this.p.setHeadYaw(yaw);
    }

    /** One tick of a body: breath, hunger, what lies about and is picked up. For one who plays the server sees to that; this one lives only when it is told to. */
    public void live() {
        Vec3d at = this.p.getPos();
        float yaw = this.p.getYaw(), pitch = this.p.getPitch();
        this.p.playerTick();
        this.p.refreshPositionAndAngles(at.x, at.y, at.z, yaw, pitch);
    }

    /** What comes next is somewhere else: the way there is looked for anew. */
    void elsewhere() {
        this.path = null;
    }

    /** One tick of walking there, or of swimming, if there is no way on foot. Returns 1 on arrival, 0 on the way, -1 if there is no way. */
    public int step(Vec3d to) {
        if (this.put != null && this.p.getPos().squaredDistanceTo(this.put) > 0.01 || this.goal == null || this.goal.squaredDistanceTo(to) > 1.0E-4) {
            // (somebody has put them elsewhere, or they have something else in mind now)
            this.path = null;
            this.goal = to;
        }
        if (this.path == null) {
            this.path = path(this.p.getServerWorld(), this.p.getPos(), to, this.avoid);
            this.at = 0;
            this.swims = this.path == null;
            if (this.swims) {
                this.path = HotelWays.swim(this.p.getServerWorld(), this.p.getPos(), to);
            }
            if (this.path == null) {
                return -1;
            }
        }
        if (this.swims) {
            if (this.at < this.path.size()) {
                Vec3d d = this.path.get(this.at).subtract(this.p.getPos());
                boolean there = d.length() < SWIM;
                this.moveTo(this.p.getPos().add(there ? d : d.normalize().multiply(SWIM)), this.p.getYaw(), this.p.getPitch());
                this.at += there ? 1 : 0;
            }
            return this.at >= this.path.size() ? 1 : 0;
        }
        double left = this.speed;
        Vec3d pos = this.p.getPos();
        Vec3d dir = Vec3d.ZERO;
        while (left > 1.0E-6 && this.at < this.path.size()) {
            Vec3d g = this.path.get(this.at);
            Vec3d d = new Vec3d(g.x - pos.x, 0.0, g.z - pos.z);
            double l = d.length();
            if (l <= left) {
                dir = l > 1.0E-6 ? d : dir;
                pos = g;
                left -= l;
                this.at++;
            } else {
                dir = d;
                Vec3d q = pos.add(d.multiply(left / l));
                // up at the first half of a step, down at the second
                double y = g.y > pos.y ? g.y : l < 0.5 ? g.y : pos.y;
                pos = new Vec3d(q.x, y, q.z);
                left = 0.0;
            }
        }
        float yaw = dir.horizontalLengthSquared() < 1.0E-8 ? this.p.getYaw() : (float)(MathHelper.atan2(dir.z, dir.x) * 180.0 / Math.PI) - 90.0F;
        if (this.backwards && dir.horizontalLengthSquared() >= 1.0E-8) {
            yaw += 180.0F;
        }
        this.moveTo(pos, MathHelper.wrapDegrees(yaw), this.p.getPitch());
        return this.at >= this.path.size() ? 1 : 0;
    }

    public HotelBot go(String what, int most, Supplier<Vec3d> to) {
        Vec3d[] goal = new Vec3d[1];
        return this.then("go " + what, most, () -> {
            if (goal[0] == null) {
                goal[0] = to.get();
            }
            int k = this.step(goal[0]);
            if (k < 0) {
                this.trouble.add("no way: " + what + " from " + this.p.getPos() + " to " + goal[0] + " in " + this.room());
            }
            return k != 0;
        });
    }

    // ---- the way round the furniture

    static boolean free(World w, double x, double y, double z) {
        return w.isSpaceEmpty(null, new Box(x - 0.3, y + 1.0E-4, z - 0.3, x + 0.3, y + 1.8, z + 0.3));
    }

    /** How high one stands in this cell, or NaN if one cannot. */
    static double stand(World w, BlockPos c) {
        double x = c.getX() + 0.5, z = c.getZ() + 0.5;
        boolean below = free(w, x, c.getY() - 0.0625, z);
        for (int i = 0; i < 16; i++) {
            double y = c.getY() + i / 16.0;
            boolean f = free(w, x, y, z);
            if (f && !below) {
                return y;
            }
            below = f;
        }
        return Double.NaN;
    }

    /** Whether a body gets from one place to the middle of a cell at this height without touching anything. */
    private static boolean clear(World w, Vec3d from, BlockPos to, double y) {
        for (int k = 0; k <= 8; k++) {
            if (!free(w, MathHelper.lerp(k / 8.0, from.x, to.getX() + 0.5), y, MathHelper.lerp(k / 8.0, from.z, to.getZ() + 0.5))) {
                return false;
            }
        }
        return true;
    }

    private record Node(BlockPos cell, double y, double cost, double guess) {
    }

    /** The way from one point to another on foot, over what one can step on and jump on to; null if there is none. */
    public static List<Vec3d> path(ServerWorld w, Vec3d from, Vec3d to) {
        return path(w, from, to, Set.of());
    }

    private static List<Vec3d> path(ServerWorld w, Vec3d from, Vec3d to, Set<BlockPos> avoid) {
        BlockPos a = BlockPos.ofFloored(from.x, from.y + 0.01, from.z), b = BlockPos.ofFloored(to.x, to.y + 0.01, to.z);
        // (what is not loaded has no shape: a player's own game has it all, a server in a hurry may not have it yet)
        for (int cx = Math.min(a.getX(), b.getX()) - 20 >> 4; cx <= Math.max(a.getX(), b.getX()) + 20 >> 4; cx++) {
            for (int cz = Math.min(a.getZ(), b.getZ()) - 20 >> 4; cz <= Math.max(a.getZ(), b.getZ()) + 20 >> 4; cz++) {
                w.getChunk(cx, cz);
            }
        }
        Map<BlockPos, Double> heights = new HashMap<>(), best = new HashMap<>();
        Map<BlockPos, BlockPos> back = new HashMap<>();
        double y0 = stand(w, a);
        if (Double.isNaN(y0)) {
            y0 = from.y;
        }
        heights.put(a, y0);
        best.put(a, 0.0);
        PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingDouble(Node::guess));
        open.add(new Node(a, y0, 0.0, Math.sqrt(a.getSquaredDistance(b))));
        Set<BlockPos> closed = new HashSet<>();
        BlockPos end = null;
        while (!open.isEmpty() && closed.size() < 24000) {
            Node n = open.poll();
            if (!closed.add(n.cell)) {
                continue;
            }
            if (n.cell.getX() == b.getX() && n.cell.getZ() == b.getZ() && Math.abs(n.y - to.y) < 0.9) {
                end = n.cell;
                break;
            }
            for (Direction d : Direction.Type.HORIZONTAL) {
                for (int dy = 1; dy >= -3; dy--) {
                    BlockPos c = n.cell.offset(d).up(dy);
                    double y = heights.computeIfAbsent(c, k -> stand(w, k));
                    if (Double.isNaN(y) || avoid.contains(c)) {
                        continue;
                    }
                    double up = y - n.y;
                    if (up > 1.2 || up < -3.0) {
                        continue;
                    }
                    boolean ok = clear(w, n.cell.equals(a) ? from : n.cell.toCenterPos(), c, Math.max(y, n.y));
                    if (!ok) {
                        continue;
                    }
                    double cost = n.cost + 1.0 + (up > 0.6 ? 1.5 : 0.0);
                    if (cost < best.getOrDefault(c, Double.MAX_VALUE)) {
                        best.put(c, cost);
                        back.put(c, n.cell);
                        open.add(new Node(c, y, cost, cost + Math.sqrt(c.getSquaredDistance(b))));
                    }
                }
                // over a gap of one block, with a leap
                for (int dy = 1; dy >= -1; dy--) {
                    BlockPos c = n.cell.offset(d, 2).up(dy);
                    double y = heights.computeIfAbsent(c, k -> stand(w, k));
                    if (Double.isNaN(y) || y - n.y > 0.9 || avoid.contains(c)) {
                        continue;
                    }
                    boolean ok = clear(w, n.cell.equals(a) ? from : n.cell.toCenterPos(), c, Math.max(y, n.y) + 0.25);
                    double cost = n.cost + 4.0;
                    if (ok && cost < best.getOrDefault(c, Double.MAX_VALUE)) {
                        best.put(c, cost);
                        back.put(c, n.cell);
                        open.add(new Node(c, y, cost, cost + Math.sqrt(c.getSquaredDistance(b))));
                    }
                }
            }
        }
        if (end == null) {
            return null;
        }
        List<Vec3d> out = new ArrayList<>();
        for (BlockPos c = end; c != null; c = back.get(c)) {
            out.add(new Vec3d(c.getX() + 0.5, heights.get(c), c.getZ() + 0.5));
        }
        Collections.reverse(out);
        out.remove(0);
        return out;
    }

    /** A cell beside a block from which it can be reached, or null. */
    public static Vec3d beside(ServerWorld w, Vec3d from, BlockPos b) {
        for (int dx = -3; dx <= 3; dx += 6) {
            for (int dz = -3; dz <= 3; dz += 6) {
                w.getChunk(b.add(dx, 0, dz));
            }
        }
        Vec3d best = null;
        double d = 1.0E9;
        for (int dy = 0; dy >= -2; dy--) {
            for (int r = 1; r <= 2; r++) {
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        BlockPos c = b.add(dx, dy, dz);
                        if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                            continue;
                        }
                        double y = stand(w, c);
                        if (Double.isNaN(y)) {
                            continue;
                        }
                        Vec3d v = new Vec3d(c.getX() + 0.5, y, c.getZ() + 0.5);
                        double k = v.squaredDistanceTo(from) + r * 40.0;
                        if (k < d && path(w, from, v) != null) {
                            d = k;
                            best = v;
                        }
                    }
                }
            }
            if (best != null) {
                return best;
            }
        }
        return best;
    }

    // ------------------------------------------------------------------------------------------------ hands

    /** A right click on a block with what is in the hand, as the game itself would hand it on. */
    public boolean use(BlockPos pos) {
        this.look(pos.toCenterPos());
        return this.useAsLooking(pos);
    }

    public boolean useAsLooking(BlockPos pos) {
        Vec3d c = pos.toCenterPos();
        Direction side = Direction.getFacing(this.p.getX() - c.x, 0.0, this.p.getZ() - c.z);
        BlockHitResult hit = new BlockHitResult(c.add(side.getOffsetX() * 0.5, 0.0, side.getOffsetZ() * 0.5), side, pos, false);
        return this.p.interactionManager.interactBlock(this.p, this.p.getWorld(), this.p.getMainHandStack(), Hand.MAIN_HAND, hit).isAccepted();
    }

    /** A left click on a block. */
    public void strike(BlockPos pos) {
        this.look(pos.toCenterPos());
        net.fabricmc.fabric.api.event.player.AttackBlockCallback.EVENT.invoker().interact(this.p, this.p.getWorld(), Hand.MAIN_HAND, pos, Direction.UP);
    }

    /** Takes up whatever lies about within two blocks. */
    public int gather() {
        return this.gather(2.5, 1.5);
    }

    private int gather(double about, double above) {
        int n = 0;
        for (ItemEntity e : this.p.getWorld().getEntitiesByClass(ItemEntity.class, this.p.getBoundingBox().expand(about, above, about), x -> true)) {
            e.setPickupDelay(0);
            e.onPlayerCollision(this.p);
            n++;
        }
        return n;
    }

    public void touch(Entity e) {
        this.look(e.getEyePos());
        this.p.interact(e, Hand.MAIN_HAND);
    }

    public int count(net.minecraft.item.Item item) {
        return this.p.getInventory().count(item);
    }

    // ------------------------------------------------------------------------------------------------ through a room by its rule

    /** Goes on through the hotel, room by room and by the rule of each, until so is true. */
    public HotelBot onUntil(String what, int most, BooleanSupplier so) {
        return this.then(what, most, () -> {
            if (so.getAsBoolean()) {
                return true;
            }
            Room r = this.room();
            if (r != null) {
                this.through(r, so);
            }
            return false;
        });
    }

    /** Puts the steps through one room in front of everything else. */
    private void through(Room r, BooleanSupplier so) {
        List<Step> before = new ArrayList<>();
        Deque<Step> rest = new ArrayDeque<>(this.todo);
        this.todo.clear();
        this.solve(r);
        // the steps are over as soon as one is out of the room, however one came out of it
        List<Step> steps = new ArrayList<>(this.todo);
        this.todo.clear();
        for (Step s : steps) {
            before.add(new Step(s.what, s.most, () -> so.getAsBoolean() || this.room() != null && this.room() != r || s.run.getAsBoolean()));
        }
        this.todo.addAll(before);
        this.todo.addAll(rest);
        this.inStep = 0;
        this.path = null;
    }

    /** What one does in a room of this kind to get out of it by its door. */
    public void solve(Room r) {
        this.speed = WALK;
        this.backwards = false;
        this.p.setSneaking(false);
        this.p.setSprinting(false);
        this.p.setPitch(0.0F);
        if (HotelWays3.solve(this, r) || HotelWays.solve(this, r)) {
            this.now("walks as usual", this::plainly);
            return;
        }
        switch (r.plan.kind) {
            case "stairs" -> {
                // down the stairs backwards, all the way
                this.now("turns round", () -> this.backwards = true);
                this.door(r, r.exit);
                this.now("turns back", () -> this.backwards = false);
            }
            case "falling" -> this.falls(r);
            case "behind" -> this.behind(r);
            case "dollhouse" -> this.model(r);
            case "asleep" -> this.tiptoe(r);
            case "party" -> this.dances(r);
            case "wrong_lift" -> this.lift(r);
            case "void" -> {
                this.voids(r);
                this.door(r, r.exit);
            }
            default -> {
                this.key(r);
                this.door(r, r.exit);
            }
        }
        this.now("walks as usual", this::plainly);
    }

    private void plainly() {
        this.speed = WALK;
        this.backwards = false;
        this.p.setSneaking(false);
        this.avoid = Set.of();
    }

    /** For how many ticks it has been about the step it is about. */
    int ticks() {
        return this.inStep;
    }

    /** If the way on is locked: finds the key and takes it. */
    void key(Room r) {
        if (r.exit == null || !r.exit.locked) {
            return;
        }
        for (Stash s : r.stashes.values()) {
            if (s.hasKey()) {
                this.look(r, s);
                return;
            }
        }
    }

    /** Looks through a drawer. */
    public HotelBot look(Room r, Stash s) {
        String what = s.pos.subtract(r.at).toShortString() + " " + this.p.getWorld().getBlockState(s.pos).getBlock().getTranslationKey();
        Vec3d[][] dive = new Vec3d[1][];
        this.go("to " + what, 900, () -> {
            Vec3d v = beside(this.p.getServerWorld(), this.p.getPos(), s.pos);
            v = v == null ? HotelWays.near(this, s.pos) : v;
            if (v != null) {
                return v;
            }
            dive[0] = HotelWays.dive(this, s.pos);
            if (dive[0] == null) {
                this.trouble.add("there is no way to " + what);
                return this.p.getPos();
            }
            return dive[0][0];
        });
        this.then("up through the water to " + what, 200, () -> {
            if (dive[0] == null) {
                return true;
            }
            Vec3d d = dive[0][1].subtract(this.p.getPos());
            this.moveTo(this.p.getPos().add(d.length() < 0.14 ? d : d.normalize().multiply(0.14)), this.p.getYaw(), 0.0F);
            return d.length() < 0.14;
        });
        this.now("opens " + what, () -> this.use(s.pos));
        // (what falls out of a drawer on the ceiling falls to whoever has opened it, and that takes its time)
        this.then("waits for what was in " + what, 40, () -> this.inStep > 38 || this.inStep > 8 && this.p.getWorld().getEntitiesByClass(ItemEntity.class, this.p.getBoundingBox().expand(5.0, 5.0, 5.0), e -> !e.isOnGround() && !e.isTouchingWater()).isEmpty());
        // (it is thrown to whoever has opened it, and who does not reach out for it as it goes by finds it some steps behind, or, under water that hangs, as far up)
        this.now("takes what was in " + what, () -> this.gather(5.0, 5.0));
        return this.then("down again", 200, () -> {
            if (dive[0] == null) {
                return true;
            }
            Vec3d d = dive[0][0].subtract(this.p.getPos());
            this.moveTo(this.p.getPos().add(d.length() < 0.2 ? d : d.normalize().multiply(0.2)), this.p.getYaw(), 0.0F);
            return d.length() < 0.2;
        });
    }

    /** Up to a door, opens it, and through it to the other side. */
    public HotelBot door(Room r, RoomDoor d) {
        if (d == null) {
            // a passage: through the curtain
            Room.Place c = r.spot("curtain_out");
            if (c != null) {
                this.go("to the curtain", 700, () -> c.floor().add(0.0, 0.0, 0.0));
                return this.then("into the curtain", 20, () -> {
                    this.moveTo(this.p.getPos().add(0.0, 0.0, 0.12), 0.0F, 0.0F);
                    return this.lodger().crossing != null;
                });
            }
            // the passage behind a curtain opens into the first room by itself
            return this.go("out of the passage", 200, () -> Vec3d.ofBottomCenter(r.lane.next(r).entrance()));
        }
        this.go("to the door " + d.number, 1200, () -> Vec3d.ofBottomCenter(d.pos.offset(d.facing.getOpposite())));
        // (a door gives when there is something behind it, and where the clock is made to run fast the builders are slow)
        this.then("opens the door " + d.number, 240, () -> {
            if (d.open) {
                return true;
            }
            if (this.inStep % 10 == 1) {
                this.use(d.pos.up());
            }
            if (this.inStep == 239) {
                this.trouble.add("the door " + d.number + " does not give: " + (d.locked ? "locked" : "not locked") + (d.asked != null ? ", asked for " + d.askedFor : "") + ", next " + (r.lane == null ? "-" : r.lane.after(r) + (r.lane.after(r) != null && r.lane.after(r).ready() ? " ready" : " not ready"))
                    + ", keys on them " + this.count(HotelItems.KEY) + ", lying " + this.p.getWorld().getEntitiesByClass(ItemEntity.class, r.space().expand(4.0), e -> e.getStack().isOf(HotelItems.KEY)).stream().map(e -> e.getPos().toString()).toList()
                    + ", drawers " + r.stashes.values().stream().map(q -> q.pos.toShortString() + (q.hasKey() ? " has it" : "") + (q.opened ? " opened" : "")).toList());
            }
            return false;
        });
        return this.go("through the door " + d.number, 200, () -> {
            Room next = r.lane == null || d.role != RoomDoor.Role.ON ? null : r.lane.room(r.order + 1);
            if (next != null) {
                return Vec3d.ofBottomCenter(next.entrance());
            }
            Room.Place c = r.spot(d.role == RoomDoor.Role.LIAR ? "curtain_back" : "curtain_out");
            return c != null ? c.floor() : Vec3d.ofBottomCenter(d.pos.offset(d.facing));
        }).then("behind the door", 14, () -> {
            // where a curtain hangs right behind the door, through that too
            Room now = this.room();
            if (now != r || this.lodger().crossing != null) {
                return true;
            }
            this.moveTo(this.p.getPos().add(d.facing.getOffsetX() * 0.1, 0.0, d.facing.getOffsetZ() * 0.1), d.facing.asRotation(), 0.0F);
            return false;
        });
    }

    private void falls(Room r) {
        Room.Place pit = r.spot("pit"), lamp = r.spot("chandelier");
        this.go("to the edge of the hole", 600, () -> {
            Vec3d best = null;
            for (int dx = -6; dx <= 6; dx++) {
                for (int dz = -6; dz <= 6; dz++) {
                    BlockPos c = pit.pos().add(dx, 0, dz);
                    for (int dy = 2; dy >= -1; dy--) {
                        double y = stand(this.p.getWorld(), c.up(dy));
                        Vec3d v = new Vec3d(c.getX() + 0.5, y, c.getZ() + 0.5);
                        if (!Double.isNaN(y) && (best == null || v.squaredDistanceTo(pit.floor()) < best.squaredDistanceTo(pit.floor())) && path(this.p.getServerWorld(), this.p.getPos(), v) != null) {
                            best = v;
                        }
                    }
                }
            }
            return best;
        });
        int[] fell = {0};
        this.then("falls and catches hold", 700, () -> {
            Vec3d a = this.p.getPos();
            fell[0]++;
            // out over the hole, and down, as slowly as one does in this room
            double x = MathHelper.lerp(0.2, a.x, pit.pos().getX() + 0.5), z = MathHelper.lerp(0.2, a.z, pit.pos().getZ() + 0.5);
            this.p.refreshPositionAndAngles(x, a.y - (fell[0] < 12 ? 0.0 : 0.12), z, this.p.getYaw(), 0.0F);
            this.p.setOnGround(false);
            this.put = this.p.getPos();
            if (fell[0] > 90 && this.p.getEyePos().distanceTo(lamp.pos().toCenterPos()) < 4.4 && this.p.getY() > lamp.pos().getY() - 1.0) {
                this.use(lamp.pos());
                return true;
            }
            return false;
        });
        this.now("stands on the lamp", () -> this.p.setOnGround(true));
        this.door(r, r.exit);
    }

    private void behind(Room r) {
        BehindRoom kind = (BehindRoom)r.kind;
        this.go("to the middle", 400, () -> {
            Vec3d m = r.space().getCenter();
            return beside(this.p.getServerWorld(), this.p.getPos(), BlockPos.ofFloored(m.x, r.entrance().getY(), m.z));
        });
        this.then("looks away", 400, () -> {
            this.p.setYaw(90.0F);
            this.p.setPitch(0.0F);
            return kind.where() != null;
        });
        this.then("keeps an eye on the door and goes to it", 500, () -> {
            RoomDoor d = kind.where();
            if (d == null) {
                return false;
            }
            Vec3d front = Vec3d.ofBottomCenter(d.pos.offset(d.facing.getOpposite()));
            int k = this.step(front);
            this.look(d.middle());
            if (k < 0) {
                this.trouble.add("no way to the door behind at " + d.pos + " from " + this.p.getPos());
                return true;
            }
            if (k == 1 && !d.open) {
                this.useAsLooking(d.pos.up());
            }
            return d.open;
        });
        this.then("through it", 60, () -> {
            RoomDoor d = kind.where();
            if (d == null || this.room() != r) {
                return true;
            }
            Vec3d a = this.p.getPos(), to = Vec3d.ofBottomCenter(d.pos.offset(d.facing, d == r.exit ? 2 : 1));
            Vec3d v = new Vec3d(to.x - a.x, 0.0, to.z - a.z);
            if (v.length() > 0.05) {
                v = v.normalize().multiply(0.15);
                this.moveTo(a.add(v), d.facing.asRotation(), 0.0F);
            }
            return false;
        });
    }

    private void model(Room r) {
        Room.Place m = r.spot("model");
        this.go("to the model", 600, () -> beside(this.p.getServerWorld(), this.p.getPos(), m.pos()));
        this.now("opens the tiny door", () -> {
            int[] box = {r.at.getX(), r.at.getY(), r.at.getZ(), r.plan.sx, r.plan.sy, r.plan.sz};
            this.look(DollhouseRoom.small(m.pos(), box, r.exit.middle()));
            this.useAsLooking(m.pos());
        });
        this.door(r, r.exit);
    }

    private void tiptoe(Room r) {
        AsleepRoom kind = (AsleepRoom)r.kind;
        this.now("on tiptoe", () -> {
            this.p.setSneaking(true);
            this.speed = TIPTOE;
        });
        this.go("to the bed", 1500, () -> beside(this.p.getServerWorld(), this.p.getPos(), kind.sleeper().getBlockPos()));
        this.now("takes the key", () -> this.touch(kind.sleeper()));
        this.door(r, r.exit);
    }

    private void dances(Room r) {
        PartyRoom kind = (PartyRoom)r.kind;
        int[] since = {0};
        this.then("dances across while it plays", 2600, () -> {
            since[0] = kind.plays() ? since[0] + 1 : 0;
            if (since[0] < 4) {
                return false;
            }
            int k = this.step(Vec3d.ofBottomCenter(r.exit.pos.offset(r.exit.facing.getOpposite())));
            if (k < 0) {
                this.trouble.add("no way across the floor from " + this.p.getPos());
            }
            return k != 0;
        });
        this.door(r, r.exit);
    }

    private void lift(Room r) {
        Room.Place f = r.spot("lift_front"), b = r.spot("lift_back");
        Untrue.WrongLift kind = (Untrue.WrongLift)r.kind;
        this.go("into the cabin", 700, () -> {
            Vec3d mid = f.floor().lerp(b.floor(), 0.5);
            BlockPos c = BlockPos.ofFloored(mid.x, f.pos().getY(), mid.z);
            return Double.isNaN(stand(this.p.getWorld(), c)) ? beside(this.p.getServerWorld(), this.p.getPos(), c) : Vec3d.ofBottomCenter(c);
        });
        this.now("puts a finger between the buttons", () -> kind.press(this.lodger(), Untrue.WrongLift.GAP));
        this.rest(80);
        this.door(r, r.exit);
    }

    /** Over the nothing, eyes level. */
    private void voids(Room r) {
        Room.Place a = r.spot("void_from"), b = r.spot("void_to");
        this.go("to the edge of the nothing", 400, () -> Vec3d.ofBottomCenter(a.pos().up().north()));
        this.then("walks on nothing", 900, () -> {
            Vec3d q = this.p.getPos();
            this.moveTo(new Vec3d(MathHelper.lerp(0.1, q.x, r.exit.pos.getX() + 0.5), a.pos().getY() + 1.0, q.z + WALK), 0.0F, 0.0F);
            if (this.inStep > 3 && this.p.getWorld().getBlockState(this.p.getBlockPos().down()).isAir()) {
                this.trouble.add("nothing under the feet at " + this.p.getPos());
                return true;
            }
            return this.p.getZ() > b.pos().getZ() + 1.2;
        });
    }
}
