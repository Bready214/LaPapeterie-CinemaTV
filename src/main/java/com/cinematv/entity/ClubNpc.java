package com.cinematv.entity;

import com.cinematv.block.BarRegisterBlockEntity;
import com.cinematv.block.PoleBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

import java.util.EnumSet;

/**
 * Personnel de la boîte : barman (derrière la caisse, sert les clients) ou danseuse (se promène dans la boîte,
 * rejoint une barre de pole dance et y danse avec une emote Emotecraft). Réglable à l'outil de réglage.
 */
public class ClubNpc extends PathfinderMob {
    public static final int BARMAN = 0, DANCER = 1;
    public static final int OUTFITS = 4;
    public static final String DEFAULT_EMOTE = "Casualonas (QSMP)";

    private static final EntityDataAccessor<Integer> ROLE = SynchedEntityData.defineId(ClubNpc.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> OUTFIT = SynchedEntityData.defineId(ClubNpc.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DANCING = SynchedEntityData.defineId(ClubNpc.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<String> EMOTE = SynchedEntityData.defineId(ClubNpc.class, EntityDataSerializers.STRING);

    public BlockPos home;
    public int radius = 12, danceSeconds = 40, walkSeconds = 15;
    public boolean usePoles = true;

    public ClubNpc(EntityType<? extends ClubNpc> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.25);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ROLE, DANCER);
        entityData.define(OUTFIT, 0);
        entityData.define(DANCING, false);
        entityData.define(EMOTE, DEFAULT_EMOTE);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new DanceGoal());
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8f));
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    public int role() {
        return entityData.get(ROLE);
    }

    public void setRole(int r) {
        entityData.set(ROLE, r == BARMAN ? BARMAN : DANCER);
    }

    public int outfit() {
        return entityData.get(OUTFIT);
    }

    public void setOutfit(int o) {
        entityData.set(OUTFIT, Math.floorMod(o, OUTFITS));
    }

    public boolean dancing() {
        return entityData.get(DANCING);
    }

    public String emote() {
        return entityData.get(EMOTE);
    }

    public void setEmote(String e) {
        entityData.set(EMOTE, e == null || e.isBlank() ? DEFAULT_EMOTE : e.length() > 64 ? e.substring(0, 64) : e);
    }

    // ------------------------------------------------------------ réglages

    public CompoundTag settings() {
        CompoundTag t = new CompoundTag();
        t.putString("Name", hasCustomName() ? getCustomName().getString() : "");
        t.putInt("Role", role());
        t.putInt("Outfit", outfit());
        t.putString("Emote", emote());
        t.putInt("Radius", radius);
        t.putInt("Dance", danceSeconds);
        t.putInt("Walk", walkSeconds);
        t.putBoolean("Poles", usePoles);
        return t;
    }

    public void applySettings(CompoundTag t) {
        String n = t.getString("Name").trim();
        setCustomName(n.isEmpty() ? null : Component.literal(n.length() > 32 ? n.substring(0, 32) : n));
        setCustomNameVisible(!n.isEmpty());
        setRole(t.getInt("Role"));
        setOutfit(t.getInt("Outfit"));
        setEmote(t.getString("Emote"));
        radius = Math.max(0, Math.min(48, t.getInt("Radius")));
        danceSeconds = Math.max(5, Math.min(600, t.getInt("Dance")));
        walkSeconds = Math.max(0, Math.min(600, t.getInt("Walk")));
        usePoles = t.getBoolean("Poles");
        home = blockPosition();
        entityData.set(DANCING, false);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.merge(settings());
        tag.remove("Name");
        if (home != null) tag.putLong("Home", home.asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Role")) setRole(tag.getInt("Role"));
        setOutfit(tag.getInt("Outfit"));
        if (tag.contains("Emote")) setEmote(tag.getString("Emote"));
        if (tag.contains("Radius")) radius = tag.getInt("Radius");
        if (tag.contains("Dance")) danceSeconds = tag.getInt("Dance");
        if (tag.contains("Walk")) walkSeconds = tag.getInt("Walk");
        if (tag.contains("Poles")) usePoles = tag.getBoolean("Poles");
        if (tag.contains("Home")) home = BlockPos.of(tag.getLong("Home"));
    }

    // ------------------------------------------------------------ interactions

    @Override
    protected InteractionResult mobInteract(Player p, InteractionHand hand) {
        boolean tool = p.getItemInHand(hand).getItem() instanceof com.cinematv.item.ConfigToolItem;
        if (tool) {
            if (level().isClientSide) DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.cinematv.client.ClientHooks.openNpc(getId()));
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (role() == BARMAN) {
            BlockPos reg = nearestRegister();
            if (reg == null) {
                if (!level().isClientSide) p.displayClientMessage(Component.literal("§7« Il n'y a pas de caisse ici… »"), true);
            } else if (level().isClientSide) {
                BlockPos r = reg;
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.cinematv.client.ClientHooks.openShop(r));
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    private BlockPos nearestRegister() {
        BlockPos me = blockPosition(), best = null;
        for (BlockPos p : BlockPos.betweenClosed(me.offset(-4, -2, -4), me.offset(4, 2, 4)))
            if (level().getBlockEntity(p) instanceof BarRegisterBlockEntity && (best == null || p.distSqr(me) < best.distSqr(me))) best = p.immutable();
        return best;
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        // Le personnel n'est blessé que par un joueur en créatif (pour le retirer) ou /kill
        if (src.getEntity() instanceof Player p && p.getAbilities().instabuild) {
            discard();
            return true;
        }
        return src.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) && super.hurt(src, amount);
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return !dancing();
    }

    // ------------------------------------------------------------ danse

    /** Cherche une barre libre (sans autre danseuse) autour de la maison. */
    private BlockPos findPole() {
        if (!(level() instanceof ServerLevel sl)) return null;
        BlockPos c = home == null ? blockPosition() : home, best = null;
        int r = Math.max(4, radius);
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-r, -3, -r), c.offset(r, 3, r))) {
            var st = sl.getBlockState(p);
            if (!(st.getBlock() instanceof PoleBlock) || !st.getValue(PoleBlock.BOTTOM)) continue;
            boolean taken = !sl.getEntitiesOfClass(ClubNpc.class, new net.minecraft.world.phys.AABB(p).inflate(1.2), n -> n != this).isEmpty();
            if (!taken && (best == null || p.distSqr(blockPosition()) < best.distSqr(blockPosition()))) best = p.immutable();
        }
        return best;
    }

    private class DanceGoal extends Goal {
        private int timer, phase; // 0 = se promène, 1 = va à la barre, 2 = danse
        private BlockPos pole;
        private Vec3 spot;

        DanceGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return true;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            if (home == null) home = blockPosition();
            if (role() == BARMAN) {
                entityData.set(DANCING, false);
                // Reste derrière son comptoir
                if (blockPosition().distSqr(home) > 2 && getNavigation().isDone())
                    getNavigation().moveTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5, 0.8);
                return;
            }
            timer--;
            switch (phase) {
                case 0 -> {
                    entityData.set(DANCING, false);
                    if (timer <= 0) {
                        pole = usePoles ? findPole() : null;
                        if (pole != null) {
                            // On se place juste à côté de la barre, côté de la piste
                            Vec3 c = Vec3.atBottomCenterOf(pole);
                            Vec3 d = position().subtract(c).multiply(1, 0, 1);
                            d = d.lengthSqr() < 0.01 ? new Vec3(0, 0, 1) : d.normalize();
                            spot = c.add(d.scale(0.45));
                            getNavigation().moveTo(spot.x, spot.y, spot.z, 0.8);
                            phase = 1;
                            timer = 20 * 20;
                        } else {
                            phase = 2;
                            timer = danceSeconds * 20;
                            spot = null;
                            getNavigation().stop();
                        }
                    } else if (getNavigation().isDone() && radius > 0 && random.nextInt(80) == 0) {
                        BlockPos h = home;
                        getNavigation().moveTo(h.getX() + 0.5 + random.nextInt(radius * 2 + 1) - radius, h.getY(),
                                h.getZ() + 0.5 + random.nextInt(radius * 2 + 1) - radius, 0.6);
                    }
                }
                case 1 -> {
                    if (spot == null || timer <= 0) {
                        phase = 0;
                        timer = 40;
                    } else if (position().distanceToSqr(spot) < 0.9 || getNavigation().isDone()) {
                        getNavigation().stop();
                        if (position().distanceToSqr(spot) < 2.5) moveTo(spot.x, spot.y, spot.z, getYRot(), getXRot());
                        phase = 2;
                        timer = danceSeconds * 20;
                    }
                }
                case 2 -> {
                    entityData.set(DANCING, true);
                    getNavigation().stop();
                    if (pole != null) {
                        getLookControl().setLookAt(pole.getX() + 0.5, getEyeY(), pole.getZ() + 0.5);
                        float yaw = (float) (Math.toDegrees(Math.atan2(pole.getZ() + 0.5 - getZ(), pole.getX() + 0.5 - getX())) - 90);
                        setYRot(yaw);
                        yBodyRot = yaw;
                        yHeadRot = yaw;
                    }
                    if (timer <= 0) {
                        entityData.set(DANCING, false);
                        pole = null;
                        phase = 0;
                        timer = Math.max(1, walkSeconds) * 20;
                    }
                }
            }
        }
    }
}
