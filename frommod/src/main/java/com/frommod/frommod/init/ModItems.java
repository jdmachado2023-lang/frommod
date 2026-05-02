package com.frommod.frommod.init;

import com.frommod.frommod.FROMmod;
import com.frommod.frommod.item.*;
import net.minecraft.world.item.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, FROMmod.MOD_ID);

    // ========== MATERIALS ==========
    public static final RegistryObject<Item> TALISMANIC_CRYSTAL = ITEMS.register("talismanic_crystal",
            () -> new Item(new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> WARDING_STONE = ITEMS.register("warding_stone",
            () -> new Item(new Item.Properties().stacksTo(64)));

    public static final RegistryObject<Item> CREATURE_ESSENCE = ITEMS.register("creature_essence",
            () -> new Item(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> DARK_IRON_INGOT = ITEMS.register("dark_iron_ingot",
            () -> new Item(new Item.Properties().stacksTo(64)));

    // ========== WEAPONS ==========
    public static final RegistryObject<AxeItem> BOYDS_AXE = ITEMS.register("boyds_axe",
            () -> new AxeItem(ModToolTiers.DARK_IRON, 9.0F, -3.2F,
                    new Item.Properties().durability(1200)));

    public static final RegistryObject<SwordItem> COLONY_MACHETE = ITEMS.register("colony_machete",
            () -> new SwordItem(ModToolTiers.DARK_IRON, 5, -2.0F,
                    new Item.Properties().durability(800)));

    public static final RegistryObject<SwordItem> TALISMAN_STAFF = ITEMS.register("talisman_staff",
            () -> new TalismanStaffItem(ModToolTiers.TALISMANIC, 4, -2.4F,
                    new Item.Properties().durability(500).stacksTo(1)));

    public static final RegistryObject<Item> COLONY_RIFLE = ITEMS.register("colony_rifle",
            () -> new ColonyRifleItem(new Item.Properties().stacksTo(1).durability(200)));

    public static final RegistryObject<CrossbowItem> COLONY_CROSSBOW = ITEMS.register("colony_crossbow",
            () -> new CrossbowItem(new Item.Properties().stacksTo(1).durability(326)));

    // ========== ARMOR ==========
    public static final RegistryObject<ArmorItem> DARK_HELMET = ITEMS.register("dark_helmet",
            () -> new ArmorItem(ModArmorMaterials.DARK_IRON, ArmorItem.Type.HELMET,
                    new Item.Properties()));

    public static final RegistryObject<ArmorItem> DARK_CHESTPLATE = ITEMS.register("dark_chestplate",
            () -> new ArmorItem(ModArmorMaterials.DARK_IRON, ArmorItem.Type.CHESTPLATE,
                    new Item.Properties()));

    public static final RegistryObject<ArmorItem> DARK_LEGGINGS = ITEMS.register("dark_leggings",
            () -> new ArmorItem(ModArmorMaterials.DARK_IRON, ArmorItem.Type.LEGGINGS,
                    new Item.Properties()));

    public static final RegistryObject<ArmorItem> DARK_BOOTS = ITEMS.register("dark_boots",
            () -> new ArmorItem(ModArmorMaterials.DARK_IRON, ArmorItem.Type.BOOTS,
                    new Item.Properties()));

    public static final RegistryObject<ArmorItem> SURVIVOR_VEST = ITEMS.register("survivor_vest",
            () -> new ArmorItem(ModArmorMaterials.SURVIVOR, ArmorItem.Type.CHESTPLATE,
                    new Item.Properties()));

    // ========== SPECIAL ITEMS ==========
    public static final RegistryObject<Item> TALISMANIC_WARD = ITEMS.register("talismanic_ward",
            () -> new TalismanicWardItem(new Item.Properties().stacksTo(1).durability(100)));

    public static final RegistryObject<Item> COLONY_RADIO = ITEMS.register("colony_radio",
            () -> new ColonyRadioItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> MONSTER_LURE = ITEMS.register("monster_lure",
            () -> new Item(new Item.Properties().stacksTo(8)));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
