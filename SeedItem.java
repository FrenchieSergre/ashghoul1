package com.example.ashghoul;

import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

public class SeedItem extends Item {
    public SeedItem(Properties p) { super(p); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (Ghoul.is(player)) return InteractionResultHolder.fail(stack);
        if (!level.isClientSide) {
            Ghoul.turn(player);
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100));
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160));
            player.sendSystemMessage(Component.translatable("msg.ashghoul.turned"));
            stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
