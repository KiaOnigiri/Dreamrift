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
    private static final double NEAR = 7.0;
    private final Set<UUID> fed = new HashSet<>();
    private final Map<EntityType<?>, Integer> count = Errand.counts();
    private final Set<EntityType<?>> crowded = new HashSet<>();
    /** Grown ones that would eat but have no other of their kind near. */
    private final Map<EntityType<?>, Integer> apart = Errand.counts();
    /** The one that has eaten, and the one that is to eat after it. */
    private UUID first, other;
    private boolean any, few;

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

    /** The nearest one that could have young with this one and is near enough to come to it: the game's beasts look for one another no farther than eight blocks. */
    private AnimalEntity mate(AnimalEntity a, List<AnimalEntity> all, ServerWorld world) {
        AnimalEntity best = null;
        double least = NEAR * NEAR;
        for (AnimalEntity b : all) {
            if (b != a && b.getType() == a.getType() && ready(b) && !this.fed.contains(b.getUuid()) && b.squaredDistanceTo(a) < least && this.e.may(world, b.getBlockPos())) {
                least = b.squaredDistanceTo(a);
                best = b;
            }
        }
        return best;
    }

    @Override
    Errand.Step next(WakingDoubleEntity self, ServerWorld world) {
        List<AnimalEntity> all = this.about(world);
        Map<EntityType<?>, Integer> kinds = new HashMap<>();
        AnimalEntity first = null, other = null;
        for (AnimalEntity a : all) {
            kinds.merge(a.getType(), 1, Integer::sum);
            first = a.getUuid().equals(this.first) ? a : first;
            other = a.getUuid().equals(this.other) && ready(a) && !this.fed.contains(a.getUuid()) ? a : other;
        }
        if (first != null && other == null && first.isInLove()) {
            // the one that was to come after it is not to be had any more: another will do
            other = this.mate(first, all, world);
        }
        this.first = other == null ? null : this.first;
        this.other = other == null ? null : other.getUuid();
        this.apart.clear();
        this.few = false;
        AnimalEntity best = null;
        double least = 1.0E12;
        for (AnimalEntity a : all) {
            if (this.fed.contains(a.getUuid()) || !this.e.may(world, a.getBlockPos())) {
                continue;
            }
            boolean grown = ready(a), young = a.isBaby(), hurt = hurt(a), second = a == other;
            if (grown && !second && kinds.get(a.getType()) >= CROWD) {
                this.crowded.add(a.getType());
                grown = false;
            }
            if (grown && !second && this.mate(a, all, world) == null) {
                // alone it would eat for nothing
                this.apart.merge(a.getType(), 1, Integer::sum);
                grown = false;
            }
            if (grown && !second && this.e.thing().getCount() < 2) {
                // and so it would if there is nothing left for the other
                this.few = true;
                grown = false;
            }
            if (!grown && !young && !hurt) {
                continue;
            }
            // (one that has eaten waits for its other, and not for long)
            double far = a.squaredDistanceTo(self) - (second ? 1.0E6 : 0.0);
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
            AnimalEntity other = a.getUuid().equals(this.other) ? null : this.mate(a, this.about(world), world);
            this.first = other == null ? null : a.getUuid();
            this.other = other == null ? null : other.getUuid();
        } else {
            return;
        }
        this.count.merge(a.getType(), 1, Integer::sum);
        this.e.use(1);
        world.playSound(null, a.getX(), a.getY(), a.getZ(), SoundEvents.ENTITY_GENERIC_EAT, SoundCategory.NEUTRAL, 0.6F, 0.9F + world.random.nextFloat() * 0.2F);
    }

    /** Two of a kind that are too far from each other may yet come near: the night is long, and they walk about. */
    @Override
    boolean waits() {
        return !this.e.thing().isEmpty() && this.apart.values().stream().anyMatch(n -> n > 1);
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
        } else if (this.e.done() && this.apart.isEmpty() && this.crowded.isEmpty() && !this.few) {
            lines.add(Text.translatable("note.dreamrift.herd.not_hungry"));
        }
        if (!this.apart.isEmpty()) {
            lines.add(Text.translatable("note.dreamrift.herd.apart", Errand.list(this.apart)));
        }
        for (EntityType<?> kind : new ArrayList<>(this.crowded)) {
            lines.add(Text.translatable("note.dreamrift.herd.crowded", kind.getName(), CROWD));
        }
        ItemStack left = this.e.thing();
        if (left.isEmpty()) {
            lines.add(Text.translatable("note.dreamrift.herd.no_feed"));
        } else if (!this.count.isEmpty() || this.few) {
            lines.add(Text.translatable("note.dreamrift.left_over", left.getName(), left.getCount()));
        }
    }

    int fed() {
        return this.count.values().stream().mapToInt(n -> n).sum();
    }
}
