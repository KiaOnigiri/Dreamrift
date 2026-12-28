package com.windykindy49.dreamrift.quiet;

import com.windykindy49.dreamrift.Dreamrift;
import com.windykindy49.dreamrift.core.Dreamer;
import com.windykindy49.dreamrift.core.DreamerState;
import com.windykindy49.dreamrift.core.Sonnik;
import com.windykindy49.dreamrift.registry.ModItems;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

/** What one has met with on a watch opens its page in the dream book, and does its deed in the tab of the chapter. Nothing of either is seen before; and nobody is told of it but by the book. */
public final class QuietLearn {
    /** How near somebody has to come to one who sleeps badly to see that it is so; and to whoever comes by night. */
    public static double SEES = 12.0, MEETS = 9.0;
    private static Map<Item, String> byItem;
    private static Map<EntityType<?>, String> byFolk;

    private QuietLearn() {
    }

    static void init() {
        ServerTickEvents.END_SERVER_TICK.register(QuietLearn::tick);
    }

    private static Map<Item, String> byItem() {
        if (byItem == null) {
            Map<Item, String> m = new HashMap<>();
            m.put(ModItems.NIGHT_VIAL, "quiet_restless");
            m.put(QuietThings.CHAIR_ITEM, "quiet_chair");
            m.put(QuietThings.EGG_ITEM, "quiet_egg");
            m.put(QuietThings.UNFADING_ITEM, "quiet_candle");
            m.put(QuietThings.THROWER_ITEM, "quiet_thrower");
            m.put(QuietGear.PLAN_THROWER, "quiet_thrower");
            m.put(QuietThings.SINGER_ITEM, "quiet_box");
            m.put(QuietGear.PLAN_BOX, "quiet_box");
            m.put(QuietThings.CAT_POST_ITEM, "quiet_watch_cat");
            m.put(QuietThings.TROPHY, "quiet_cockerel");
            m.put(QuietThings.FOLDING, "quiet_service");
            m.put(QuietGear.HOUR, "quiet_pay");
            m.put(QuietGear.LOGBOOK, "quiet_logbook");
            m.put(QuietThings.PLUSH_ITEM, "quiet_plush");
            m.put(QuietMore.HEART_ITEM, "quiet_heart");
            m.put(QuietMore.COCOON_ITEM, "quiet_cocoon");
            for (Item i : new Item[]{QuietGear.RATTLE, QuietGear.CAP, QuietGear.PLUGS, QuietGear.MASK}) {
                m.put(i, "quiet_gear");
            }
            byItem = m;
        }
        return byItem;
    }

    private static Map<EntityType<?>, String> byFolk() {
        if (byFolk == null) {
            Map<EntityType<?>, String> m = new HashMap<>();
            m.put(QuietThings.SLEEPLESS, "quiet_sleepless");
            m.put(QuietThings.MOSQUITO, "quiet_mosquito");
            m.put(QuietThings.DROP, "quiet_drop");
            m.put(QuietThings.CREAK, "quiet_creak");
            m.put(QuietThings.DRAUGHT, "quiet_draught");
            m.put(QuietThings.SHADOW, "quiet_shadow");
            m.put(QuietThings.THOUGHT, "quiet_thought");
            m.put(QuietThings.ALARM, "quiet_alarm");
            m.put(QuietThings.CAT, "quiet_cat");
            m.put(QuietThings.CHILL, "quiet_chill");
            m.put(QuietThings.MOTH, "quiet_moth");
            m.put(QuietThings.SNAIL, "quiet_snail");
            m.put(QuietMore.THIEF, "quiet_thief");
            m.put(QuietMore.MAGPIE, "quiet_magpie");
            byFolk = m;
        }
        return byFolk;
    }

    /** A chapter of the book is opened. */
    public static void learn(ServerPlayerEntity player, String... entries) {
        for (String e : entries) {
            Sonnik.learn(player, "quiet_" + e);
        }
    }

    /** Does a deed of the chapter's own tab for this one, if it is not done yet; whether it did. The first of all of them, by which the tab is there, goes along with every other. */
    public static boolean grant(ServerPlayerEntity player, String deed) {
        if (player.networkHandler == null || player.getServer() == null) {
            return false;
        }
        Advancement a = player.getServer().getAdvancementLoader().get(Dreamrift.id("quiet/" + deed));
        if (a == null) {
            return false;
        }
        AdvancementProgress p = player.getAdvancementTracker().getProgress(a);
        if (p.isDone()) {
            return false;
        }
        if (!deed.equals("root")) {
            grant(player, "root");
        }
        for (String c : p.getUnobtainedCriteria()) {
            player.getAdvancementTracker().grantCriterion(a, c);
        }
        return true;
    }

    /** Whoever sleeps wants five minutes more. The first time ever one is told how one says yes to that. */
    static void five(ServerPlayerEntity player) {
        learn(player, "five");
        net.minecraft.nbt.NbtCompound own = Quiet.data(com.windykindy49.dreamrift.core.DreamerState.of(player));
        if (!own.getBoolean("five")) {
            own.putBoolean("five", true);
            com.windykindy49.dreamrift.core.DreamerState.of(player.getServer()).markDirty();
            player.sendMessage(net.minecraft.text.Text.translatable("message.dreamrift.quiet.five"), true);
        }
    }

    /** They have had them, for the so-many-eth time, and have not woken. */
    static void held(ServerPlayerEntity player, int time) {
        grant(player, "five");
        if (time >= 5) {
            grant(player, "five_times_five");
        }
    }

    /** They have watched over themselves for so many hours by now. */
    static void alone(ServerPlayerEntity player, int hours) {
        if (hours >= 12) {
            grant(player, "self_twelve");
        }
        if (hours >= 24) {
            grant(player, "self_round");
        }
    }

    /** For everybody who watches there at this moment. */
    public static void all(Duty duty, String deed) {
        for (ServerPlayerEntity p : duty == null ? java.util.List.<ServerPlayerEntity>of() : duty.inside()) {
            grant(p, deed);
        }
    }

    private static void tick(MinecraftServer server) {
        if (Quiet.ON == 0 || server.getTicks() % 10 != 3) {
            return;
        }
        int n = 0;
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            // (one after another, so that it is never all of them in one tick)
            if ((server.getTicks() / 10 + n++) % 2 == 0 && p.isAlive() && !p.isSpectator()) {
                looks(p);
            }
        }
    }

    private static void looks(ServerPlayerEntity p) {
        Dreamer d = DreamerState.of(p);
        if (QuietWorld.is(p.getWorld())) {
            Duty duty = Duty.of(p.getUuid());
            if (duty == null) {
                return;
            }
            for (LivingEntity e : duty.foes.values()) {
                String chapter = byFolk().get(e.getType());
                if (chapter != null && !Sonnik.knows(d, chapter) && e.squaredDistanceTo(p) < MEETS * MEETS) {
                    Sonnik.learn(p, chapter);
                }
            }
            if (duty.cock != null) {
                learn(p, "cockerel");
            }
            return;
        }
        for (int i = 0; i < p.getInventory().size(); i++) {
            ItemStack s = p.getInventory().getStack(i);
            if (s.isOf(QuietThings.THROWER_ITEM)) {
                grant(p, "thrower");
            } else if (s.isOf(QuietThings.EGG_ITEM)) {
                // (its page may be open already: they have sat by an egg of somebody else's)
                grant(p, "egg");
            }
            String chapter = s.isEmpty() ? null : byItem().get(s.getItem());
            if (chapter != null && !Sonnik.knows(d, chapter)) {
                Sonnik.learn(p, chapter);
                if (chapter.equals("quiet_restless")) {
                    learn(p, "chair");
                }
            }
        }
        if (!Sonnik.knows(d, "quiet_restless") && !p.getWorld().isDay()) {
            for (VillagerEntity v : p.getWorld().getEntitiesByClass(VillagerEntity.class, p.getBoundingBox().expand(SEES, 5.0, SEES), v -> v.isSleeping() && Restless.badly(v))) {
                if (p.canSee(v)) {
                    learn(p, "restless", "chair");
                    return;
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ on a watch

    static void entered(ServerPlayerEntity p, Duty duty) {
        grant(p, "root");
        learn(p, "restless", "chair", "island", "sleep", "noise", "hands", "pillow", "light");
        if (duty.inside().size() >= Duty.MOST) {
            all(duty, "four");
        }
        if (duty.ward instanceof Flame) {
            learn(p, "things", "candle");
        } else if (duty.ward instanceof Egg) {
            learn(p, "things", "egg");
        } else if (duty.ward instanceof Patch) {
            learn(p, "things", "garden");
        } else if (duty.ward instanceof Sleeper s && s.kind == Sleeper.Kind.SELF) {
            learn(p, "self", "logbook");
        } else if (duty.ward instanceof Sleeper s && s.kind == Sleeper.Kind.FRIEND) {
            learn(p, "friend");
        } else if (duty.ward instanceof Sleeper s && s.kind == Sleeper.Kind.GOLEM) {
            learn(p, "golem");
        } else if (duty.ward instanceof Below) {
            learn(p, "warden", "heart");
        } else if (duty.ward instanceof Heat) {
            learn(p, "things", "forge");
        } else if (duty.ward instanceof Sack) {
            learn(p, "things", "sack");
        } else if (duty.ward instanceof Silk) {
            learn(p, "things", "cocoon");
        }
    }

    /** Somebody has stood an hour to its end. */
    static void hour(ServerPlayerEntity p) {
        learn(p, "clock", "pay");
        grant(p, "hour");
    }

    /** Somebody has stood a watch to its end. */
    static void stood(ServerPlayerEntity p, Dreamer d, Ward ward, boolean calm) {
        learn(p, "service", "clock");
        if (ward.cradle()) {
            learn(p, "things", "candle", "garden", "sleepers");
            grant(p, "cradle");
        } else {
            grant(p, "watch");
            if (calm) {
                grant(p, "calm");
            }
        }
        if (ward instanceof Sleeper s) {
            learn(p, "sleepers");
            if (s.kind == Sleeper.Kind.SELF) {
                grant(p, "self");
            } else if (s.kind == Sleeper.Kind.GOLEM) {
                grant(p, "golem");
            } else if (s.kind == Sleeper.Kind.SMITH) {
                grant(p, "smith");
            } else if (s.kind == Sleeper.Kind.CAT) {
                grant(p, "catnap");
            }
        } else if (ward instanceof Below) {
            grant(p, "warden");
        } else if (ward instanceof Heat) {
            grant(p, "forge");
        } else if (ward instanceof Sack) {
            grant(p, "sack");
        } else if (ward instanceof Silk) {
            grant(p, "cocoon");
            learn(p, "moon_moth");
        } else if (ward instanceof Flame) {
            grant(p, "candle");
        } else if (ward instanceof Egg) {
            grant(p, "chick");
        } else if (ward instanceof Patch t) {
            grant(p, "garden");
            if (t.whole() && t.plants() >= 12) {
                grant(p, "garden_all");
            }
        }
        int watches = d.count(Quiet.WATCHES);
        if (watches >= 10) {
            grant(p, "ten");
        }
        if (watches >= 30) {
            grant(p, "thirty");
        }
        if (watches >= Quiet.VETERAN) {
            grant(p, "hundred");
        }
    }

    /** Whoever is it by whose hand something has been done, if it is a player who is there. */
    public static void by(Entity who, String deed) {
        if (who instanceof ServerPlayerEntity p) {
            grant(p, deed);
        }
    }
}
