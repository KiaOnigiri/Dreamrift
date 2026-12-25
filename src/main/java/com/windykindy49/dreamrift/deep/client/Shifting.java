package com.windykindy49.dreamrift.deep.client;

import com.windykindy49.dreamrift.deep.DeepSounds;
import com.windykindy49.dreamrift.deep.DeepThings;
import com.windykindy49.dreamrift.deep.block.DeepBlocks;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.entity.SignText;
import net.minecraft.client.MinecraftClient;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

/**
 * As in a dream, what stands on a sign is not the same when one reads it a second time. The numbers of the houses, the board of the station and the notices of
 * the Street change; but never while one looks: only what has been out of sight for a while says something else. All of it is on the screen of the one who looks.
 */
public final class Shifting {
    /** So long a sign must have been out of sight. */
    private static final int AWAY = 50;
    /** How many places there are to go to from the station, and how many notices on the pillars. */
    public static final int PLACES = 9, NOTICES = 7, HOUSES = 97;
    private static final String OURS = "sign.dreamrift.deep.";
    private static final Map<BlockPos, int[]> SEEN = new HashMap<>();

    private Shifting() {
    }

    static void forget() {
        SEEN.clear();
        piano = null;
    }

    // ---- the piano behind the houses
    /** From so far off it is heard, in blocks; how long a beat of it is. */
    private static final double HEARD = 44.0;
    private static final int BEAT = 9;
    private static BlockPos piano;
    private static int note, until;
    /** How many notes have been played to this one, for the pictures. */
    public static int played;

    /** How far off a piano stands that plays by itself, or endlessly far. */
    static double pianoIs(Vec3d from) {
        return piano == null ? Double.MAX_VALUE : Math.sqrt(piano.getSquaredDistance(from));
    }

    static void piano(net.minecraft.world.World world, BlockPos pos) {
        if (piano == null) {
            piano = pos.toImmutable();
            note = 0;
            until = 80 + world.random.nextInt(140);
        }
    }

    /** Whether this one has it before their eyes. */
    private static boolean looks(MinecraftClient client, BlockPos pos) {
        Vec3d eye = client.gameRenderer.getCamera().getPos(), way = Vec3d.ofCenter(pos).add(0.0, 0.4, 0.0).subtract(eye);
        double far = way.length();
        if (client.player.getRotationVec(1.0F).dotProduct(way.multiply(1.0 / Math.max(0.01, far))) < (far < 4.0 ? 0.3 : 0.6)) {
            return false;
        }
        BlockHitResult hit = client.world.raycast(new RaycastContext(eye, eye.add(way), RaycastContext.ShapeType.VISUAL, RaycastContext.FluidHandling.NONE, client.player));
        return hit.getType() == HitResult.Type.MISS || hit.getBlockPos().isWithinDistance(pos, 2.3);
    }

    /** It plays the lullaby while it is not looked at, breaks off in the middle of a bar if it is, and never comes to the last note. */
    private static void play(MinecraftClient client) {
        if (piano == null) {
            return;
        }
        if (client.world == null || client.player == null || !piano.isWithinDistance(client.player.getPos(), HEARD) || !client.world.getBlockState(piano).isOf(DeepThings.PIANO)) {
            piano = null;
            return;
        }
        net.minecraft.util.math.random.Random random = client.world.random;
        if (looks(client, piano)) {
            note = 0;
            until = 100 + random.nextInt(120);
            return;
        }
        if (--until > 0) {
            return;
        }
        if (note >= DeepBlocks.Piano.TUNE.length) {
            note = 0;
            until = 240 + random.nextInt(260);
            return;
        }
        int[] now = DeepBlocks.Piano.TUNE[note++];
        client.world.playSound(piano.getX() + 0.5, piano.getY() + 0.9, piano.getZ() + 0.5, DeepSounds.PIANO, SoundCategory.BLOCKS, 2.6F, DeepBlocks.Piano.pitch(now[0]) * (0.998F + random.nextFloat() * 0.004F), false);
        client.world.addParticle(ParticleTypes.BUBBLE_COLUMN_UP, piano.getX() + 0.2 + random.nextDouble() * 0.6, piano.getY() + 1.0, piano.getZ() + 0.2 + random.nextDouble() * 0.6, 0.0, 0.05, 0.0);
        until = now[1] * BEAT + (random.nextInt(4) == 0 ? 2 : 0);
        played++;
    }

    /** How many times one has turned away from a sign. */
    static int turns(BlockPos pos, int now, boolean board) {
        int[] was = SEEN.computeIfAbsent(pos.toImmutable(), k -> new int[]{now, 0, board ? 1 : 0, 0});
        was[0] = now;
        was[3] = 0;
        return was[1];
    }

    /** What nobody has looked at for a while says something else from now on; and of the board of the station one hears it, behind one's back. */
    static void tick(MinecraftClient client) {
        play(client);
        BlockPos heard = null;
        for (Map.Entry<BlockPos, int[]> e : SEEN.entrySet()) {
            int[] was = e.getValue();
            if (was[3] == 0 && DeepClient.age - was[0] > AWAY) {
                was[3] = 1;
                was[1]++;
                heard = was[2] == 1 ? e.getKey() : heard;
            }
        }
        if (heard != null && client.world != null && client.player != null && heard.isWithinDistance(client.player.getPos(), 26.0)) {
            client.world.playSound(heard.getX() + 0.5, heard.getY() + 0.5, heard.getZ() + 0.5, DeepSounds.FLAPS, SoundCategory.BLOCKS, 0.9F, 0.96F + client.world.random.nextFloat() * 0.08F, false);
        }
    }

    /** What a line says after so many looks; null if it is one that stays as it is. */
    static Text line(Text line, int turns) {
        if (turns == 0 || !(line.getContent() instanceof TranslatableTextContent words) || !words.getKey().startsWith(OURS)) {
            return null;
        }
        String key = words.getKey().substring(OURS.length());
        int dot = key.indexOf('.');
        if (key.equals("number")) {
            int n = words.getArgs().length > 0 ? MathHelper.parseInt(String.valueOf(words.getArgs()[0] instanceof Text t ? t.getString() : words.getArgs()[0]), 1) : 1;
            return Text.translatable(OURS + key, 1 + Math.floorMod(n - 1 + turns * 37, HOUSES));
        }
        if (dot < 0) {
            return null;
        }
        String of = key.substring(0, dot);
        int n = MathHelper.parseInt(key.substring(dot + 1), 0);
        return switch (of) {
            case "board" -> Text.translatable(OURS + "board." + (n + turns * 4) % PLACES);
            case "leaves" -> Text.translatable(OURS + "leaves." + (n + turns * 5) % PLACES);
            case "notice" -> Text.translatable(OURS + "notice." + (n + turns * 3) % NOTICES);
            default -> null;
        };
    }

    public static OrderedText[] again(OrderedText[] lines, BlockPos pos, SignText text, int wide) {
        if (!DeepClient.here()) {
            return lines;
        }
        boolean board = text.getMessage(0, false).getContent() instanceof TranslatableTextContent first && first.getKey().startsWith(OURS + "board.");
        int turns = turns(pos, DeepClient.age, board);
        OrderedText[] out = lines;
        for (int i = 0; i < lines.length && turns > 0; i++) {
            Text now = line(text.getMessage(i, false), turns);
            if (now != null) {
                if (out == lines) {
                    out = lines.clone();
                }
                var laid = MinecraftClient.getInstance().textRenderer.wrapLines(now, wide);
                out[i] = laid.isEmpty() ? OrderedText.EMPTY : laid.get(0);
            }
        }
        return out;
    }
}
