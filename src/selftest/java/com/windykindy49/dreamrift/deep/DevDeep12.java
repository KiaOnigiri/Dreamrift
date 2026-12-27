package com.windykindy49.dreamrift.deep;

import static com.windykindy49.dreamrift.DevDeepDoor.after;
import static com.windykindy49.dreamrift.DevDeepDoor.check;
import static com.windykindy49.dreamrift.DevDeepDoor.note;
import static com.windykindy49.dreamrift.DevDeepDoor.until;

import com.windykindy49.dreamrift.DevDeepDoor;
import com.windykindy49.dreamrift.core.SleepManager;
import com.windykindy49.dreamrift.deep.entity.InsomniaEntity;
import com.windykindy49.dreamrift.deep.vigil.Frame;
import com.windykindy49.dreamrift.deep.vigil.Rig;
import com.windykindy49.dreamrift.deep.vigil.Vigil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.MovementType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * No check but a measure: whole fights against the sleepless one, by somebody who is neither quick nor clever. They swim no faster than a swimmer does, turn their head no faster than a hand turns a mouse, need a
 * third of a second to see what is going on, and miss a little; in one hand they have an iron sword, in the other a lantern, and iron on their body. Of the bells they know nothing. What is told: how long it took,
 * how far the lid was at the worst, how much they lost, and whether they won.
 */
public final class DevDeep12 {
    private static ServerWorld deep;
    private static Ocean ocean;
    private static final List<Fighter> ALL = new ArrayList<>();
    private static int ticks, won, lost;
    private static float worst;
    private static final StringBuilder TOLD = new StringBuilder();
    /** What took how much of their blood. */
    private static final java.util.Map<String, Float> BY = new java.util.TreeMap<>();

    private DevDeep12() {
    }

    private static final class Fighter {
        private final ServerPlayerEntity p;
        private float yaw, pitch, health, down;
        private int eye = -1, on, slow, falls, struck, cool, side = 1;
        private Vec3d push = Vec3d.ZERO;

        private Fighter(ServerPlayerEntity p) {
            this.p = p;
        }

        private void dress() {
            Item[] all = {Items.IRON_BOOTS, Items.IRON_LEGGINGS, Items.IRON_CHESTPLATE, Items.IRON_HELMET, Items.IRON_SWORD, Items.LANTERN};
            EquipmentSlot[] slots = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};
            for (int i = 0; i < all.length; i++) {
                this.p.equipStack(slots[i], new ItemStack(all[i]));
            }
            this.p.setHealth(this.p.getMaxHealth());
            this.p.getHungerManager().setFoodLevel(20);
            this.p.getHungerManager().setSaturationLevel(12.0F);
            this.health = this.p.getHealth();
            this.yaw = this.p.getYaw();
            this.pitch = this.p.getPitch();
        }

        private void turns(Vec3d to) {
            Vec3d d = to.subtract(this.p.getEyePos());
            float yaw = (float)(MathHelper.atan2(d.z, d.x) * 180.0 / Math.PI) - 90.0F, pitch = (float)-(MathHelper.atan2(d.y, d.horizontalLength()) * 180.0 / Math.PI), most = 11.0F;
            float dy = MathHelper.wrapDegrees(yaw - this.yaw), dp = pitch - this.pitch;
            this.yaw += MathHelper.clamp(dy * 0.45F, -most, most) + (this.p.getRandom().nextFloat() - 0.5F) * 1.2F;
            this.pitch += MathHelper.clamp(dp * 0.45F, -most, most) + (this.p.getRandom().nextFloat() - 0.5F) * 1.2F;
            this.pitch = MathHelper.clamp(this.pitch, -90.0F, 90.0F);
        }

        private void acts(Vigil v, InsomniaEntity she) {
            // what the last tick has cost
            float now = this.p.getHealth();
            if (now < this.health) {
                this.down += this.health - now;
                net.minecraft.entity.damage.DamageSource by = this.p.getRecentDamageSource();
                BY.merge(by == null ? "?" : by.getSource() instanceof InsomniaEntity ? "her state " + v.state() : by.getName() + (by.getSource() == null ? "" : " " + by.getSource().getType().getUntranslatedName()), this.health - now, Float::sum);
            }
            if (now <= 5.0F) {
                // anybody would have eaten something, or gone aside; here it is only counted
                this.falls++;
                this.p.setHealth(this.p.getMaxHealth());
            }
            this.p.getHungerManager().setFoodLevel(Math.max(18, this.p.getHungerManager().getFoodLevel()));
            this.health = this.p.getHealth();
            Diver.of(this.p).memory = Math.max(Diver.of(this.p).memory, 30.0F);
            Vec3d eyeAt = this.p.getEyePos(), want = Vec3d.ZERO, m = she == null ? eyeAt : she.middle();
            boolean last = v.state() == Rig.LAST;
            if (last) {
                this.p.equipStack(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            } else if (she != null) {
                if (this.p.getOffHandStack().isEmpty()) {
                    this.p.equipStack(EquipmentSlot.OFFHAND, new ItemStack(Items.LANTERN));
                }
                double far = m.distanceTo(eyeAt);
                boolean strikes = v.state() == Rig.HOLDS && far < 26.0;
                com.windykindy49.dreamrift.deep.entity.ThoughtEntity near = deep.getEntitiesByClass(com.windykindy49.dreamrift.deep.entity.ThoughtEntity.class, this.p.getBoundingBox().expand(7.0), t -> !t.isRemoved() && !t.sleeps()).stream()
                    .min(java.util.Comparator.comparingDouble(t -> t.squaredDistanceTo(this.p))).orElse(null);
                if (this.slow > 0) {
                    this.slow--;
                } else if (near != null) {
                    // what buzzes about one's ear comes first: a light in its eye, and back a little
                    this.turns(near.getPos().add(0.0, 0.35, 0.0));
                    want = this.p.getPos().subtract(near.getPos()).normalize().multiply(0.5);
                } else if (strikes && v.open() > 24.0F || strikes && far < 7.0) {
                    // on her lid she can be reached: there and strike
                    this.turns(m);
                    want = far > 2.6 ? m.subtract(eyeAt).normalize() : Vec3d.ZERO;
                    if (far < 4.4 && this.cool <= 0) {
                        this.p.resetLastAttackedTicks();
                        she.timeUntilRegen = 0;
                        she.damage(this.p.getDamageSources().playerAttack(this.p), 6.0F);
                        this.cool = 14;
                        this.struck++;
                        if (v.state() != Rig.HOLDS) {
                            this.slow = 7;
                        }
                    }
                } else {
                    // one eye after another
                    Vec3d[] eyes = Vigil.eyesOf(she);
                    if (this.eye >= 0 && (she.shut(this.eye) || this.on > 60)) {
                        this.eye = -1;
                        this.slow = 5;
                    }
                    if (this.eye < 0) {
                        double best = 17.0 * 17.0;
                        for (int i = 0; i < eyes.length; i++) {
                            double d = eyes[i].squaredDistanceTo(eyeAt);
                            if (!she.shut(i) && d < best && deep.raycast(new net.minecraft.world.RaycastContext(eyeAt, eyeAt.lerp(eyes[i], 0.86), net.minecraft.world.RaycastContext.ShapeType.COLLIDER,
                                net.minecraft.world.RaycastContext.FluidHandling.NONE, this.p)).getType() == net.minecraft.util.hit.HitResult.Type.MISS) {
                                best = d;
                                this.eye = i;
                            }
                        }
                        this.on = 0;
                    }
                    this.on++;
                    this.turns(this.eye >= 0 ? eyes[this.eye] : m);
                    // eleven blocks from her, going round her a little; and out of the spot a wing looks at
                    Vec3d to = m.subtract(eyeAt), across = to.crossProduct(new Vec3d(0.0, 1.0, 0.0));
                    across = across.lengthSquared() < 0.01 ? new Vec3d(1.0, 0.0, 0.0) : across.normalize();
                    want = to.normalize().multiply(far > 12.0 ? 1.0 : far < 8.0 ? -0.8 : 0.0).add(across.multiply(0.30 * this.side));
                    if (v.state() == Rig.GAZE && she.mark().distanceTo(this.p.getPos()) < 4.0) {
                        want = across.multiply(this.side);
                    }
                    if (ticks % 170 == 0) {
                        this.side = -this.side;
                    }
                }
            }
            this.cool--;
            // what pushes them goes off in the water
            this.push = this.push.multiply(0.86).add(this.p.getVelocity());
            this.p.setVelocity(Vec3d.ZERO);
            boolean held = this.p.hasStatusEffect(net.minecraft.entity.effect.StatusEffects.SLOWNESS);
            Vec3d go = want.lengthSquared() > 1.0 ? want.normalize() : want;
            this.p.prevX = this.p.getX();
            this.p.prevY = this.p.getY();
            this.p.prevZ = this.p.getZ();
            this.p.move(MovementType.SELF, go.multiply(held ? 0.13 : 0.21).add(last ? Vec3d.ZERO : this.push));
            this.p.setYaw(this.yaw);
            this.p.setPitch(this.pitch);
            this.p.setHeadYaw(this.yaw);
            this.p.prevYaw = this.yaw;
            this.p.prevPitch = this.pitch;
            deep.getChunkManager().updatePosition(this.p);
            Vec3d at = this.p.getPos();
            this.p.age++;
            this.p.playerTick();
            this.p.updatePositionAndAngles(at.x, at.y, at.z, this.yaw, this.pitch);
        }
    }

    private static void go(ServerPlayerEntity p, Vec3d to) {
        deep.getChunk(BlockPos.ofFloored(to));
        p.stopRiding();
        p.teleport(deep, to.x, to.y, to.z, 180.0F, 30.0F);
        p.setVelocity(Vec3d.ZERO);
        deep.getChunkManager().updatePosition(p);
    }

    public static void script(MinecraftServer server) {
        DevDeep9.begins(server);
        int many = Integer.getInteger("dreamrift.deep.bouts", 3);
        for (int k = 0; k < many; k++) {
            bout(server, k + 1);
        }
        after(1, () -> {
            note("the fights: " + TOLD);
            note("what it was that hurt: " + BY);
            check("somebody alone, neither quick nor clever, wins most of them", () -> won * 2 > many);
        });
    }

    private static void bout(MinecraftServer server, int number) {
        after(1, () -> {
            ServerPlayerEntity p = DevDeepDoor.player();
            if (!SleepManager.isAsleep(p)) {
                DevDeepDoor.night();
                DevDeep6.sleep(p);
            }
            deep = Deep.world(server);
            // (whoever is asleep on a plain at night is woken by what walks there; here it is about her)
            server.getGameRules().get(net.minecraft.world.GameRules.DO_MOB_SPAWNING).set(false, server);
            server.getGameRules().get(net.minecraft.world.GameRules.DO_INSOMNIA).set(false, server);
            server.getOverworld().iterateEntities().forEach(e -> {
                if (e instanceof net.minecraft.entity.mob.MobEntity) {
                    e.discard();
                }
            });
            ocean = Ocean.of(p);
            ocean.calm = false;
            Diver.of(p).deeds &= ~(1 << Sleeper.LAYER);
            go(p, Frame.spot(ocean, Frame.FACE, Frame.U + 3.0, Frame.V + 9.0, Frame.TOP + 8.0));
            ALL.clear();
            ticks = 0;
            worst = 0.0F;
        });
        DevDeepDoor.there(4);
        until("she sits there", 300, () -> !deep.getEntitiesByClass(InsomniaEntity.class, new Box(DevDeepDoor.player().getPos(), DevDeepDoor.player().getPos()).expand(120.0), e -> true).isEmpty());
        after(1, () -> {
            ServerPlayerEntity p = DevDeepDoor.player();
            Fighter f = new Fighter(p);
            f.dress();
            ALL.add(f);
            InsomniaEntity she = deep.getEntitiesByClass(InsomniaEntity.class, new Box(p.getPos(), p.getPos()).expand(120.0), e -> true).get(0);
            Vigil.struck(deep, she, p, 1.0F);
        });
        until("it ends, one way or the other", 16000, () -> {
            Vigil v = Vigil.of(ocean);
            ticks++;
            if (v == null || !SleepManager.isAsleep(ALL.get(0).p)) {
                return true;
            }
            worst = Math.max(worst, v.open());
            for (Fighter f : ALL) {
                f.acts(v, v.she());
            }
            if (ticks % 600 == 0) {
                Fighter f = ALL.get(0);
                note("bout " + number + " after " + ticks / 20 + " s: place " + v.frame() + ", state " + v.state() + ", " + v.awake() + " eyes, lid " + Math.round(v.open()) + ", health " + f.p.getHealth() + ", from her " + (v.she() == null ? -1 : Math.round(v.she().middle().distanceTo(f.p.getPos()))));
            }
            return false;
        });
        after(1, () -> {
            Fighter f = ALL.get(0);
            boolean w = ocean.calm;
            won += w ? 1 : 0;
            lost += w ? 0 : 1;
            TOLD.append(w ? "won" : "lost").append(" in ").append(ticks / 20).append(" s, the lid at ").append(Math.round(worst)).append(" at the worst, ").append(Math.round(f.down)).append(" of blood lost, ").append(f.falls).append(" times in need, ").append(f.struck).append(" blows; ");
            note("bout " + number + ": " + (w ? "won" : "lost") + " in " + ticks / 20 + " s, the lid at " + worst + " at the worst, " + f.down + " of blood lost, " + f.falls + " times in need, " + f.struck + " blows");
            f.p.getInventory().clear();
        });
        after(40, () -> { });
    }
}
