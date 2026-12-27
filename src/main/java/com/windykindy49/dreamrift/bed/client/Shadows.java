package com.windykindy49.dreamrift.bed.client;

import com.windykindy49.dreamrift.bed.Rooms;
import com.windykindy49.dreamrift.bed.draw.FriendEntity;
import com.windykindy49.dreamrift.bed.entity.BearEntity;
import com.windykindy49.dreamrift.bed.entity.BrokenEntity;
import com.windykindy49.dreamrift.bed.entity.CaptainEntity;
import com.windykindy49.dreamrift.bed.entity.CarEntity;
import com.windykindy49.dreamrift.bed.entity.DustEntity;
import com.windykindy49.dreamrift.bed.entity.FigureEntity;
import com.windykindy49.dreamrift.bed.entity.SockEntity;
import com.windykindy49.dreamrift.bed.entity.SoldierEntity;
import com.windykindy49.dreamrift.bed.entity.TopEntity;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.night.Shade;
import com.windykindy49.dreamrift.bed.room.Strip;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LightType;
import org.joml.Matrix4f;

/**
 * Who throws a shadow in the room, and away from which lamp. By the light of the door they are long and point to the west; in the dark
 * there is the night light, and whatever anybody has lit. The more afraid the child is, the longer they grow: the lamps seem to hang
 * lower. A lamp is looked for only now and then, and a shadow goes over to another softly.
 */
final class Shadows {
    /** So many throw one at a time: the nearest. */
    static final int MOST = 8;
    private static final double NEAR = 44.0;
    /** Where the light in the corridor hangs, in the measure of the room. */
    private static final Vec3d DOOR = new Vec3d(236.0, 46.0, 190.0);
    private static final Map<Integer, Cast> CASTS = new HashMap<>();
    private static List<Entity> near = List.of();

    private Shadows() {
    }

    private static final class Cast {
        private Vec3d lamp, was, want;
        private float plain, plainWas, wants;
        private int rest;

        void tick(Entity e) {
            if (this.rest-- <= 0) {
                this.rest = 3;
                this.ask(e);
            }
            this.was = this.lamp;
            this.plainWas = this.plain;
            if (this.want != null) {
                this.lamp = this.lamp == null || this.plain < 0.02F ? this.want : this.lamp.lerp(this.want, 0.35);
                this.was = this.was == null || this.plain < 0.02F ? this.lamp : this.was;
            }
            this.plain += (this.wants - this.plain) * 0.25F;
        }

        private void ask(Entity e) {
            Vec3d middle = e.getPos().add(0.0, e.getHeight() * 0.8, 0.0), in = Rooms.local(e.getPos());
            int plot = Rooms.plotAt(e.getX());
            boolean evening = Night.phase() == NightRun.Phase.EVENING;
            float open = Night.open(1.0F);
            this.wants = 0.0F;
            if (evening && in.y < Strip.HIGH && Strip.in(in.x, in.z, open)) {
                this.want = Rooms.at(plot, DOOR.x, DOOR.y, DOOR.z);
                this.wants = 0.50F * Math.min(1.0F, open * 5.0F);
                return;
            }
            Vec3d found = Shade.lamp(e.getWorld(), middle);
            if (found != null) {
                Vec3d at = Rooms.local(found);
                if (evening && at.y < 5.0 && Strip.in(at.x, at.z, open)) {
                    // (that is the floor in the light of the door)
                    return;
                }
                if (Math.hypot(found.x - middle.x, found.z - middle.z) > 0.7) {
                    this.want = found;
                    this.wants = MathHelper.clamp((e.getWorld().getLightLevel(LightType.BLOCK, BlockPos.ofFloored(middle)) - 3) / 7.0F, 0.0F, 1.0F) * (evening ? 0.4F : 0.66F);
                }
                return;
            }
            if (!evening) {
                double[] l = Night.lamp();
                Vec3d moon = Rooms.at(plot, Rooms.strip(e.getZ()), l[0], l[1], l[2]);
                double far = moon.distanceTo(middle);
                if (far < 56.0) {
                    this.want = moon;
                    this.wants = 0.58F * (float)Math.min(1.0, 1.35 - far / 48.0);
                    this.wants = Math.max(0.0F, this.wants);
                }
            }
        }
    }

    /** 0 something round, 1 somebody, 2 something whose shadow has ears; -1 for what throws none. */
    private static int kind(Entity e) {
        if (e.isInvisible() || e.isSpectator()) {
            return -1;
        }
        if (e instanceof PlayerEntity || e instanceof SoldierEntity || e instanceof CaptainEntity || e instanceof BrokenEntity || e instanceof FriendEntity) {
            return 1;
        }
        if (e instanceof DustEntity || e instanceof SockEntity || e instanceof BearEntity) {
            return 2;
        }
        if (e instanceof com.windykindy49.dreamrift.bed.entity.HostEntity) {
            return 1;
        }
        return e instanceof CarEntity || e instanceof TopEntity || e instanceof FigureEntity ? 0 : -1;
    }

    static void tick(MinecraftClient client) {
        if (client.player == null || !Night.in(client.world) || Abroad.book()) {
            if (!CASTS.isEmpty()) {
                CASTS.clear();
                near = List.of();
            }
            return;
        }
        Vec3d eye = client.gameRenderer.getCamera().getPos();
        List<Entity> all = new ArrayList<>();
        for (Entity e : client.world.getEntities()) {
            if (kind(e) >= 0 && e.squaredDistanceTo(eye) < NEAR * NEAR) {
                all.add(e);
            }
        }
        all.sort(Comparator.comparingDouble(e -> e.squaredDistanceTo(eye)));
        near = all.size() > MOST ? new ArrayList<>(all.subList(0, MOST)) : all;
        CASTS.keySet().retainAll(near.stream().map(Entity::getId).collect(Collectors.toSet()));
        for (Entity e : near) {
            CASTS.computeIfAbsent(e.getId(), i -> new Cast()).tick(e);
        }
    }

    /** Tells the light who stands in its way. Returns whether any lamp throws a shadow of anybody. */
    static boolean tell(ShaderProgram light, Vec3d eye, float delta) {
        float[][] m = new float[4][16];
        float fear = Night.fear(delta), lit = (1.0F - Night.lamp(delta)) * (1.0F - Night.dawn(delta));
        int n = 0;
        boolean any = false;
        for (Entity e : near) {
            Cast c = CASTS.get(e.getId());
            if (c == null || e.isRemoved()) {
                continue;
            }
            Vec3d feet = e.getLerpedPos(delta).subtract(eye);
            float[] into = m[n / 2];
            int o = n % 2 * 8;
            // (their shadow is taller than they are when the child is afraid)
            into[o] = (float)feet.x;
            into[o + 1] = (float)feet.y;
            into[o + 2] = (float)feet.z;
            into[o + 3] = Math.max(0.2F, e.getHeight()) * (1.0F + 0.35F * fear);
            float plain = MathHelper.lerp(delta, c.plainWas, c.plain) * lit * (1.0F + 0.35F * fear);
            Vec3d lamp = c.lamp == null ? feet.add(0.0, 40.0, 0.0) : c.was.lerp(c.lamp, delta).subtract(eye);
            into[o + 4] = (float)lamp.x;
            into[o + 5] = (float)(feet.y + Shade.hangs(lamp.y - feet.y, fear));
            into[o + 6] = (float)lamp.z;
            into[o + 7] = kind(e) * 64.0F + MathHelper.clamp((int)(e.getWidth() * 0.5F * 16.0F), 1, 63) + (c.lamp == null ? 0.0F : MathHelper.clamp(plain, 0.0F, 0.98F));
            any |= c.lamp != null && plain > 0.01F;
            n++;
        }
        for (int i = 0; i < 4; i++) {
            light.getUniformOrDefault("Cast" + "ABCD".charAt(i)).set(new Matrix4f().set(m[i]));
        }
        light.getUniformOrDefault("Casts").set(n);
        light.getUniformOrDefault("Skip").set(-1);
        return any;
    }

    /** Which of them this one is: whoever holds a lamp does not stand in its light. */
    static int place(Entity who) {
        int i = 0;
        for (Entity e : near) {
            if (CASTS.get(e.getId()) == null || e.isRemoved()) {
                continue;
            }
            if (e == who) {
                return i;
            }
            i++;
        }
        return -1;
    }
}
