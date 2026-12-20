package com.example.simpleesp.esp;

import java.util.Map;

import com.example.simpleesp.config.ModConfig;

/** ShulkerESP: toàn bộ shulker box (16 màu nhuộm + 1 chưa nhuộm = 17). */
public final class ShulkerEsp implements BlockEsp {
	private static final String SUFFIX = "_shulker_box";

	private static final Map<String, Integer> DYE_RGB = Map.ofEntries(
			Map.entry("white", 0xF9FFFE),
			Map.entry("orange", 0xF9801D),
			Map.entry("magenta", 0xC74EBD),
			Map.entry("light_blue", 0x3AB3DA),
			Map.entry("yellow", 0xFED83D),
			Map.entry("lime", 0x80C71F),
			Map.entry("pink", 0xF38BAA),
			Map.entry("gray", 0x474F52),
			Map.entry("light_gray", 0x9D9D97),
			Map.entry("cyan", 0x169C9C),
			Map.entry("purple", 0x8932B8),
			Map.entry("blue", 0x3C44AA),
			Map.entry("brown", 0x835432),
			Map.entry("green", 0x5E7C16),
			Map.entry("red", 0xB02E26),
			Map.entry("black", 0x1D1D21));

	@Override
	public boolean isEnabled() {
		return ModConfig.get().shulker.enabled;
	}

	@Override
	public Style match(String id) {
		if (!BlockIds.isShulker(id)) return null;
		ModConfig.ShulkerCfg c = ModConfig.get().shulker;

		int rgb = c.color; // shulker chưa nhuộm (id = "shulker_box") hoặc tắt dye colors
		if (c.useDyeColors && id.endsWith(SUFFIX)) {
			Integer dye = DYE_RGB.get(id.substring(0, id.length() - SUFFIX.length()));
			if (dye != null) rgb = dye;
		}
		return new Style(rgb, c.fillAlpha, c.outline);
	}
}
