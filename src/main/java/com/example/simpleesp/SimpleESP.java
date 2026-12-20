package com.example.simpleesp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.api.ModInitializer;

/** Main entrypoint. Mod này chỉ chạy phía client nên ở đây chỉ có hằng số và log. */
public class SimpleESP implements ModInitializer {
	public static final String MOD_ID = "simpleesp";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("SimpleESP loaded (client-side only).");
	}
}
