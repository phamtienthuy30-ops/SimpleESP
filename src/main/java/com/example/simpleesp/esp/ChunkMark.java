package com.example.simpleesp.esp;

/** Một chunk bị đánh dấu nghi ngờ. minX/minZ là góc block thấp nhất của chunk. */
public record ChunkMark(int minX, int minZ, int minY, int maxY, int rgb) {}
