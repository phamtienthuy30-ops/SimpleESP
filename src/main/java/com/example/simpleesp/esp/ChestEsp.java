package com.example.simpleesp.esp;

import com.example.simpleesp.config.ModConfig;

/** ChestESP: Chest, Trapped Chest, Barrel, Ender Chest. */
public final class ChestEsp implements BlockEsp {
	@Override
	public boolean isEnabled() {
		return ModConfig.get().chest.enabled;
	}

	@Override
	public Style match(String id) {
		if (!BlockIds.isChestLike(id)) return null;
		ModConfig.EspCfg c = ModConfig.get().chest;
		return new Style(c.color, c.fillAlpha, c.outline);
	}
}
