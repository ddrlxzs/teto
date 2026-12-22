package com.fan.tetomod;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;

@Mod(TetoMod.ID)
public class TetoMod {
    public static final String ID = "tetomod";

    static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, ID);

    public static final RegistryObject<SoundEvent> AMBIENT = sound("teto_ambient");
    public static final RegistryObject<SoundEvent> HURT = sound("teto_hurt");
    public static final RegistryObject<SoundEvent> HAPPY = sound("teto_happy");
    public static final RegistryObject<SoundEvent> SONG = sound("teto_song");

    public static final RegistryObject<EntityType<TetoEntity>> TETO = ENTITIES.register("teto",
        () -> EntityType.Builder.of(TetoEntity::new, MobCategory.CREATURE).sized(0.6F, 1.8F).build("teto"));

    public static final RegistryObject<Item> BAGUETTE = ITEMS.register("baguette",
        () -> new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationMod(0.7F).build())));
    public static final RegistryObject<Item> DISC = ITEMS.register("teto_disc",
        () -> new RecordItem(7, SONG, new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 20 * 26));
    public static final RegistryObject<Item> EGG = ITEMS.register("teto_spawn_egg",
        () -> new ForgeSpawnEggItem(TETO, 0xC8354A, 0x333333, new Item.Properties()));

    public static final RegistryObject<SoundEvent> BONK = sound("bonk");
    public static final RegistryObject<SoundEvent> DRILL = sound("drill");
    public static final RegistryObject<SoundEvent> DASH = sound("dash");
    public static final RegistryObject<SoundEvent> FANFARE = sound("fanfare");
    public static final RegistryObject<SoundEvent> FOOLED = sound("fooled");
    public static final RegistryObject<SoundEvent> SQUEAK = sound("squeak");
    public static final RegistryObject<SoundEvent> SONG_TWO = sound("song_two");
    public static final RegistryObject<SoundEvent> SONG_THREE = sound("song_three");

    public static final RegistryObject<Block> RED_BLOCK = BLOCKS.register("red_block",
        () -> new TetoItems.SqueakBlock(BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.WOOL)));
    public static final RegistryObject<Block> BREAD_BLOCK = BLOCKS.register("bread_block",
        () -> new TetoItems.SqueakBlock(BlockBehaviour.Properties.of().strength(0.8F).sound(SoundType.WOOD)));
    public static final RegistryObject<Item> RED_ITEM = ITEMS.register("red_block", () -> new BlockItem(RED_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<Item> BREAD_ITEM = ITEMS.register("bread_block", () -> new BlockItem(BREAD_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<Item> BONKER = ITEMS.register("baguette_bonker", () -> new TetoItems.Bonker(new Item.Properties()));
    public static final RegistryObject<Item> DRILL_TOOL = ITEMS.register("twin_drill", () -> new TetoItems.Drill(new Item.Properties()));
    public static final RegistryObject<Item> CARD = ITEMS.register("april_card", () -> new TetoItems.AprilCard(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> DISC_TWO = ITEMS.register("teto_disc_two",
        () -> new RecordItem(8, SONG_TWO, new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 20 * 22));
    public static final RegistryObject<Item> DISC_THREE = ITEMS.register("teto_disc_three",
        () -> new RecordItem(9, SONG_THREE, new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 20 * 32));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("teto", () -> CreativeModeTab.builder()
        .title(Component.translatable("itemGroup.tetomod"))
        .icon(() -> new ItemStack(BONKER.get()))
        .displayItems((params, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get())))
        .build());

    private static RegistryObject<SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(ID, name)));
    }

    public TetoMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        SOUNDS.register(bus);
        ENTITIES.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        bus.addListener(this::attributes);
    }

    private void attributes(EntityAttributeCreationEvent e) {
        e.put(TETO.get(), TetoEntity.createAttributes().build());
    }
}
