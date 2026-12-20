package com.example.simpleesp.esp;

import java.util.ArrayList;
import java.util.List;

import com.example.simpleesp.SimpleESP;
import com.example.simpleesp.config.ModConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

/**
 * Quét block entity trong các chunk đã load, mỗi vài tick một lần (không phải mỗi frame)
 * rồi lưu vào một Snapshot bất biến. Nhờ vậy render rất nhẹ.
 */
public final class EspScanner {
	private static final int INTERVAL_TICKS = 5;

	private final List<BlockEsp> blockModules;
	private final SuspiciousChunkFinder chunkFinder;

	private volatile Snapshot snapshot = Snapshot.EMPTY;
	private int counter;
	private boolean errorLogged;

	public EspScanner(List<BlockEsp> blockModules, SuspiciousChunkFinder chunkFinder) {
		this.blockModules = blockModules;
		this.chunkFinder = chunkFinder;
	}

	public Snapshot snapshot() {
		return snapshot;
	}

	public void tick(Minecraft mc) {
		ModConfig cfg = ModConfig.get();
		if (!cfg.enabled || mc.level == null || mc.player == null) {
			snapshot = Snapshot.EMPTY;
			return;
		}
		if (counter++ % INTERVAL_TICKS != 0) return;

		try {
			snapshot = scan(mc, cfg);
		} catch (RuntimeException e) {
			if (!errorLogged) {
				errorLogged = true;
				SimpleESP.LOGGER.warn("ESP scan failed (further errors suppressed)", e);
			}
		}
	}

	private Snapshot scan(Minecraft mc, ModConfig cfg) {
		ClientLevel level = mc.level;
		Vec3 pp = mc.player.position();
		double maxSq = (double) cfg.maxDistance * cfg.maxDistance;

		int radius = Math.min(mc.options.renderDistance().get(), (int) Math.ceil(cfg.maxDistance / 16.0) + 1);
		int pcx = mc.player.blockPosition().getX() >> 4;
		int pcz = mc.player.blockPosition().getZ() >> 4;
		boolean chunkOn = chunkFinder.isEnabled();

		List<Target> targets = new ArrayList<>();
		List<ChunkMark> marks = new ArrayList<>();

		for (int cx = pcx - radius; cx <= pcx + radius; cx++) {
			for (int cz = pcz - radius; cz <= pcz + radius; cz++) {
				LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
				if (chunk == null) continue;

				SuspiciousChunkFinder.Tally tally = chunkOn ? new SuspiciousChunkFinder.Tally() : null;

				// copy ra list để tránh ConcurrentModificationException
				for (BlockEntity be : new ArrayList<>(chunk.getBlockEntities().values())) {
					BlockPos p = be.getBlockPos();
					String id = BuiltInRegistries.BLOCK.getKey(be.getBlockState().getBlock()).getPath();

					if (tally != null) tally.add(id, p.getY());

					double dx = p.getX() + 0.5 - pp.x;
					double dy = p.getY() + 0.5 - pp.y;
					double dz = p.getZ() + 0.5 - pp.z;
					if (dx * dx + dy * dy + dz * dz > maxSq) continue;

					for (BlockEsp module : blockModules) {
						if (!module.isEnabled()) continue;
						Style style = module.match(id);
						if (style != null) {
							targets.add(new Target(p.getX(), p.getY(), p.getZ(), style));
							break; // module đứng trước thắng
						}
					}
				}

				if (tally != null) {
					ChunkMark mark = chunkFinder.evaluate(cx, cz, tally);
					if (mark != null) marks.add(mark);
				}
			}
		}
		return new Snapshot(List.copyOf(targets), List.copyOf(marks));
	}
}
