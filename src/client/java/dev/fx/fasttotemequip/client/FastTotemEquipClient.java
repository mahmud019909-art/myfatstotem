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
 * <p>SHIFT + RIGHT-CLICK or SHIFT + LEFT-CLICK on a Totem of Undying in any player-inventory slot
 * swaps it into the empty offhand. With the offhand occupied, right-click does nothing (and is
 * swallowed) while left-click falls back to vanilla shift-click behaviour.
 */
public final class FastTotemEquipClient implements ClientModInitializer {
	private static final int OFFHAND_SWAP_BUTTON = 40;
	private static final int PLAYER_STORAGE_SLOT_COUNT = 36;

	/** Mouse button whose release must be swallowed, or -1 if none. */
	private static int swallowReleaseOfButton = -1;

	@Override
	public void onInitializeClient() {
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen instanceof AbstractContainerScreen<?>) {
				ScreenMouseEvents.allowMouseClick(screen).register(FastTotemEquipClient::allowClick);
				ScreenMouseEvents.allowMouseRelease(screen).register(FastTotemEquipClient::allowRelease);
			}
		});
	}

	/** @return {@code false} to cancel the click (we handled it or deliberately block it). */
	private static boolean allowClick(Screen screen, MouseButtonEvent event) {
		int button = event.button();
		boolean right = button == InputConstants.MOUSE_BUTTON_RIGHT;
		boolean left = button == InputConstants.MOUSE_BUTTON_LEFT;

		if (!right && !left) {
			return true;
		}

		swallowReleaseOfButton = -1;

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

		if (!player.getOffhandItem().isEmpty()) {
			if (right) {
				// Offhand occupied: right-click does nothing at all.
				swallowReleaseOfButton = button;
				return false;
			}

			// Left-click with a full offhand: leave vanilla shift-click alone.
			return true;
		}

		swallowReleaseOfButton = button;
		gameMode.handleContainerInput(menu.containerId, slot.index, OFFHAND_SWAP_BUTTON, ContainerInput.SWAP, player);
		return false;
	}

	private static boolean allowRelease(Screen screen, MouseButtonEvent event) {
		if (swallowReleaseOfButton != -1 && event.button() == swallowReleaseOfButton) {
			swallowReleaseOfButton = -1;
			return false;
		}

		return true;
	}

	private static boolean isPlayerStorageSlot(Slot slot, Inventory inventory) {
		return slot.container == inventory && slot.getContainerSlot() < PLAYER_STORAGE_SLOT_COUNT;
	}
}
