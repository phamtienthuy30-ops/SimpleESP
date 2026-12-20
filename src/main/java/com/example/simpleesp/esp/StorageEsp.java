package com.example.simpleesp.esp;

import com.example.simpleesp.config.ModConfig;

/**
 * StorageESP: gộp Chest + Barrel + Shulker + Hopper + Dispenser dưới một màu.
 * Block đã khớp ChestESP/ShulkerESP (nếu các module đó đang bật) sẽ dùng màu của module đó.
 */
public final class StorageEsp implements BlockEsp {
	@Override
	public boolean isEnabled() {
		return ModConfig.get().storage.enabled;
	}

	@Override
	public Style match(String id) {
		if (!BlockIds.isStorage(id)) return null;
		ModConfig.EspCfg c = ModConfig.get().storage;
		return new Style(c.color, c.fillAlpha, c.outline);
	}
}
