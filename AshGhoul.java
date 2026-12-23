package com.example.ashghoul;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;
import java.util.*;

@Mod(AshGhoul.ID)
public class AshGhoul {
    public static final String ID = "ashghoul";
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public static final RegistryObject<Item> SEED = ITEMS.register("ash_seed", () -> new SeedItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> MEAT = ITEMS.register("ghoul_meat", () -> new MeatItem(new Item.Properties()
            .food(new FoodProperties.Builder().nutrition(8).saturationMod(0.8f).meat().alwaysEat().build())));
    public static final RegistryObject<Item> GROWTH = ITEMS.register("growth", () -> new GrowthItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> MASK = ITEMS.register("mask",
            () -> new MaskItem(new Item.Properties()));
    public static final RegistryObject<Item> CLEAVER = ITEMS.register("cleaver",
            () -> new SwordItem(Tiers.DIAMOND, 4, -2.6f, new Item.Properties()));
    public static final RegistryObject<Item> HAMMER = ITEMS.register("hammer", () -> new HammerItem(new Item.Properties()));
    public static final RegistryObject<Item> NEEDLER = ITEMS.register("needler",
            () -> new NeedlerItem(new Item.Properties().durability(250)));

    static final Map<Kind, RegistryObject<EntityType<NamedMob>>> MOBS = new EnumMap<>(Kind.class);
    static {
        for (Kind k : Kind.values()) {
            RegistryObject<EntityType<NamedMob>> type = ENTITIES.register(k.id, () -> EntityType.Builder
                    .<NamedMob>of((t, l) -> new NamedMob(t, l, k), MobCategory.MONSTER)
                    .sized(0.6f, 1.95f).clientTrackingRange(10).build(k.id));
            MOBS.put(k, type);
            ITEMS.register(k.id + "_egg", () -> new ForgeSpawnEggItem(type, k.hunter ? 0xD9D9D9 : 0x2A2230,
                    k.hunter ? 0x35507A : 0xB33A2B, new Item.Properties()));
        }
    }

    static {
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.ashghoul"))
                .icon(() -> new ItemStack(MASK.get()))
                .displayItems((p, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get())))
                .build());
    }

    public AshGhoul() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        ENTITIES.register(bus);
        TABS.register(bus);
        bus.addListener(this::attributes);
        bus.addListener(this::placements);
    }

    private void attributes(EntityAttributeCreationEvent e) {
        MOBS.forEach((k, t) -> e.put(t.get(), NamedMob.attributes(k).build()));
    }

    private void placements(SpawnPlacementRegisterEvent e) {
        for (Kind k : new Kind[]{Kind.KRAYNOVA, Kind.MARK}) {
            e.register(MOBS.get(k).get(), SpawnPlacements.Type.ON_GROUND,
                    net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        }
    }
}
