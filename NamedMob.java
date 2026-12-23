package com.example.ashghoul;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.monster.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.nbt.CompoundTag;

public class NamedMob extends Monster implements RangedAttackMob {
    public final Kind kind;
    private final ServerBossEvent bar;

    public NamedMob(EntityType<? extends Monster> type, Level level, Kind kind) {
        super(type, level);
        this.kind = kind;
        bar = kind == Kind.TUMAN ? new ServerBossEvent(Component.translatable("entity.ashghoul.tuman"),
                BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS) : null;
        // цели добавляются здесь: в registerGoals() поле kind ещё пустое
        goalSelector.addGoal(2, kind == Kind.AGATA
                ? new RangedAttackGoal(this, 1.0, 30, 16f) : new MeleeAttackGoal(this, 1.1, false));
        if (kind.hunter) {
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                    p -> Ghoul.is((Player) p) && !p.getItemBySlot(EquipmentSlot.HEAD).is(AshGhoul.MASK.get())));
            targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, NamedMob.class, 10, true, false,
                    m -> !((NamedMob) m).kind.hunter));
        } else {
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                    p -> !Ghoul.is((Player) p)));
            targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, NamedMob.class, 10, true, false,
                    m -> ((NamedMob) m).kind.hunter));
        }
    }

    static AttributeSupplier.Builder attributes(Kind k) {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, k.health).add(Attributes.ATTACK_DAMAGE, k.damage)
                .add(Attributes.MOVEMENT_SPEED, k.speed).add(Attributes.FOLLOW_RANGE, 32);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8f));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance diff, MobSpawnType reason,
                                        SpawnGroupData data, CompoundTag tag) {
        ItemStack weapon = switch (kind) {
            case KRAYNOVA -> new ItemStack(AshGhoul.CLEAVER.get());
            case PLATON -> new ItemStack(AshGhoul.HAMMER.get());
            default -> ItemStack.EMPTY;
        };
        setItemSlot(EquipmentSlot.MAINHAND, weapon);
        setDropChance(EquipmentSlot.MAINHAND, kind == Kind.PLATON ? 0.5f : 0.1f);
        if (kind.hunter) {
            setItemSlot(EquipmentSlot.HEAD, new ItemStack(AshGhoul.MASK.get()));
            setDropChance(EquipmentSlot.HEAD, 0.15f);
        }
        return super.finalizeSpawn(level, diff, reason, data, tag);
    }

    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        Arrow arrow = new Arrow(level(), this);
        double dx = target.getX() - getX(), dz = target.getZ() - getZ();
        double dy = target.getY(0.33) - arrow.getY() + Math.sqrt(dx * dx + dz * dz) * 0.2;
        arrow.shoot(dx, dy, dz, 1.6f, 4f);
        arrow.setBaseDamage(kind.damage / 1.5);
        level().addFreshEntity(arrow);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide && kind == Kind.TUMAN && tickCount % 40 == 0 && getHealth() < getMaxHealth() / 2)
            heal(3);
        if (bar != null) bar.setProgress(getHealth() / getMaxHealth());
    }

    @Override
    public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); if (bar != null) bar.addPlayer(p); }
    @Override
    public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); if (bar != null) bar.removePlayer(p); }
}
