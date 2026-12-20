package com.example.simpleesp.render;

import org.joml.Matrix4fc;

import com.example.simpleesp.SimpleESP;
import com.example.simpleesp.config.ModConfig;
import com.example.simpleesp.esp.ChunkMark;
import com.example.simpleesp.esp.EspScanner;
import com.example.simpleesp.esp.Snapshot;
import com.example.simpleesp.esp.Style;
import com.example.simpleesp.esp.Target;
import com.example.simpleesp.esp.Tracer;
import com.mojang.blaze3d.vertex.BufferBuilder;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;

/** Được gọi từ WorldRenderEvents.BEFORE_TRANSLUCENT mỗi frame. */
public final class EspRenderHook {
	private static final float EPS = 0.004f;

	private final EspScanner scanner;
	private final EspRenderer renderer;
	private final Tracer tracer;
	private boolean errorLogged;

	public EspRenderHook(EspScanner scanner, EspRenderer renderer, Tracer tracer) {
		this.scanner = scanner;
		this.renderer = renderer;
		this.tracer = tracer;
	}

	public void onWorldRender(WorldRenderContext context) {
		ModConfig cfg = ModConfig.get();
		if (!cfg.enabled) return;

		Snapshot snap = scanner.snapshot();
		if (snap.isEmpty()) return;

		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) return;

		try {
			Vec3 cam = context.worldState().cameraRenderState.pos;
			Matrix4fc m = context.matrices().last().pose();
			Vec3 look = mc.player.getViewVector(1.0F);
			boolean tracers = tracer.isEnabled();

			for (Target t : snap.targets()) {
				BufferBuilder b = renderer.buf();
				Style st = t.style();
				float r = ((st.rgb() >> 16) & 255) / 255f;
				float g = ((st.rgb() >> 8) & 255) / 255f;
				float bl = (st.rgb() & 255) / 255f;

				float x0 = (float) (t.x() - cam.x) - EPS;
				float y0 = (float) (t.y() - cam.y) - EPS;
				float z0 = (float) (t.z() - cam.z) - EPS;
				float x1 = x0 + 1f + 2 * EPS;
				float y1 = y0 + 1f + 2 * EPS;
				float z1 = z0 + 1f + 2 * EPS;

				if (st.fillAlpha() > 0.001f) {
					Shapes.box(m, b, x0, y0, z0, x1, y1, z1, r, g, bl, st.fillAlpha());
				}
				if (st.outline()) {
					Shapes.edges(m, b, x0, y0, z0, x1, y1, z1, cfg.lineThickness, r, g, bl, 1f);
				}
				if (tracers) {
					tracer.draw(b, m, look, (x0 + x1) / 2, (y0 + y1) / 2, (z0 + z1) / 2, st.rgb());
				}
			}

			for (ChunkMark c : snap.marks()) {
				BufferBuilder b = renderer.buf();
				float r = ((c.rgb() >> 16) & 255) / 255f;
				float g = ((c.rgb() >> 8) & 255) / 255f;
				float bl = (c.rgb() & 255) / 255f;

				float x0 = (float) (c.minX() - cam.x);
				float z0 = (float) (c.minZ() - cam.z);
				float y0 = (float) (c.minY() - cam.y);
				float y1 = (float) (c.maxY() + 1 - cam.y);
				Shapes.edges(m, b, x0, y0, z0, x0 + 16f, y1, z0 + 16f,
						cfg.chunks.thickness, r, g, bl, 0.9f);
			}

			renderer.flush(mc);
		} catch (Throwable t) {
			renderer.discard();
			if (!errorLogged) {
				errorLogged = true;
				SimpleESP.LOGGER.warn("ESP render failed (further errors suppressed)", t);
			}
		}
	}
}
