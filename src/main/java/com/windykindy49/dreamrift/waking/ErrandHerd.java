package com.windykindy49.dreamrift.waking;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.item.FoodComponent;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/** The animals: each that eats what he was given gets its share, once a night. Grown ones by twos, so that there are young ones after it; young ones to grow; one's own beasts that are hurt, to heal. */
final class ErrandHerd extends Errand.Work {
    /** More than so many of a kind about the house, and he does not see to it that there are more. */
    static int CROWD = 24;
    private final Set<UUID> fed = new HashSet<>();
    private final Map<EntityType<?>, Integer> count = Errand.counts();
    private final Set<EntityType<?>> crowded = new HashSet<>();
    private boolean any;

    ErrandHerd(Errand e) {
        super(e);
    }

    @Override
    boolean look(ServerWorld world) {
        this.any = !this.about(world).isEmpty();
        return true;
    }

    private List<AnimalEntity> about(ServerWorld world) {
        ItemStack feed = this.e.thing();
        return feed.isEmpty() ? List.of() : world.getEntitiesByClass(AnimalEntity.class, new Box(this.e.bed).expand(Errand.REACH, 7.0, Errand.REACH), a -> a.isAlive() && a.isBreedingItem(feed) && !a.hasVehicle());
    }

    private static boolean hurt(AnimalEntity a) {
        return a instanceof TameableEntity t && t.isTamed() && a.getHealth() < a.getMaxHealth();
    }

    @Override
    Errand.Step next(WakingDoubleEntity self, ServerWorld world) {
        List<AnimalEntity> all = this.about(world);
        Map<EntityType<?>, Integer> kinds = new HashMap<>(), ready = new HashMap<>();
        for (AnimalEntity a : all) {
            kinds.merge(a.getType(), 1, Integer::sum);
            if (!this.fed.contains(a.getUuid()) && ready(a)) {
                ready.merge(a.getType(), 1, Integer::sum);
            }
        }
        AnimalEntity best = null;
        double least = 1.0E12;
        for (AnimalEntity a : all) {
            if (this.fed.contains(a.getUuid()) || !this.e.may(world, a.getBlockPos())) {
                continue;
            }
            boolean grown = ready(a), young = a.isBaby(), hurt = hurt(a);
            if (grown && kinds.get(a.getType()) >= CROWD) {
                this.crowded.add(a.getType());
                grown = false;
            }
            // one that has eaten already waits for its other: he looks for the nearest of the same kind to it
            boolean second = this.pairing == a.getType();
            if (grown && !second && ready.getOrDefault(a.getType(), 0) < 2) {
                grown = false;
            }
            if (!grown && !young && !hurt) {
                continue;
            }
            double far = a.squaredDistanceTo(self) - (second ? 400.0 : 0.0);
            if (far < least) {
                least = far;
                best = a;
            }
        }
        if (best == null) {
            return null;
        }
        AnimalEntity one = best;
        return new Errand.Step(2.6, 10) {
            @Override
            Vec3d at() {
                return one.isAlive() && !one.isRemoved() ? one.getPos().add(0.0, one.getHeight() * 0.6, 0.0) : null;
            }

            @Override
            void act(WakingDoubleEntity self, ServerWorld world) {
                ErrandHerd.this.feed(self, world, one);
            }

            @Override
            void missed() {
                ErrandHerd.this.fed.add(one.getUuid());
            }
        };
    }

    /** Of which kind one has eaten and waits for its other. */
    private EntityType<?> pairing;

    private static boolean ready(AnimalEntity a) {
        return a.getBreedingAge() == 0 && a.canEat() && !(a instanceof TameableEntity t && !t.isTamed()) && !(a instanceof net.minecraft.entity.passive.AbstractHorseEntity h && !h.isTame());
    }

    private void feed(WakingDoubleEntity self, ServerWorld world, AnimalEntity a) {
        ItemStack feed = this.e.thing();
        if (feed.isEmpty() || !a.isBreedingItem(feed)) {
            return;
        }
        this.fed.add(a.getUuid());
        self.swing();
        FoodComponent food = feed.getItem().getFoodComponent();
        if (hurt(a)) {
            a.heal(food == null ? 2.0F : food.getHunger());
        } else if (a.isBaby()) {
            a.growUp(PassiveEntity.toGrowUpAge(-a.getBreedingAge()), true);
        } else if (ready(a)) {
            a.lovePlayer(null);
            this.pairing = this.pairing == a.getType() ? null : a.getType();
        } else {
            return;
        }
        this.count.merge(a.getType(), 1, Integer::sum);
        this.e.use(1);
        world.playSound(null, a.getX(), a.getY(), a.getZ(), SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.NEUTRAL, 0.6F, 0.9F + world.random.nextFloat() * 0.2F);
    }

    @Override
    boolean did() {
        return !this.count.isEmpty();
    }

    @Override
    void tell(List<Text> lines) {
        if (!this.any) {
            lines.add(Text.translatable("note.dreamrift.herd.none"));
            return;
        }
        if (!this.count.isEmpty()) {
            lines.add(Text.translatable("note.dreamrift.herd.fed", Errand.list(this.count)));
        } else if (this.e.done()) {
            lines.add(Text.translatable("note.dreamrift.herd.not_hungry"));
        }
        for (EntityType<?> kind : new ArrayList<>(this.crowded)) {
            lines.add(Text.translatable("note.dreamrift.herd.crowded", kind.getName(), CROWD));
        }
        ItemStack left = this.e.thing();
        if (left.isEmpty()) {
            lines.add(Text.translatable("note.dreamrift.herd.no_feed"));
        } else if (!this.count.isEmpty()) {
            lines.add(Text.translatable("note.dreamrift.left_over", left.getName(), left.getCount()));
        }
    }

    int fed() {
        return this.count.values().stream().mapToInt(n -> n).sum();
    }
}
