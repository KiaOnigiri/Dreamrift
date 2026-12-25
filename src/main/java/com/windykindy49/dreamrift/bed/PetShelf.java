package com.windykindy49.dreamrift.bed;

import com.windykindy49.dreamrift.bed.entity.BedEntities;
import com.windykindy49.dreamrift.bed.entity.FigureEntity;
import com.windykindy49.dreamrift.bed.night.NightRun;
import com.windykindy49.dreamrift.bed.room.Room;
import com.windykindy49.dreamrift.core.Dreamer;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Tameable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** The likenesses of the dreamer's pets, on the second shelf among the books. Whoever of them is near the sleeper's body tonight is remembered; those remembered before stay. */
public final class PetShelf {
    /** How far from the body a pet may be to be remembered, in blocks. */
    private static final double NEAR = 48.0;

    private PetShelf() {
    }

    public static void fill(NightRun run, UUID owner, Dreamer d) {
        NbtList known = d.memory.getList("bed_pets", NbtElement.COMPOUND_TYPE);
        ServerWorld home = run.server.getWorld(RegistryKey.of(RegistryKeys.WORLD, new Identifier(d.bodyWorld)));
        if (home != null) {
            Vec3d body = new Vec3d(d.bodyX, d.bodyY, d.bodyZ);
            for (Entity e : home.getOtherEntities(null, new Box(body, body).expand(NEAR), e -> e instanceof Tameable t && owner.equals(t.getOwnerUuid()))) {
                remember(known, e);
            }
        }
        d.memory.put("bed_pets", known);
        for (int i = 0; i < known.size() && i < Room.PETS.length; i++) {
            FigureEntity f = new FigureEntity(BedEntities.FIGURE, run.world());
            int[] p = Room.PETS[i];
            Vec3d at = run.at(p[0] + 0.5, p[1], p[2] + 0.5);
            f.refreshPositionAndAngles(at.x, at.y, at.z, -90.0F, 0.0F);
            f.of(known.getCompound(i));
            run.world().spawnEntity(f);
            run.keep(f);
        }
    }

    private static void remember(NbtList known, Entity pet) {
        String id = pet.getUuidAsString();
        for (int i = 0; i < known.size(); i++) {
            if (known.getCompound(i).getString("pet").equals(id)) {
                known.remove(i);
                break;
            }
        }
        // what it looks like is all that is wanted of it
        NbtCompound all = pet.writeNbt(new NbtCompound()), n = new NbtCompound();
        n.putString("id", EntityType.getId(pet.getType()).toString());
        n.putString("pet", id);
        for (String key : new String[]{"variant", "Variant", "CollarColor", "Sitting", "Age", "Type", "Tame", "Owner", "Color"}) {
            if (all.contains(key)) {
                n.put(key, all.get(key));
            }
        }
        n.putBoolean("Sitting", true);
        known.add(0, n);
        while (known.size() > Room.PETS.length) {
            known.remove(known.size() - 1);
        }
    }
}
