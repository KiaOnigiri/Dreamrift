package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.guard.Muster;
import com.windykindy49.dreamrift.item.MidnightItems;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.GameEventTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockStateRaycastContext;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.event.BlockPositionSource;
import net.minecraft.world.event.GameEvent;
import net.minecraft.world.event.PositionSource;
import net.minecraft.world.event.Vibrations;
import net.minecraft.world.event.listener.GameEventDispatcher;
import net.minecraft.world.event.listener.GameEventListener;

/**
 * How one hears in one's sleep: as the sculk does. Whatever sets it off is heard here, wool deadens it, and whoever goes softly goes unheard. Nearer than eight blocks every step
 * is heard, farther off only what is louder than a step, and beyond sixteen nothing.
 */
public final class Hearing implements GameEventListener {
    /** How near a step is heard, and how near anything is. */
    public static int NEAR = 8, FAR = 16;
    /** How much of the depth of a sleep the common noises take away: a step, a blow, a block set down, one broken, a door, a bang. */
    public static double STEP = 0.55, BLOW = 1.8, SET = 3.6, BROKEN = 4.6, DOOR = 3.0, BANG = 45.0;
    /** How loud it is beside one of iron when something strikes that is of light, of wool, or only a shadow: so do those who stand guard and are no smiths. */
    public static double SOFT = 0.12;
    /** How loud a blow is on the First Cockerel, who is all feathers, beside one on anybody else; and how loud one is that hits whoever watches, and has them bite their lips. */
    public static double FEATHERS = 0.15, BITES = 0.5;
    private static final Map<GameEvent, Double> LOUD = new HashMap<>();

    /** A blow with something that makes no sound is being struck: nothing of it is heard. */
    static boolean hush;
    /** And one with something that makes hardly any. */
    private static boolean soft;

    private final Duty duty;
    private final PositionSource at;
    private final BlockPos bed;
    private GameEventDispatcher with;
    /** How much farther than others whoever sleeps there hears. */
    private final double keen;

    Hearing(Duty duty, BlockPos bed) {
        this.duty = duty;
        this.bed = bed;
        this.at = new BlockPositionSource(bed);
        this.keen = duty.ward.keen();
    }

    /** Strikes such a blow. Whether it has gone home. */
    public static boolean softly(BooleanSupplier blow) {
        boolean was = soft;
        soft = true;
        try {
            return blow.getAsBoolean();
        } finally {
            soft = was;
        }
    }

    private static double loud(GameEvent event) {
        if (LOUD.isEmpty()) {
            LOUD.put(GameEvent.SWIM, 0.4);
            LOUD.put(GameEvent.FLAP, 0.4);
            LOUD.put(GameEvent.HIT_GROUND, 1.2);
            LOUD.put(GameEvent.SPLASH, 1.0);
            LOUD.put(GameEvent.PROJECTILE_SHOOT, 1.1);
            LOUD.put(GameEvent.PROJECTILE_LAND, 1.4);
            LOUD.put(GameEvent.ENTITY_INTERACT, 0.3);
            LOUD.put(GameEvent.ITEM_INTERACT_START, 0.3);
            LOUD.put(GameEvent.ITEM_INTERACT_FINISH, 0.5);
            LOUD.put(GameEvent.EQUIP, 0.7);
            LOUD.put(GameEvent.ENTITY_MOUNT, 0.5);
            LOUD.put(GameEvent.ENTITY_DISMOUNT, 0.5);
            LOUD.put(GameEvent.EAT, 0.8);
            LOUD.put(GameEvent.DRINK, 0.7);
            LOUD.put(GameEvent.ENTITY_DIE, 1.2);
            LOUD.put(GameEvent.ENTITY_PLACE, 1.5);
            LOUD.put(GameEvent.CONTAINER_OPEN, 1.8);
            LOUD.put(GameEvent.CONTAINER_CLOSE, 1.8);
            LOUD.put(GameEvent.FLUID_PLACE, 2.0);
            LOUD.put(GameEvent.FLUID_PICKUP, 1.6);
            LOUD.put(GameEvent.BLOCK_CHANGE, 1.2);
            LOUD.put(GameEvent.BLOCK_ACTIVATE, 1.4);
            LOUD.put(GameEvent.BLOCK_DEACTIVATE, 1.2);
            LOUD.put(GameEvent.BLOCK_ATTACH, 1.2);
            LOUD.put(GameEvent.BLOCK_DETACH, 1.2);
            LOUD.put(GameEvent.PRIME_FUSE, 2.0);
            LOUD.put(GameEvent.NOTE_BLOCK_PLAY, 7.0);
            LOUD.put(GameEvent.INSTRUMENT_PLAY, 30.0);
            LOUD.put(GameEvent.ENTITY_ROAR, 14.0);
            LOUD.put(GameEvent.SHRIEK, 30.0);
            LOUD.put(GameEvent.SCULK_SENSOR_TENDRILS_CLICKING, 1.2);
        }
        if (event == GameEvent.STEP) {
            return STEP;
        }
        if (event == GameEvent.ENTITY_DAMAGE) {
            return BLOW;
        }
        if (event == GameEvent.BLOCK_PLACE) {
            return SET;
        }
        if (event == GameEvent.BLOCK_DESTROY) {
            return BROKEN;
        }
        if (event == GameEvent.BLOCK_OPEN || event == GameEvent.BLOCK_CLOSE) {
            return DOOR;
        }
        if (event == GameEvent.EXPLODE || event == GameEvent.LIGHTNING_STRIKE) {
            return BANG;
        }
        return LOUD.getOrDefault(event, 0.5 + 0.2 * Vibrations.getFrequency(event));
    }

    void begin(ServerWorld world) {
        if (world.getChunk(this.bed) instanceof WorldChunk chunk) {
            this.with = chunk.getGameEventDispatcher(ChunkSectionPos.getSectionCoord(this.bed.getY()));
            this.with.addListener(this);
        }
    }

    void end() {
        if (this.with != null) {
            this.with.removeListener(this);
            this.with = null;
        }
    }

    @Override
    public PositionSource getPositionSource() {
        return this.at;
    }

    @Override
    public int getRange() {
        return (int)Math.ceil(FAR * this.keen);
    }

    @Override
    public boolean listen(ServerWorld world, GameEvent event, GameEvent.Emitter by, Vec3d at) {
        if (by.sourceEntity() == null && com.windykindy49.dreamrift.quiet.Stripes.quietly(world, BlockPos.ofFloored(at))) {
            // (somebody who stands guard, and has learnt to do it without a sound)
            return false;
        }
        // (where the sculk grows it passes on what it has heard, to him who sleeps in it)
        boolean told = event == GameEvent.SCULK_SENSOR_TENDRILS_CLICKING && this.duty.ward.sculk();
        if (hush || !told && !event.isIn(GameEventTags.VIBRATIONS)) {
            return false;
        }
        Entity who = by.sourceEntity();
        BlockState on = by.affectedState();
        if (who != null && (who.isSpectator() || who.occludeVibrationSignals() || who.bypassesSteppingEffects() && event.isIn(GameEventTags.IGNORE_VIBRATIONS_SNEAKING))) {
            return false;
        }
        if (on != null && on.isIn(BlockTags.DAMPENS_VIBRATIONS)) {
            return false;
        }
        if (event == GameEvent.HIT_GROUND && who instanceof NightComer && !(who instanceof com.windykindy49.dreamrift.quiet.entity.DropEntity)) {
            // (who comes through walls comes down off a step without a thud: only the drops fall so that one hears it)
            return false;
        }
        double loud = loud(event), far = at.distanceTo(Vec3d.ofCenter(this.bed));
        if (event == GameEvent.ENTITY_DAMAGE) {
            loud *= who instanceof com.windykindy49.dreamrift.quiet.entity.CockerelEntity ? FEATHERS : who instanceof PlayerEntity ? BITES : 1.0;
        }
        boolean step = event == GameEvent.STEP || event == GameEvent.SWIM || event == GameEvent.FLAP;
        double near = NEAR * this.keen, most = FAR * this.keen;
        if (far > (step ? near : most)) {
            return false;
        }
        if (step) {
            loud *= this.tread(who);
        } else if (soft || who == null && world.getBlockState(BlockPos.ofFloored(at)).isIn(Muster.GUARDS)) {
            // (what a flower lets go of rustles, and no more)
            loud *= SOFT;
        }
        loud *= far <= near ? 1.0 : 1.0 - 0.85 * (far - near) / Math.max(1.0, most - near);
        if (com.windykindy49.dreamrift.quiet.block.SleepingHeartBlock.near(world, at)) {
            loud *= com.windykindy49.dreamrift.quiet.block.SleepingHeartBlock.DREAMT;
        }
        if (loud <= 0.0 || deadened(world, at, Vec3d.ofCenter(this.bed))) {
            return false;
        }
        this.duty.heard((float)loud, at, who);
        return true;
    }

    /** How loud somebody treads: in boots every step is heard, on one's bare feet hardly one in three. */
    private double tread(Entity who) {
        if (who instanceof PlayerEntity p) {
            if (MidnightItems.quiet(p)) {
                return 0.0;
            }
            ItemStack feet = p.getEquippedStack(EquipmentSlot.FEET);
            return feet.isEmpty() ? 0.35 : 1.0;
        }
        if (who instanceof com.windykindy49.dreamrift.quiet.entity.CreakEntity) {
            return com.windykindy49.dreamrift.quiet.entity.CreakEntity.TREADS;
        }
        return who instanceof LivingEntity ? 0.6 : 1.0;
    }

    /** Whether there is wool between, on every side: so it is with the sculk. */
    private static boolean deadened(ServerWorld world, Vec3d from, Vec3d to) {
        Vec3d a = new Vec3d(Math.floor(from.x) + 0.5, Math.floor(from.y) + 0.5, Math.floor(from.z) + 0.5), b = new Vec3d(Math.floor(to.x) + 0.5, Math.floor(to.y) + 0.5, Math.floor(to.z) + 0.5);
        for (Direction d : Direction.values()) {
            if (world.raycast(new BlockStateRaycastContext(a.offset(d, 1.0E-5), b, s -> s.isIn(BlockTags.OCCLUDES_VIBRATION_SIGNALS))).getType() != HitResult.Type.BLOCK) {
                return false;
            }
        }
        return true;
    }
}
