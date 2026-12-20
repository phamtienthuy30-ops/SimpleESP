package com.example.simpleesp.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

import com.example.simpleesp.config.ModConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Menu SimpleESP: nền tối + thanh tab + các nút bật/tắt và slider.
 * Dùng widget gốc của Minecraft cho phần input để ổn định giữa các phiên bản.
 */
public class ClickGuiScreen extends Screen {
	private enum Tab {
		GENERAL("General"), CHEST("Chest"), SHULKER("Shulker"),
		STORAGE("Storage"), TRACER("Tracer"), CHUNKS("Chunks");

		final String label;

		Tab(String label) {
			this.label = label;
		}
	}

	private static final int W = 400, H = 250;
	private static final int ACCENT = 0xFF7C5CFF;

	private static Tab currentTab = Tab.GENERAL; // nhớ tab lần mở trước
	private final List<Swatch> swatches = new ArrayList<>();
	private int left, top, rowY;

	private record Swatch(int x, int y, IntSupplier rgb) {}

	public ClickGuiScreen() {
		super(Component.literal("SimpleESP"));
	}

	@Override
	protected void init() {
		swatches.clear();
		left = (width - W) / 2;
		top = (height - H) / 2;

		Tab[] tabs = Tab.values();
		int tw = (W - 20) / tabs.length;
		for (int i = 0; i < tabs.length; i++) {
			final Tab t = tabs[i];
			Button b = Button.builder(Component.literal(t.label), btn -> {
				currentTab = t;
				rebuildWidgets();
			}).bounds(left + 10 + i * tw, top + 28, tw - 2, 18).build();
			b.active = (t != currentTab);
			addRenderableWidget(b);
		}

		rowY = top + 56;
		buildTab(ModConfig.get());
	}

	private void buildTab(ModConfig c) {
		switch (currentTab) {
			case GENERAL -> {
				toggle("SimpleESP", () -> c.enabled, v -> c.enabled = v);
				slider("Max distance", 16, 256, true, c.maxDistance, v -> c.maxDistance = (float) v);
				slider("Outline thickness", 0.01, 0.10, false, c.lineThickness, v -> c.lineThickness = (float) v);
				button("Reset to defaults", () -> {
					ModConfig.reset();
					rebuildWidgets();
				});
			}
			case CHEST -> espTab(c.chest);
			case SHULKER -> {
				espTab(c.shulker, false);
				toggle("Use dye colors (17)", () -> c.shulker.useDyeColors, v -> c.shulker.useDyeColors = v);
				colorRow(() -> c.shulker.color, v -> c.shulker.color = v); // màu cho shulker chưa nhuộm
			}
			case STORAGE -> espTab(c.storage);
			case TRACER -> {
				toggle("Tracer", () -> c.tracer.enabled, v -> c.tracer.enabled = v);
				slider("Line width", 0.5, 5, false, c.tracer.width, v -> c.tracer.width = (float) v);
				slider("Opacity", 0.1, 1, false, c.tracer.alpha, v -> c.tracer.alpha = (float) v);
				toggle("Use target color", () -> c.tracer.useTargetColor, v -> c.tracer.useTargetColor = v);
				colorRow(() -> c.tracer.color, v -> c.tracer.color = v);
			}
			case CHUNKS -> {
				toggle("Suspicious chunk finder", () -> c.chunks.enabled, v -> c.chunks.enabled = v);
				slider("Min containers", 1, 64, true, c.chunks.minContainers, v -> c.chunks.minContainers = (int) v);
				slider("Min spawners", 1, 16, true, c.chunks.minSpawners, v -> c.chunks.minSpawners = (int) v);
				slider("Min trial spawners", 1, 16, true, c.chunks.minTrialSpawners, v -> c.chunks.minTrialSpawners = (int) v);
				slider("Outline thickness", 0.05, 0.5, false, c.chunks.thickness, v -> c.chunks.thickness = (float) v);
				colorRow(() -> c.chunks.color, v -> c.chunks.color = v);
			}
		}
	}

	private void espTab(ModConfig.EspCfg e) {
		espTab(e, true);
	}

	private void espTab(ModConfig.EspCfg e, boolean withColor) {
		toggle("Enabled", () -> e.enabled, v -> e.enabled = v);
		toggle("Outline", () -> e.outline, v -> e.outline = v);
		slider("Fill opacity", 0, 1, false, e.fillAlpha, v -> e.fillAlpha = (float) v);
		if (withColor) colorRow(() -> e.color, v -> e.color = v);
	}

	// ------------------------------------------------------------------
	// Row helpers
	// ------------------------------------------------------------------
	private void toggle(String label, BooleanSupplier get, Consumer<Boolean> set) {
		Button b = Button.builder(toggleText(label, get.getAsBoolean()), btn -> {
			set.accept(!get.getAsBoolean());
			btn.setMessage(toggleText(label, get.getAsBoolean()));
		}).bounds(left + 20, rowY, W - 40, 20).build();
		addRenderableWidget(b);
		rowY += 24;
	}

	private static Component toggleText(String label, boolean on) {
		return Component.literal(label + ": ")
				.append(Component.literal(on ? "ON" : "OFF")
						.withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED));
	}

	private void button(String label, Runnable action) {
		addRenderableWidget(Button.builder(Component.literal(label), btn -> action.run())
				.bounds(left + 20, rowY, W - 40, 20).build());
		rowY += 24;
	}

	private void slider(String label, double min, double max, boolean integer,
						double current, DoubleConsumer set) {
		addRenderableWidget(new Slider(left + 20, rowY, W - 40, 20, label, min, max, current, integer, set));
		rowY += 24;
	}

	/** Một hàng: ô xem trước màu + 3 slider R/G/B. */
	private void colorRow(IntSupplier get, IntConsumer set) {
		int x = left + 20;
		swatches.add(new Swatch(x, rowY, get));
		int sw = (W - 40 - 26) / 3;
		String[] names = {"R", "G", "B"};
		for (int i = 0; i < 3; i++) {
			final int shift = 16 - 8 * i;
			addRenderableWidget(new Slider(x + 26 + i * sw, rowY, sw - 2, 20, names[i], 0, 255,
					(get.getAsInt() >> shift) & 255, true, v -> {
						int cur = get.getAsInt();
						set.accept((cur & ~(255 << shift)) | (((int) v) << shift));
					}));
		}
		rowY += 24;
	}

	// ------------------------------------------------------------------
	// Render
	// ------------------------------------------------------------------
	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
		super.renderBackground(g, mouseX, mouseY, delta);

		g.fill(left, top, left + W, top + H, 0xE6101018);          // panel
		g.fill(left, top, left + W, top + 22, 0xFF1B1B2A);         // header
		g.fill(left, top + 22, left + W, top + 23, ACCENT);        // đường accent
		g.drawString(font, "SimpleESP", left + 10, top + 7, 0xFFFFFFFF);
		g.drawString(font, "ESC: close  |  changes are saved automatically",
				left + 10, top + H - 14, 0xFF8888AA);

		for (Swatch s : swatches) {
			g.fill(s.x - 1, s.y - 1, s.x + 21, s.y + 21, 0xFFFFFFFF);
			g.fill(s.x, s.y, s.x + 20, s.y + 20, 0xFF000000 | s.rgb.getAsInt());
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false; // singleplayer không bị pause khi mở menu
	}

	@Override
	public void removed() {
		ModConfig.save();
		super.removed();
	}

	// ------------------------------------------------------------------
	// Slider
	// ------------------------------------------------------------------
	private static final class Slider extends AbstractSliderButton {
		private final String label;
		private final double min, max;
		private final boolean integer;
		private final DoubleConsumer setter;

		Slider(int x, int y, int w, int h, String label, double min, double max,
			   double current, boolean integer, DoubleConsumer setter) {
			super(x, y, w, h, Component.empty(), Math.max(0, Math.min(1, (current - min) / (max - min))));
			this.label = label;
			this.min = min;
			this.max = max;
			this.integer = integer;
			this.setter = setter;
			updateMessage();
		}

		private double real() {
			double v = min + (max - min) * value;
			return integer ? Math.round(v) : v;
		}

		@Override
		protected void updateMessage() {
			double v = real();
			setMessage(Component.literal(label + ": " + (integer ? String.valueOf((int) v) : String.format("%.2f", v))));
		}

		@Override
		protected void applyValue() {
			setter.accept(real());
		}
	}
}
