package com.example.simpleesp.esp;

import com.example.simpleesp.config.ModConfig;

/**
 * Suspicious Chunk Finder: đánh dấu chunk có số lượng container / spawner / trial spawner
 * vượt ngưỡng (chỉnh được trong menu).
 */
public final class SuspiciousChunkFinder {
	public boolean isEnabled() {
		return ModConfig.get().chunks.enabled;
	}

	/** Bộ đếm cho một chunk trong một lần quét. */
	public static final class Tally {
		int containers, spawners, trialSpawners;
		int minY = Integer.MAX_VALUE, maxY = Integer.MIN_VALUE;

		public void add(String id, int y) {
			boolean storage = BlockIds.isStorage(id);
			boolean spawner = BlockIds.isSpawner(id);
			boolean trial = BlockIds.isTrialSpawner(id);
			if (!storage && !spawner && !trial) return;

			if (storage) containers++;
			if (spawner) spawners++;
			if (trial) trialSpawners++;
			minY = Math.min(minY, y);
			maxY = Math.max(maxY, y);
		}
	}

	/** @return ChunkMark nếu chunk vượt ngưỡng, ngược lại null. */
	public ChunkMark evaluate(int chunkX, int chunkZ, Tally t) {
		ModConfig.ChunkCfg c = ModConfig.get().chunks;
		boolean suspicious = t.containers >= c.minContainers
				|| t.spawners >= c.minSpawners
				|| t.trialSpawners >= c.minTrialSpawners;
		if (!suspicious) return null;
		return new ChunkMark(chunkX << 4, chunkZ << 4, t.minY - 2, t.maxY + 3, c.color);
	}
}
