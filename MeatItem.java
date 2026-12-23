package com.example.ashghoul;

import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public class MeatItem extends Item {
    public MeatItem(Properties p) { super(p); }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!level.isClientSide && entity instanceof Player player) {
            if (Ghoul.is(player)) {
                int before = Ghoul.stage(player);
                Ghoul.addEssence(player, 1);
                player.heal(4);
                if (Ghoul.stage(player) > before)
                    player.sendSystemMessage(Component.translatable("msg.ashghoul.stage", Ghoul.stage(player)));
            } else {
                player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200));
                player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 300, 1));
            }
        }
        return super.finishUsingItem(stack, level, entity);
    }
}
