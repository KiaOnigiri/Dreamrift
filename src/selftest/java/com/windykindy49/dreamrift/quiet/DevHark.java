package com.windykindy49.dreamrift.quiet;

import java.util.Map;
import java.util.TreeMap;
import java.util.WeakHashMap;
import net.minecraft.entity.Entity;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/** What is heard by the bed of each watch, in tenths of what it costs, by whoever makes it and by how loud it is. */
public final class DevHark {
    private static final Map<Duty, Map<String, Float>> ALL = new WeakHashMap<>();
    static boolean on;

    private DevHark() {
    }

    public static void heard(Duty duty, float loud, Vec3d at, Entity who) {
        if (on && duty.phase == Duty.RUNS) {
            String by = who == null ? Registries.BLOCK.getId(duty.world.getBlockState(BlockPos.ofFloored(at)).getBlock()).getPath() : who.getClass().getSimpleName().replace("Entity", "");
            ALL.computeIfAbsent(duty, d -> new TreeMap<>()).merge(by + (loud >= 2.0F ? " blow" : loud >= 1.0F ? " end" : loud >= 0.3F ? " step" : " rustle"), loud, Float::sum);
        }
    }

    static String of(Duty duty) {
        StringBuilder out = new StringBuilder();
        Map<String, Float> all = ALL.getOrDefault(duty, Map.of());
        all.entrySet().stream().sorted((a, b) -> Float.compare(b.getValue(), a.getValue())).limit(12).forEach(e -> out.append(out.length() == 0 ? "" : ", ").append(e.getKey()).append(' ').append(Math.round(e.getValue())));
        return out.toString();
    }
}
