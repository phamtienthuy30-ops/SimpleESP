package com.example.simpleesp;

import java.util.List;

import com.example.simpleesp.config.ModConfig;
import com.example.simpleesp.esp.ChestEsp;
import com.example.simpleesp.esp.EspScanner;
import com.example.simpleesp.esp.ShulkerEsp;
import com.example.simpleesp.esp.StorageEsp;
import com.example.simpleesp.esp.SuspiciousChunkFinder;
import com.example.simpleesp.esp.Tracer;
import com.example.simpleesp.gui.ClickGuiScreen;
import com.example.simpleesp.render.EspRenderHook;
import com.example.simpleesp.render.EspRenderer;
import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;

public class SimpleESPClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModConfig.load();

		// Phím mở menu: mặc định Right Shift, đổi được trong Options > Controls
		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath(SimpleESP.MOD_ID, "main"));
		KeyMapping openGui = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.simpleesp.open_gui", InputConstants.Type.KEYSYM, InputConstants.KEY_RSHIFT, category));

		// Các module (thứ tự = độ ưu tiên khi cùng một block khớp nhiều module)
		ShulkerEsp shulker = new ShulkerEsp();
		ChestEsp chest = new ChestEsp();
		StorageEsp storage = new StorageEsp();
		SuspiciousChunkFinder chunkFinder = new SuspiciousChunkFinder();
		Tracer tracer = new Tracer();

		EspScanner scanner = new EspScanner(List.of(shulker, chest, storage), chunkFinder);
		EspRenderer renderer = new EspRenderer();
		EspRenderHook hook = new EspRenderHook(scanner, renderer, tracer);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			scanner.tick(client);
			while (openGui.consumeClick()) {
				if (client.screen == null) {
					client.setScreen(new ClickGuiScreen());
				}
			}
		});

		WorldRenderEvents.BEFORE_TRANSLUCENT.register(hook::onWorldRender);

		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
			ModConfig.save();
			renderer.close();
		});
	}
}
