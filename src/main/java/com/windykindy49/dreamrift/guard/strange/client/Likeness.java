package com.windykindy49.dreamrift.guard.strange.client;

import com.mojang.authlib.GameProfile;
import com.windykindy49.dreamrift.guard.strange.PinnedShadowEntity;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.AbstractTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;

/** Whoever a shadow is the shadow of, as they were a moment ago: a likeness that is in no world, and is only there to have an outline. */
final class Likeness extends OtherClientPlayerEntity {
    private static final Team NAMELESS = new Team(new Scoreboard(), "dreamrift_shadow");
    private boolean sits, uses, other;
    private int used;

    static {
        NAMELESS.setNameTagVisibilityRule(AbstractTeam.VisibilityRule.NEVER);
    }

    Likeness(ClientWorld world, GameProfile profile) {
        super(world, profile);
        // (all the outer parts of a skin have an outline)
        this.dataTracker.set(PLAYER_MODEL_PARTS, (byte)0x7E);
    }

    /** Is as the shadow is now. */
    void as(PinnedShadowEntity e) {
        this.age = e.age;
        for (EquipmentSlot s : EquipmentSlot.values()) {
            ItemStack now = e.worn(s);
            if (!ItemStack.areEqual(now, this.getEquippedStack(s))) {
                this.equipStack(s, now.copy());
            }
        }
        this.sits = e.is(PinnedShadowEntity.SITS);
        this.uses = e.is(PinnedShadowEntity.USES);
        this.other = e.is(PinnedShadowEntity.OTHER_HAND);
        this.used = this.uses ? this.used + 1 : 0;
        this.setPose(e.is(PinnedShadowEntity.SNEAKS) ? EntityPose.CROUCHING : EntityPose.STANDING);
        this.limbAnimator.updateLimbs(this.sits ? 0.0F : e.pace(), 0.4F);
        this.prevBodyYaw = this.bodyYaw;
        this.prevHeadYaw = this.headYaw;
        this.prevPitch = this.getPitch();
        this.headYaw = this.prevHeadYaw + MathHelper.wrapDegrees(e.getYaw() - this.prevHeadYaw);
        this.bodyYaw = this.prevBodyYaw + MathHelper.wrapDegrees(e.getYaw() - this.prevBodyYaw) * (e.at() != null ? 0.7F : 0.3F);
        float off = MathHelper.wrapDegrees(this.headYaw - this.bodyYaw);
        if (Math.abs(off) > 50.0F) {
            this.bodyYaw += off - Math.signum(off) * 50.0F;
        }
        this.setPitch(e.getPitch());
        this.prevYaw = this.prevHeadYaw;
        this.setYaw(this.headYaw);
    }

    /** From the first it stands as it ought to. */
    void turned(float yaw) {
        this.bodyYaw = this.prevBodyYaw = this.headYaw = this.prevHeadYaw = yaw;
    }

    @Override
    public AbstractTeam getScoreboardTeam() {
        return NAMELESS;
    }

    @Override
    public boolean hasVehicle() {
        return this.sits;
    }

    @Override
    public boolean isInvisibleTo(PlayerEntity player) {
        return false;
    }

    @Override
    public boolean isSpectator() {
        return false;
    }

    @Override
    public boolean isUsingItem() {
        return this.uses;
    }

    @Override
    public Hand getActiveHand() {
        return this.other ? Hand.OFF_HAND : Hand.MAIN_HAND;
    }

    @Override
    public ItemStack getActiveItem() {
        return this.uses ? this.getStackInHand(this.getActiveHand()) : ItemStack.EMPTY;
    }

    @Override
    public int getItemUseTime() {
        return this.used;
    }

    @Override
    public int getItemUseTimeLeft() {
        return this.uses ? Math.max(1, this.getActiveItem().getMaxUseTime() - this.used) : 0;
    }
}
