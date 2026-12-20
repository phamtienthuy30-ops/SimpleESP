package com.example.simpleesp.esp;

import org.joml.Matrix4fc;

import com.example.simpleesp.config.ModConfig;
import com.example.simpleesp.render.Shapes;
import com.mojang.blaze3d.vertex.BufferBuilder;

import net.minecraft.world.phys.Vec3;

/** Tracer: vẽ tia từ tâm màn hình tới từng container được highlight. */
public final class Tracer {
	public boolean isEnabled() {
		return ModConfig.get().tracer.enabled;
	}

	/**
	 * @param m   ma trận pose của world render
	 * @param look hướng nhìn của người chơi
	 * @param tx,ty,tz tâm mục tiêu, tính tương đối với camera
	 */
	public void draw(BufferBuilder b, Matrix4fc m, Vec3 look, float tx, float ty, float tz, int targetRgb) {
		ModConfig.TracerCfg c = ModConfig.get().tracer;

		float lx = (float) look.x, ly = (float) look.y, lz = (float) look.z;
		// điểm đầu: 1 block phía trước camera (đúng tâm màn hình)
		float sx = lx, sy = ly, sz = lz;

		float dx = tx - sx, dy = ty - sy, dz = tz - sz;
		// vector ngang = dir x look, chuẩn hoá
		float ux = dy * lz - dz * ly;
		float uy = dz * lx - dx * lz;
		float uz = dx * ly - dy * lx;
		float len = (float) Math.sqrt(ux * ux + uy * uy + uz * uz);
		if (len < 1e-4f) return; // mục tiêu nằm đúng giữa tâm màn hình
		ux /= len;
		uy /= len;
		uz /= len;

		float dist = (float) Math.sqrt(tx * tx + ty * ty + tz * tz);
		// độ rộng tỉ lệ với khoảng cách => bề rộng trên màn hình gần như không đổi
		float k = c.width * 0.001f;
		float ws = k * 1.0f;
		float we = k * Math.max(dist, 1f);

		int rgb = c.useTargetColor ? targetRgb : c.color;
		float r = ((rgb >> 16) & 255) / 255f;
		float g = ((rgb >> 8) & 255) / 255f;
		float bl = (rgb & 255) / 255f;

		Shapes.ribbon(m, b, sx, sy, sz, ws, tx, ty, tz, we, ux, uy, uz, r, g, bl, c.alpha);
	}
}
