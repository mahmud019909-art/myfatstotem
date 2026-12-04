package dev.fx.fasttotemequip.client;

import com.mojang.blaze3d.platform.InputConstants;

import dev.fx.fasttotemequip.client.mixin.AbstractContainerScreenAccessor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Items;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;

/**
 * FX Fast Totem Equip.
 *
 * <p>SHIFT + RIGHT-CLICK on a Totem of Undying in any player-inventory slot (hotbar or main
 * inventory) swaps it into the empty offhand using vanilla's own offhand-swap container action,
 * so the server sees exactly the same packet as pressing the swap-offhand key over that slot.
 */
public final class FastTotemEquipClient implements ClientModInitializer {
	/** Container "button" value that vanilla's SWAP action uses for the offhand. */
	private static final int OFFHAND_SWAP_BUTTON = 40;

	/** Player-inventory container slots 0..35 are hotbar (0-8) and main inventory (9-35). */
	private static final int PLAYER_STORAGE_SLOT_COUNT = 36;

	/** True while the matching right-button release of a handled click must be swallowed. */
	private static boolean swallowNextRightRelease;

	@Override
	public void onInitializeClient() {
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen instanceof AbstractContainerScreen<?>) {
				// The handlers are stateless, so a second registration after a resize-triggered
				// re-init is harmless: the first one to cancel a click stops the event chain.
				ScreenMouseEvents.allowMouseClick(screen).register(FastTotemEquipClient::allowClick);
				ScreenMouseEvents.allowMouseRelease(screen).register(FastTotemEquipClient::allowRelease);
			}
		});
	}

	/** @return {@code false} to cancel the click (we handled it or deliberately block it). */
	private static boolean allowClick(Screen screen, MouseButtonEvent event) {
		if (event.button() != InputConstants.MOUSE_BUTTON_RIGHT) {
			return true;
		}

		swallowNextRightRelease = false;

		Minecraft client = Minecraft.getInstance();

		if (!client.hasShiftDown() || !(screen instanceof AbstractContainerScreen<?> containerScreen)) {
			return true;
		}

		LocalPlayer player = client.player;
		MultiPlayerGameMode gameMode = client.gameMode;

		if (player == null || gameMode == null) {
			return true;
		}

		AbstractContainerMenu menu = containerScreen.getMenu();

		// Never interfere while the player is carrying an item on the cursor.
		if (!menu.getCarried().isEmpty()) {
			return true;
		}

		Slot slot = ((AbstractContainerScreenAccessor) containerScreen).fxfasttotemequip$getHoveredSlot();

		if (slot == null || !isPlayerStorageSlot(slot, player.getInventory())) {
			return true;
		}

		if (!slot.getItem().is(Items.TOTEM_OF_UNDYING)) {
			return true;
		}

		// From here on the click is ours: swallow it so vanilla's shift-click quick-move
		// can never also move the totem somewhere else.
		swallowNextRightRelease = true;

		// Offhand occupied: do nothing at all.
		if (!player.getOffhandItem().isEmpty()) {
			return false;
		}

		// The container action is applied to the client menu immediately (prediction), so the
		// offhand reads as occupied on any repeated event and cannot trigger a second swap.
		gameMode.handleContainerInput(menu.containerId, slot.index, OFFHAND_SWAP_BUTTON, ContainerInput.SWAP, player);
		return false;
	}

	private static boolean allowRelease(Screen screen, MouseButtonEvent event) {
		if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT && swallowNextRightRelease) {
			swallowNextRightRelease = false;
			return false;
		}

		return true;
	}

	private static boolean isPlayerStorageSlot(Slot slot, Inventory inventory) {
		return slot.container == inventory && slot.getContainerSlot() < PLAYER_STORAGE_SLOT_COUNT;
	}
}
