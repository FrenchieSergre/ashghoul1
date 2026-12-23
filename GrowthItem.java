package com.example.ashghoul;

import com.google.common.collect.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Отросток гуля. Стадия лежит в NBT предмета и обновляется из Events. */
public class GrowthItem extends Item {
    public GrowthItem(Properties p) { super(p); }

    static int stage(ItemStack s) { return s.getOrCreateTag().getInt("stage"); }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        int st = stack.hasTag() ? stack.getTag().getInt("stage") : 0;
        if (slot != EquipmentSlot.MAINHAND || st == 0) return ImmutableMultimap.of();
        return ImmutableMultimap.of(
                Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_UUID, "growth",
                        3 + st * 3, AttributeModifier.Operation.ADDITION),
                Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_UUID, "growth",
                        -2.2, AttributeModifier.Operation.ADDITION));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!Ghoul.is(player) || Ghoul.stage(player) < 2) return InteractionResultHolder.pass(stack);
        if (!level.isClientSide) {
            if (Ghoul.stage(player) == 2) {          // рывок
                Vec3 look = player.getLookAngle();
                player.push(look.x * 1.6, 0.35, look.z * 1.6);
                player.hurtMarked = true;
                player.getCooldowns().addCooldown(this, 60);
            } else {                                 // круговой удар
                for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class,
                        player.getBoundingBox().inflate(5), e -> e != player && e.isAlive())) {
                    t.hurt(player.damageSources().playerAttack(player), 10);
                    t.knockback(1.2, player.getX() - t.getX(), player.getZ() - t.getZ());
                }
                player.causeFoodExhaustion(6);
                player.getCooldowns().addCooldown(this, 160);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
