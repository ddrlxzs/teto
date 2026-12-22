package com.fan.tetomod;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(TetoMod.ID)
public class TetoMod {
    public static final String ID = "tetomod";

    static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ID);
    static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public static final RegistryObject<SoundEvent> AMBIENT = sound("teto_ambient");
    public static final RegistryObject<SoundEvent> HURT = sound("teto_hurt");
    public static final RegistryObject<SoundEvent> HAPPY = sound("teto_happy");
    public static final RegistryObject<SoundEvent> SONG = sound("teto_song");
    public static final RegistryObject<SoundEvent> BONK = sound("bonk");
    public static final RegistryObject<SoundEvent> DRILL = sound("drill");
    public static final RegistryObject<SoundEvent> DASH = sound("dash");
    public static final RegistryObject<SoundEvent> FANFARE = sound("fanfare");
    public static final RegistryObject<SoundEvent> FOOLED = sound("fooled");
    public static final RegistryObject<SoundEvent> SQUEAK = sound("squeak");
    public static final RegistryObject<SoundEvent> THROW = sound("throw");

    public static final RegistryObject<EntityType<TetoEntity>> TETO = ENTITIES.register("teto",
        () -> EntityType.Builder.of(TetoEntity::new, MobCategory.CREATURE).sized(0.6F, 1.8F).build("teto"));
    public static final RegistryObject<EntityType<TetoEntity>> BAKER = ENTITIES.register("baker",
        () -> EntityType.Builder.of(TetoEntity::new, MobCategory.CREATURE).sized(0.6F, 1.8F).build("baker"));
    public static final RegistryObject<EntityType<BreadShot>> BREAD_SHOT = ENTITIES.register("bread_shot",
        () -> EntityType.Builder.<BreadShot>of(BreadShot::new, MobCategory.MISC)
            .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build("bread_shot"));

    public static final RegistryObject<Block> RED_BLOCK = BLOCKS.register("red_block",
        () -> new TetoItems.SqueakBlock(BlockBehaviour.Properties.of().strength(1.0F).sound(SoundType.WOOL)));
    public static final RegistryObject<Block> BREAD_BLOCK = BLOCKS.register("bread_block",
        () -> new TetoItems.SqueakBlock(BlockBehaviour.Properties.of().strength(0.8F).sound(SoundType.WOOD)));
    public static final RegistryObject<Block> LAMP = BLOCKS.register("teto_lamp",
        () -> new TetoItems.SqueakBlock(BlockBehaviour.Properties.of().strength(0.6F).sound(SoundType.GLASS).lightLevel(s -> 15)));

    public static final RegistryObject<Item> BAGUETTE = ITEMS.register("baguette",
        () -> new TetoItems.Tip(new Item.Properties().food(
            new FoodProperties.Builder().nutrition(6).saturationMod(0.7F).build())));
    public static final RegistryObject<Item> GOLDEN = ITEMS.register("golden_baguette",
        () -> new TetoItems.Tip(new Item.Properties().rarity(Rarity.RARE).food(
            new FoodProperties.Builder().nutrition(10).saturationMod(1.2F).alwaysEat()
                .effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 200, 1), 1.0F)
                .effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, 2400, 1), 1.0F).build())));
    public static final RegistryObject<Item> MINI = ITEMS.register("mini_baguette", () -> new TetoItems.Toss(new Item.Properties()));
    public static final RegistryObject<Item> BONKER = ITEMS.register("baguette_bonker", () -> new TetoItems.Bonker(new Item.Properties()));
    public static final RegistryObject<Item> DRILL_TOOL = ITEMS.register("twin_drill", () -> new TetoItems.Drill(new Item.Properties()));
    public static final RegistryObject<Item> CARD = ITEMS.register("april_card", () -> new TetoItems.AprilCard(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> DISC = ITEMS.register("teto_disc",
        () -> new RecordItem(7, SONG, new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 5114));
    public static final RegistryObject<Item> EGG = ITEMS.register("teto_spawn_egg",
        () -> new ForgeSpawnEggItem(TETO, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final RegistryObject<Item> BAKER_EGG = ITEMS.register("baker_spawn_egg",
        () -> new ForgeSpawnEggItem(BAKER, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
    public static final RegistryObject<Item> RED_ITEM = block("red_block", RED_BLOCK);
    public static final RegistryObject<Item> BREAD_ITEM = block("bread_block", BREAD_BLOCK);
    public static final RegistryObject<Item> LAMP_ITEM = block("teto_lamp", LAMP);

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("teto", () -> CreativeModeTab.builder()
        .title(Component.translatable("itemGroup.tetomod"))
        .icon(() -> new ItemStack(BONKER.get()))
        .backgroundSuffix("tetomod.png")
        .displayItems((params, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get())))
        .build());

    private static RegistryObject<SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ID, name)));
    }

    private static RegistryObject<Item> block(String name, RegistryObject<Block> b) {
        return ITEMS.register(name, () -> new BlockItem(b.get(), new Item.Properties()));
    }

    public TetoMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        SOUNDS.register(bus);
        ENTITIES.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        Net.register();
        bus.addListener(this::attributes);
    }

    private void attributes(EntityAttributeCreationEvent e) {
        e.put(TETO.get(), TetoEntity.createAttributes().build());
        e.put(BAKER.get(), TetoEntity.createAttributes().build());
    }
}
