package com.example.simpleesp.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

import com.example.simpleesp.SimpleESP;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import net.fabricmc.loader.api.FabricLoader;

/** Config đơn giản, lưu tại .minecraft/config/simpleesp.json */
public final class ModConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static ModConfig instance = new ModConfig();

	// ---- chung ----
	public boolean enabled = true;
	public float maxDistance = 128f;      // block
	public float lineThickness = 0.03f;   // nửa độ dày outline, block

	// ---- module ----
	public EspCfg chest = new EspCfg(true, 0xFFAA00, 0.30f);
	public ShulkerCfg shulker = new ShulkerCfg();
	public EspCfg storage = new EspCfg(false, 0x40E0D0, 0.25f);
	public TracerCfg tracer = new TracerCfg();
	public ChunkCfg chunks = new ChunkCfg();

	public static class EspCfg {
		public boolean enabled = true;
		public boolean outline = true;
		public float fillAlpha = 0.30f;
		public int color = 0xFFFFFF; // RGB

		public EspCfg() {}

		public EspCfg(boolean enabled, int color, float fillAlpha) {
			this.enabled = enabled;
			this.color = color;
			this.fillAlpha = fillAlpha;
		}
	}

	public static class ShulkerCfg extends EspCfg {
		/** true: dùng màu thật của từng loại shulker (17 màu). false: dùng 'color' cho tất cả. */
		public boolean useDyeColors = true;

		public ShulkerCfg() {
			super(true, 0xB070FF, 0.35f); // 'color' = màu cho shulker chưa nhuộm / khi tắt useDyeColors
		}
	}

	public static class TracerCfg {
		public boolean enabled = true;
		public float width = 1.5f;        // ~ pixel
		public float alpha = 0.85f;
		public boolean useTargetColor = true;
		public int color = 0xFFFFFF;
	}

	public static class ChunkCfg {
		public boolean enabled = false;
		public int minContainers = 12;     // chest/barrel/shulker/hopper/dispenser trong 1 chunk
		public int minSpawners = 2;
		public int minTrialSpawners = 3;
		public float thickness = 0.15f;
		public int color = 0xFF3030;
	}

	// ---- API ----
	public static ModConfig get() {
		return instance;
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("simpleesp.json");
	}

	public static void load() {
		Path p = path();
		if (Files.exists(p)) {
			try (Reader r = Files.newBufferedReader(p)) {
				ModConfig loaded = GSON.fromJson(r, ModConfig.class);
				if (loaded != null) instance = loaded;
			} catch (Exception e) {
				SimpleESP.LOGGER.warn("Could not read config, using defaults", e);
				instance = new ModConfig();
			}
		}
		instance.sanitize();
		save();
	}

	public static void save() {
		instance.sanitize();
		try (Writer w = Files.newBufferedWriter(path())) {
			GSON.toJson(instance, w);
		} catch (IOException e) {
			SimpleESP.LOGGER.warn("Could not save config", e);
		}
	}

	public static void reset() {
		instance = new ModConfig();
		save();
	}

	private void sanitize() {
		if (chest == null) chest = new EspCfg(true, 0xFFAA00, 0.30f);
		if (shulker == null) shulker = new ShulkerCfg();
		if (storage == null) storage = new EspCfg(false, 0x40E0D0, 0.25f);
		if (tracer == null) tracer = new TracerCfg();
		if (chunks == null) chunks = new ChunkCfg();

		maxDistance = clamp(maxDistance, 16f, 256f);
		lineThickness = clamp(lineThickness, 0.005f, 0.2f);
		for (EspCfg c : new EspCfg[]{chest, shulker, storage}) {
			c.fillAlpha = clamp(c.fillAlpha, 0f, 1f);
			c.color &= 0xFFFFFF;
		}
		tracer.width = clamp(tracer.width, 0.2f, 8f);
		tracer.alpha = clamp(tracer.alpha, 0.05f, 1f);
		tracer.color &= 0xFFFFFF;
		chunks.minContainers = Math.max(1, Math.min(chunks.minContainers, 200));
		chunks.minSpawners = Math.max(1, Math.min(chunks.minSpawners, 50));
		chunks.minTrialSpawners = Math.max(1, Math.min(chunks.minTrialSpawners, 50));
		chunks.thickness = clamp(chunks.thickness, 0.02f, 1f);
		chunks.color &= 0xFFFFFF;
	}

	private static float clamp(float v, float lo, float hi) {
		return Math.max(lo, Math.min(hi, v));
	}
}
