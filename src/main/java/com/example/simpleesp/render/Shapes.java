package com.example.simpleesp.render;

import org.joml.Matrix4fc;

import com.mojang.blaze3d.vertex.BufferBuilder;

/** Hình học thuần (toàn bộ là QUADS, vertex color). Toạ độ tính tương đối với camera. */
public final class Shapes {
	private Shapes() {}

	public static void box(Matrix4fc m, BufferBuilder b,
						   float minX, float minY, float minZ,
						   float maxX, float maxY, float maxZ,
						   float r, float g, float bl, float a) {
		// Front
		b.addVertex(m, minX, minY, maxZ).setColor(r, g, bl, a);
		b.addVertex(m, maxX, minY, maxZ).setColor(r, g, bl, a);
		b.addVertex(m, maxX, maxY, maxZ).setColor(r, g, bl, a);
		b.addVertex(m, minX, maxY, maxZ).setColor(r, g, bl, a);
		// Back
		b.addVertex(m, maxX, minY, minZ).setColor(r, g, bl, a);
		b.addVertex(m, minX, minY, minZ).setColor(r, g, bl, a);
		b.addVertex(m, minX, maxY, minZ).setColor(r, g, bl, a);
		b.addVertex(m, maxX, maxY, minZ).setColor(r, g, bl, a);
		// Left
		b.addVertex(m, minX, minY, minZ).setColor(r, g, bl, a);
		b.addVertex(m, minX, minY, maxZ).setColor(r, g, bl, a);
		b.addVertex(m, minX, maxY, maxZ).setColor(r, g, bl, a);
		b.addVertex(m, minX, maxY, minZ).setColor(r, g, bl, a);
		// Right
		b.addVertex(m, maxX, minY, maxZ).setColor(r, g, bl, a);
		b.addVertex(m, maxX, minY, minZ).setColor(r, g, bl, a);
		b.addVertex(m, maxX, maxY, minZ).setColor(r, g, bl, a);
		b.addVertex(m, maxX, maxY, maxZ).setColor(r, g, bl, a);
		// Top
		b.addVertex(m, minX, maxY, maxZ).setColor(r, g, bl, a);
		b.addVertex(m, maxX, maxY, maxZ).setColor(r, g, bl, a);
		b.addVertex(m, maxX, maxY, minZ).setColor(r, g, bl, a);
		b.addVertex(m, minX, maxY, minZ).setColor(r, g, bl, a);
		// Bottom
		b.addVertex(m, minX, minY, minZ).setColor(r, g, bl, a);
		b.addVertex(m, maxX, minY, minZ).setColor(r, g, bl, a);
		b.addVertex(m, maxX, minY, maxZ).setColor(r, g, bl, a);
		b.addVertex(m, minX, minY, maxZ).setColor(r, g, bl, a);
	}

	/** 12 cạnh của hộp, mỗi cạnh là một hộp mỏng có nửa độ dày t. */
	public static void edges(Matrix4fc m, BufferBuilder b,
							 float x0, float y0, float z0, float x1, float y1, float z1,
							 float t, float r, float g, float bl, float a) {
		float[] xs = {x0, x1}, ys = {y0, y1}, zs = {z0, z1};
		for (float y : ys) for (float z : zs)
			box(m, b, x0 - t, y - t, z - t, x1 + t, y + t, z + t, r, g, bl, a);
		for (float x : xs) for (float z : zs)
			box(m, b, x - t, y0 - t, z - t, x + t, y1 + t, z + t, r, g, bl, a);
		for (float x : xs) for (float y : ys)
			box(m, b, x - t, y - t, z0 - t, x + t, y + t, z1 + t, r, g, bl, a);
	}

	/** Dải mỏng (hai mặt) từ S đến E; (ux,uy,uz) là vector ngang đã chuẩn hoá. */
	public static void ribbon(Matrix4fc m, BufferBuilder b,
							  float sx, float sy, float sz, float ws,
							  float ex, float ey, float ez, float we,
							  float ux, float uy, float uz,
							  float r, float g, float bl, float a) {
		// mặt trước
		b.addVertex(m, sx - ux * ws, sy - uy * ws, sz - uz * ws).setColor(r, g, bl, a);
		b.addVertex(m, sx + ux * ws, sy + uy * ws, sz + uz * ws).setColor(r, g, bl, a);
		b.addVertex(m, ex + ux * we, ey + uy * we, ez + uz * we).setColor(r, g, bl, a);
		b.addVertex(m, ex - ux * we, ey - uy * we, ez - uz * we).setColor(r, g, bl, a);
		// mặt sau
		b.addVertex(m, ex - ux * we, ey - uy * we, ez - uz * we).setColor(r, g, bl, a);
		b.addVertex(m, ex + ux * we, ey + uy * we, ez + uz * we).setColor(r, g, bl, a);
		b.addVertex(m, sx + ux * ws, sy + uy * ws, sz + uz * ws).setColor(r, g, bl, a);
		b.addVertex(m, sx - ux * ws, sy - uy * ws, sz - uz * ws).setColor(r, g, bl, a);
	}
}
