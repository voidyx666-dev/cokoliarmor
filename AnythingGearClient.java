package cz.anythinggear;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public class AnythingGearClient implements ClientModInitializer {
	private static KeyMapping powerKey;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(AnythingGear.id("main"));
		// Vychozi klavesa F (v zakladu "prohodit ruce"). Zmenit lze v Options > Controls.
		powerKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.anythinggear.power", InputConstants.Type.KEYSYM, InputConstants.KEY_F, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			LocalPlayer player = client.player;
			if (player == null) {
				return;
			}
			Mat set = Abilities.fullSet(player);

			boolean clicked = false;
			while (powerKey.consumeClick()) {
				clicked = true;
			}
			if ((set == Mat.TNT || set == Mat.COAL) && clicked) {
				ClientPlayNetworking.send(new AnythingGear.PowerPayload());
			} else if (set == Mat.END_CRYSTAL && (clicked || powerKey.isDown())) {
				ClientPlayNetworking.send(new AnythingGear.PowerPayload()); // drz F = spam
			}

			if (set == Mat.LAVA) {
				walkOnFluid(player, FluidTags.LAVA, player.isInLava());
			} else if (set == Mat.WATER) {
				walkOnFluid(player, FluidTags.WATER, player.isInWater());
			}
		});
	}

	/** Chuze po tekutine; Shift = potopit se. Pohyb hrace ridi klient, proto to bezi tady. */
	private static void walkOnFluid(LocalPlayer p, TagKey<Fluid> fluid, boolean inFluid) {
		if (p.isShiftKeyDown()) {
			return;
		}
		Vec3 v = p.getDeltaMovement();
		if (inFluid) {
			p.setDeltaMovement(v.x, Math.max(v.y, 0.12), v.z);
			p.resetFallDistance();
		} else if (v.y <= 0) {
			BlockPos below = BlockPos.containing(p.getX(), p.getY() - 0.2, p.getZ());
			if (p.level().getFluidState(below).is(fluid)) {
				p.setDeltaMovement(v.x, 0, v.z);
				p.setOnGround(true);
				p.resetFallDistance();
			}
		}
	}
}
