package com.example.simpleesp.esp;

import java.util.List;

/** Kết quả quét (bất biến). Render đọc snapshot này mỗi frame. */
public record Snapshot(List<Target> targets, List<ChunkMark> marks) {
	public static final Snapshot EMPTY = new Snapshot(List.of(), List.of());

	public boolean isEmpty() {
		return targets.isEmpty() && marks.isEmpty();
	}
}
