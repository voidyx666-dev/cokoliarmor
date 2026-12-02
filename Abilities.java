package cz.anythinggear;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Vsechny schopnosti zbroji a nastroju (strana serveru). */
public final class Abilities {
	/** true = vybuchy rozbijeji bloky, false = jen davaji poskozeni/knockback. */
	public static final boolean EXPLOSIONS_BREAK_BLOCKS = false;

	public static final int TNT_ARMOR_COOLDOWN_TICKS = 200; // 10 s
	public static final int CRYSTAL_ARMOR_COOLDOWN_TICKS = 4; // "spam", jen aby to nezabilo server
	public static final float TNT_ARMOR_POWER = 3.0f;
	public static final float CRYSTAL_ARMOR_POWER = 2.0f;
	public static final float TNT_TOOL_POWER = 2.0f;
	public static final float CRYSTAL_TOOL_POWER = 4.0f; // 2x vic nez TNT

	private static final Map<UUID, Long> IMMUNE_UNTIL = new HashMap<>();
	private static final Map<UUID, Long> NEXT_BLAST = new HashMap<>();

	private static final EquipmentSlot[] ARMOR_SLOTS = {
		EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	/** Vrati material, pokud ma hrac na sobe vsechny 4 kusy stejne sady, jinak null. */
	public static Mat fullSet(Player p) {
		Mat found = null;
		for (EquipmentSlot slot : ARMOR_SLOTS) {
			Item item = p.getItemBySlot(slot).getItem();
			Mat m = ModItems.ARMOR_MAT.get(item);
			if (m == null || (found != null && found != m)) {
				return null;
			}
			found = m;
		}
		return found;
	}

	public static void init() {
		// --- pasivni efekty zbroji ---
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer p : server.getPlayerList().getPlayers()) {
				tickPlayer(p);
			}
		});

		// --- imunity ---
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
			if (!(entity instanceof Player p)) {
				return true;
			}
			if (source.is(DamageTypeTags.IS_EXPLOSION)) {
				Long until = IMMUNE_UNTIL.get(p.getUUID());
				if (until != null && p.level().getGameTime() <= until) {
					return false; // vlastni vybuch nic neubere
				}
				if (fullSet(p) == Mat.OBSIDIAN) {
					return false;
				}
			}
			if (source.is(DamageTypeTags.IS_FALL) && fullSet(p) == Mat.HAY) {
				return false;
			}
			return true;
		});

		// --- efekty nastroju pri zasahu ---
		ServerLivingEntityEvents.AFTER_DAMAGE.register((target, source, baseDamage, damageTaken, blocked) -> {
			if (!(source.getEntity() instanceof ServerPlayer attacker) || source.getDirectEntity() != attacker) {
				return;
			}
			Mat m = ModItems.TOOL_MAT.get(attacker.getMainHandItem().getItem());
			if (m == null) {
				return;
			}
			ServerLevel level = (ServerLevel) attacker.level();
			switch (m) {
				case LAVA -> target.igniteForSeconds(8); // "fire aspect"
				case WATER -> {
					Vec3 dir = target.position().subtract(attacker.position());
					dir = new Vec3(dir.x, 0, dir.z).normalize();
					target.push(dir.x * 2.0, 0.6, dir.z * 2.0);
					target.hurtMarked = true;
				}
				case TNT -> blast(level, target.getX(), target.getY() + 0.5, target.getZ(), TNT_TOOL_POWER, attacker);
				case END_CRYSTAL -> blast(level, target.getX(), target.getY() + 0.5, target.getZ(), CRYSTAL_TOOL_POWER, attacker);
				default -> { }
			}
		});

		// --- TNT / crystal krumpac, sekera a lopata bouchaji i pri tezeni ---
		PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
			if (!(level instanceof ServerLevel sl) || !(player instanceof ServerPlayer sp)) {
				return;
			}
			Item held = sp.getMainHandItem().getItem();
			Mat m = ModItems.TOOL_MAT.get(held);
			ModItems.ToolKind kind = ModItems.TOOL_KIND.get(held);
			if (m == null || kind == null || kind == ModItems.ToolKind.SWORD || kind == ModItems.ToolKind.HOE) {
				return;
			}
			if (m == Mat.TNT) {
				blast(sl, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, TNT_TOOL_POWER, sp);
			} else if (m == Mat.END_CRYSTAL) {
				blast(sl, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, CRYSTAL_TOOL_POWER, sp);
			}
		});
	}

	/** Zavola se, kdyz klient posle paket po stisku F. */
	public static void onPowerKey(ServerPlayer p) {
		Mat m = fullSet(p);
		if (m == Mat.COAL) {
			smeltHeldStack(p);
			return;
		}
		if (m != Mat.TNT && m != Mat.END_CRYSTAL) {
			return;
		}
		ServerLevel level = (ServerLevel) p.level();
		long now = level.getGameTime();
		Long next = NEXT_BLAST.get(p.getUUID());
		if (next != null && now < next) {
			return;
		}
		if (m == Mat.TNT) {
			NEXT_BLAST.put(p.getUUID(), now + TNT_ARMOR_COOLDOWN_TICKS);
			blast(level, p.getX(), p.getY() + 0.5, p.getZ(), TNT_ARMOR_POWER, p);
		} else {
			NEXT_BLAST.put(p.getUUID(), now + CRYSTAL_ARMOR_COOLDOWN_TICKS);
			blast(level, p.getX(), p.getY() + 0.5, p.getZ(), CRYSTAL_ARMOR_POWER, p);
		}
	}

	/** Uhelna zbroj: F = okamzite vypecou cely stack v ruce (ingot, maso, cokoli co ma smelting recept). */
	private static void smeltHeldStack(ServerPlayer p) {
		ServerLevel level = (ServerLevel) p.level();
		ItemStack held = p.getMainHandItem();
		if (held.isEmpty()) {
			return;
		}
		SingleRecipeInput input = new SingleRecipeInput(held);
		Optional<RecipeHolder<SmeltingRecipe>> recipe = level.recipeAccess().getRecipeFor(RecipeType.SMELTING, input, level);
		if (recipe.isEmpty()) {
			return;
		}
		ItemStack perItem = recipe.get().value().assemble(input);
		if (perItem.isEmpty()) {
			return;
		}
		int total = perItem.getCount() * held.getCount();
		p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		while (total > 0) {
			ItemStack out = perItem.copy();
			int n = Math.min(total, out.getMaxStackSize());
			out.setCount(n);
			total -= n;
			if (!p.getInventory().add(out)) {
				p.drop(out, false);
			}
		}
	}

	private static void blast(ServerLevel level, double x, double y, double z, float power, LivingEntity immune) {
		IMMUNE_UNTIL.put(immune.getUUID(), level.getGameTime() + 10);
		level.explode(null, x, y, z, power,
			EXPLOSIONS_BREAK_BLOCKS ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE);
	}

	private static void tickPlayer(ServerPlayer p) {
		Mat m = fullSet(p);
		if (m == null) {
			return;
		}
		switch (m) {
			case FEATHER -> {
				if (!p.onGround() && p.getDeltaMovement().y < -0.1) {
					give(p, "slow_falling", 0);
				}
			}
			case SUGARCANE -> give(p, "speed", 1);
			case REDSTONE -> give(p, "speed", 0);
			case EMERALD -> {
				give(p, "hero_of_the_village", 0);
				give(p, "luck", 1);
			}
			case LAVA -> give(p, "fire_resistance", 0);
			case WATER -> {
				give(p, "water_breathing", 0);
				give(p, "dolphins_grace", 0);
			}
			default -> { }
		}
	}

	/** Efekt hledam pres registr podle id, aby kod nezavisel na prejmenovani konstant. */
	private static void give(ServerPlayer p, String effectPath, int amplifier) {
		BuiltInRegistries.MOB_EFFECT.get(Identifier.fromNamespaceAndPath("minecraft", effectPath)).ifPresent(holder -> {
			MobEffectInstance current = p.getEffect(holder);
			if (current == null || current.getDuration() < 20) {
				p.addEffect(new MobEffectInstance(holder, 40, amplifier, false, false, true));
			}
		});
	}

	private Abilities() {}
}
