package com.example.ashghoul;

import net.minecraft.world.effect.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AshGhoul.ID)
public class Events {
    @SubscribeEvent
    public static void eat(LivingEntityUseItemEvent.Start e) {
        if (e.getEntity() instanceof Player p && Ghoul.is(p) && e.getItem().isEdible()
                && !e.getItem().is(AshGhoul.MEAT.get())) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void drops(LivingDropsEvent e) {
        var victim = e.getEntity();
        e.getDrops().removeIf(d -> d.getItem().is(AshGhoul.GROWTH.get()));
        if (victim instanceof AbstractVillager || victim instanceof AbstractIllager || victim instanceof NamedMob) {
            int count = victim instanceof NamedMob m && m.kind == Kind.TUMAN ? 16 : 1 + victim.getRandom().nextInt(2);
            e.getDrops().add(new ItemEntity(victim.level(), victim.getX(), victim.getY(), victim.getZ(),
                    new ItemStack(AshGhoul.MEAT.get(), count)));
        }
    }

    @SubscribeEvent
    public static void toss(ItemTossEvent e) {
        if (e.getEntity().getItem().is(AshGhoul.GROWTH.get())) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        Player p = e.player;
        if (e.phase != TickEvent.Phase.END || p.level().isClientSide || p.tickCount % 20 != 0) return;
        boolean ghoul = Ghoul.is(p);
        int stage = ghoul ? Ghoul.stage(p) : 0;
        boolean has = p.containerMenu.getCarried().is(AshGhoul.GROWTH.get());
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack s = p.getInventory().getItem(i);
            if (s.is(AshGhoul.GROWTH.get())) {
                has = true;
                if (GrowthItem.stage(s) != stage) s.getOrCreateTag().putInt("stage", stage);
            }
        }
        if (!ghoul) return;
        if (!has) p.getInventory().add(new ItemStack(AshGhoul.GROWTH.get()));
        buff(p, MobEffects.DAMAGE_BOOST, stage - 1);
        if (stage >= 2) buff(p, MobEffects.MOVEMENT_SPEED, 0);
        if (stage >= 3) buff(p, MobEffects.DAMAGE_RESISTANCE, 0);
        if (p.getFoodData().getFoodLevel() > 6) buff(p, MobEffects.REGENERATION, 0);
    }

    private static void buff(Player p, MobEffect effect, int level) {
        // длительность больше 50 тиков нужна, чтобы регенерация успевала срабатывать
        var current = p.getEffect(effect);
        if (current == null || current.getDuration() < 30)
            p.addEffect(new MobEffectInstance(effect, 100, level, true, false));
    }
}
