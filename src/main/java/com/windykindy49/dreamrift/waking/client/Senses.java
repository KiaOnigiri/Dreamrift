package com.windykindy49.dreamrift.waking.client;

import com.windykindy49.dreamrift.waking.Beast;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/**
 * What one hears of oneself in a false morning, and how one's own game knows that one has caught it out. The step that comes before the foot, the step
 * that comes after one has stopped, the floor that sounds like another floor: whoever stops and looks at their feet, or turns round to where the last
 * step was, has heard it. Two of the five checks are here as well: the leap that hangs, and (see {@link Hands}) the hands.
 */
public final class Senses {
    private static int walked, stood, sinceSteps, lookedDown, lookedAt, extraAt, atDoor;
    private static boolean pending, moving, early;
    private static float lastStep;
    private static Vec3d extra;
    private static float went;
    private static BlockPos soundedDoor;
    private static int soundedFor;
    // the leap
    private static int air, hang;
    private static boolean leapt, hung;
    /** How long a leap on the spot hangs at its top in a dream, in ticks. */
    private static final int HANGS = 8;
    static int leaps;

    private Senses() {
    }

    static void begin() {
        walked = stood = sinceSteps = lookedDown = lookedAt = extraAt = atDoor = 0;
        pending = moving = false;
        extra = null;
        soundedDoor = null;
        soundedFor = 0;
        leaps = 0;
    }

    static void tick(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        leap(client, p);
        if (WakingClient.kind == 0) {
            return;
        }
        double dx = p.getX() - p.prevX, dz = p.getZ() - p.prevZ, pace = Math.sqrt(dx * dx + dz * dz);
        boolean goes = pace > 0.02 && p.isOnGround();
        if (goes) {
            went = (float)(MathHelper.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
        }
        sinceSteps++;
        stood = pace < 0.004 ? stood + 1 : 0;
        // before the foot: half a step ahead of it
        if (WakingClient.has("steps_early") && p.isOnGround() && !p.isSneaking()) {
            if (goes && !moving && !pending || pending && p.distanceTraveled - lastStep > 0.5F) {
                step(p, p.getPos(), 0.0F);
                pending = false;
            }
        }
        // and after it: one more, behind, when one has stopped
        if (WakingClient.has("steps_extra")) {
            if (stood == 9 && walked >= 6) {
                double back = Math.toRadians(went + 180.0F);
                extra = p.getPos().add(-Math.sin(back) * 1.7, 0.0, Math.cos(back) * 1.7);
                step(p, extra, 0.35F);
                extraAt = 60;
                walked = 0;
                lookedAt = 0;
            }
            if (extraAt > 0) {
                extraAt--;
                Vec3d to = extra.subtract(p.getPos()).multiply(1.0, 0.0, 1.0).normalize(), look = Vec3d.fromPolar(0.0F, p.getYaw());
                lookedAt = look.dotProduct(to) > 0.72 ? lookedAt + 1 : 0;
                if (lookedAt >= 12) {
                    WakingClient.saw("steps_extra");
                }
            }
        }
        // the other two are caught by stopping and looking at one's feet
        lookedDown = stood > 3 && p.getPitch() > 52.0F && sinceSteps < 160 && walked >= 6 ? lookedDown + 1 : 0;
        if (lookedDown >= 28) {
            WakingClient.saw("steps_early");
            WakingClient.saw("steps_other");
        }
        // one's hand is on the wrong side: one looks down at it
        atDoor = stood > 3 && p.getPitch() > 40.0F && client.options.getPerspective().isFirstPerson() ? atDoor + 1 : 0;
        if (atDoor >= 40 && WakingClient.has("hand_left")) {
            WakingClient.saw("hand_left");
        }
        // the door has shut, and only now one hears it
        if (soundedFor > 0) {
            soundedFor--;
            boolean at = client.crosshairTarget instanceof BlockHitResult hit && soundedDoor != null && hit.getBlockPos().getManhattanDistance(soundedDoor) <= 1;
            if (at && stood > 3 && ++lookedAt > 22) {
                WakingClient.saw("door_late");
            }
        }
        moving = goes;
    }

    /** The game is about to sound a step of the one who plays. True if it is not to: it has been, or will be, sounded otherwise. */
    public static boolean ownStep(ClientPlayerEntity p, BlockPos pos, BlockState state) {
        walked++;
        sinceSteps = 0;
        Beast.Shape beast = Beast.of(p);
        if (beast != null) {
            // four small feet, and hardly to be heard
            BlockSoundGroup g = state.getSoundGroup();
            p.getWorld().playSound(p.getX(), p.getY(), p.getZ(), g.getStepSound(), SoundCategory.PLAYERS, g.getVolume() * (beast.kind() == Beast.Kind.DOG ? 0.09F : 0.05F), g.getPitch() * (beast.kind() == Beast.Kind.MOUSE ? 1.9F : 1.45F), false);
            return true;
        }
        if (p.isTouchingWater()) {
            return false;
        }
        if (WakingClient.has("steps_early")) {
            lastStep = p.distanceTraveled;
            pending = true;
            return true;
        }
        if (WakingClient.has("steps_other")) {
            BlockSoundGroup is = state.getSoundGroup();
            BlockSoundGroup as = is == BlockSoundGroup.WOOD || is == BlockSoundGroup.CHERRY_WOOD ? BlockSoundGroup.GRAVEL : is == BlockSoundGroup.STONE || is == BlockSoundGroup.DEEPSLATE ? BlockSoundGroup.WOOD
                : is == BlockSoundGroup.GRASS || is == BlockSoundGroup.GRAVEL ? BlockSoundGroup.STONE : is == BlockSoundGroup.WOOL ? BlockSoundGroup.SNOW : BlockSoundGroup.WOOD;
            p.getWorld().playSound(p.getX(), p.getY(), p.getZ(), as.getStepSound(), SoundCategory.PLAYERS, as.getVolume() * 0.15F, as.getPitch(), false);
            return true;
        }
        return false;
    }

    private static void step(ClientPlayerEntity p, Vec3d at, float louder) {
        BlockPos under = BlockPos.ofFloored(at.x, at.y - 0.2, at.z);
        BlockState st = p.getWorld().getBlockState(under);
        if (st.isAir()) {
            st = p.getSteppingBlockState();
        }
        if (!st.isAir()) {
            BlockSoundGroup g = st.getSoundGroup();
            p.getWorld().playSound(at.x, at.y, at.z, g.getStepSound(), SoundCategory.PLAYERS, g.getVolume() * (0.15F + louder), g.getPitch(), false);
        }
    }

    // ------------------------------------------------------------------------------------------------ doors that sound late

    /** How late a door is heard, in ticks. */
    public static final int LATE = 17;

    /** Whether this sound is one of a door or a chest, which this morning are heard only after a while. */
    public static boolean late(SoundInstance sound) {
        if (!WakingClient.has("door_late") || sound.getCategory() != SoundCategory.BLOCKS) {
            return false;
        }
        Identifier id = sound.getId();
        String s = id.getPath();
        if (!(s.contains("door") || s.contains("chest") || s.contains("fence_gate") || s.contains("barrel")) || !(s.endsWith("open") || s.endsWith("close"))) {
            return false;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        BlockPos at = BlockPos.ofFloored(sound.getX(), sound.getY(), sound.getZ());
        if (client.player != null && client.player.squaredDistanceTo(sound.getX(), sound.getY(), sound.getZ()) < 64.0) {
            soundedDoor = at;
            soundedFor = LATE + 50;
            lookedAt = 0;
        }
        return true;
    }

    static boolean opens(BlockState st) {
        return st.getBlock() instanceof DoorBlock || st.getBlock() instanceof ChestBlock || st.getBlock() instanceof EnderChestBlock || st.getBlock() instanceof TrapdoorBlock || st.getBlock() instanceof FenceGateBlock;
    }

    // ------------------------------------------------------------------------------------------------ the leap

    /** In a dream a leap on the spot does not come down at once: at its top one hangs for a moment. A running leap is as long as it ever was. */
    private static void leap(MinecraftClient client, ClientPlayerEntity p) {
        if (p.isOnGround() || p.isTouchingWater() || p.isClimbing() || p.hasVehicle() || p.getAbilities().flying || p.isFallFlying()) {
            if (hung && p.isOnGround()) {
                hung = false;
                leaps++;
                // once by chance; twice is on purpose
                if (leaps >= 2) {
                    WakingClient.checked("jump");
                }
            }
            air = 0;
            hang = 0;
            leapt = false;
            return;
        }
        air++;
        Vec3d v = p.getVelocity();
        if (air == 1) {
            leapt = v.y > 0.2;
        }
        double dx = p.getX() - p.prevX, dz = p.getZ() - p.prevZ;
        if (!WakingClient.dreamt() || !leapt || dx * dx + dz * dz > 0.0036) {
            return;
        }
        if (hang == 0 && v.y <= 0.02 && v.y > -0.25) {
            hang = HANGS;
        }
        if (hang > 1) {
            hang--;
            p.setVelocity(v.x, 0.0, v.z);
            hung = true;
        } else if (hang == 1) {
            hang = -1;
        }
    }

    /** For checks: how long one hangs. */
    public static int hangs() {
        return HANGS;
    }
}
