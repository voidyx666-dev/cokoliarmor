package cz.anythinggear;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.block.Block;

public final class ModItems {
	public enum ToolKind { SWORD, PICKAXE, AXE, SHOVEL, HOE }

	public static final Map<Item, Mat> ARMOR_MAT = new HashMap<>();
	public static final Map<Item, Mat> TOOL_MAT = new HashMap<>();
	public static final Map<Item, ToolKind> TOOL_KIND = new HashMap<>();
	private static final List<Item> ARMOR_ITEMS = new ArrayList<>();
	private static final List<Item> TOOL_ITEMS = new ArrayList<>();

	private static final ArmorType[] ARMOR_TYPES = {ArmorType.HELMET, ArmorType.CHESTPLATE, ArmorType.LEGGINGS, ArmorType.BOOTS};
	private static final String[] ARMOR_NAMES = {"helmet", "chestplate", "leggings", "boots"};

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties props) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, AnythingGear.id(name));
		Item item = factory.apply(props.setId(key));
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	private static TagKey<Block> incorrectBlocks(int tier) {
		return switch (tier) {
			case 0 -> BlockTags.INCORRECT_FOR_WOODEN_TOOL;
			case 1 -> BlockTags.INCORRECT_FOR_STONE_TOOL;
			case 2 -> BlockTags.INCORRECT_FOR_IRON_TOOL;
			case 3 -> BlockTags.INCORRECT_FOR_DIAMOND_TOOL;
			default -> BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
		};
	}

	public static void init() {
		for (Mat m : Mat.values()) {
			TagKey<Item> repair = TagKey.create(Registries.ITEM, AnythingGear.id("repairs_" + m.id));

			// ---- ZBROJ ----
			ResourceKey<EquipmentAsset> assetKey = ResourceKey.create(EquipmentAssets.ROOT_ID, AnythingGear.id(m.id));
			ArmorMaterial armorMat = new ArmorMaterial(
				m.armorBase,
				Map.of(ArmorType.HELMET, m.defense[0], ArmorType.CHESTPLATE, m.defense[1],
					ArmorType.LEGGINGS, m.defense[2], ArmorType.BOOTS, m.defense[3]),
				m.enchant,
				SoundEvents.ARMOR_EQUIP_IRON,
				m.toughness,
				m.knockbackRes,
				repair,
				assetKey);
			for (int i = 0; i < 4; i++) {
				ArmorType type = ARMOR_TYPES[i];
				Item item = register(m.id + "_" + ARMOR_NAMES[i], Item::new,
					new Item.Properties().humanoidArmor(armorMat, type).durability(type.getDurability(m.armorBase)));
				ARMOR_MAT.put(item, m);
				ARMOR_ITEMS.add(item);
			}

			// ---- NASTROJE ----
			ToolMaterial tm = new ToolMaterial(incorrectBlocks(m.tier), m.toolDurability, m.toolSpeed, m.toolDamage, m.enchant, repair);
			addTool(m, ToolKind.SWORD, register(m.id + "_sword", Item::new, new Item.Properties().sword(tm, 3f, -2.4f)));
			addTool(m, ToolKind.PICKAXE, register(m.id + "_pickaxe", Item::new, new Item.Properties().pickaxe(tm, 1f, -2.8f)));
			addTool(m, ToolKind.AXE, register(m.id + "_axe", p -> new AxeItem(tm, 5f, -3f, p), new Item.Properties()));
			addTool(m, ToolKind.SHOVEL, register(m.id + "_shovel", p -> new ShovelItem(tm, 1.5f, -3f, p), new Item.Properties()));
			addTool(m, ToolKind.HOE, register(m.id + "_hoe", p -> new HoeItem(tm, -3f, 0f, p), new Item.Properties()));
		}

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(tab -> {
			ARMOR_ITEMS.forEach(tab::accept);
			TOOL_ITEMS.forEach(tab::accept);
		});
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(tab -> TOOL_ITEMS.forEach(tab::accept));
	}

	private static void addTool(Mat m, ToolKind kind, Item item) {
		TOOL_MAT.put(item, m);
		TOOL_KIND.put(item, kind);
		TOOL_ITEMS.add(item);
	}

	private ModItems() {}
}
