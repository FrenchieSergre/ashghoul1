package com.example.ashghoul;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;

public class HammerItem extends SwordItem {
    public HammerItem(Properties p) { super(Tiers.DIAMOND, 7, -3.3f, p); }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        target.knockback(1.5, attacker.getX() - target.getX(), attacker.getZ() - target.getZ());
        return super.hurtEnemy(stack, target, attacker);
    }
}
