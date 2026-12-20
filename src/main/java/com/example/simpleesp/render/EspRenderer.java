package com.example.simpleesp.render;

import java.util.OptionalDouble;
import java.util.OptionalInt;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.system.MemoryUtil;

import com.example.simpleesp.SimpleESP;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MappableRingBuffer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

/**
 * Gom mọi hình học vào một buffer và vẽ bằng một pipeline không depth test (xuyên tường).
 * Cấu trúc theo ví dụ "Rendering in the World" của Fabric Docs cho 1.21.11.
 */
public final class EspRenderer implements AutoCloseable {
	private static final RenderPipeline PIPELINE = RenderPipelines.register(
			RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
					.withLocation(Identifier.fromNamespaceAndPath(SimpleESP.MOD_ID, "pipeline/esp_filled_through_walls"))
					.withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
					.build());

	private static final Vector4f COLOR_MODULATOR = new Vector4f(1f, 1f, 1f, 1f);
	private static final Vector3f MODEL_OFFSET = new Vector3f();
	private static final Matrix4f TEXTURE_MATRIX = new Matrix4f();

	private final ByteBufferBuilder allocator = new ByteBufferBuilder(RenderType.SMALL_BUFFER_SIZE);
	private BufferBuilder buffer;
	private MappableRingBuffer vertexBuffer;

	/** Lấy buffer để ghi vertex (tạo lười để tránh buffer rỗng). */
	public BufferBuilder buf() {
		if (buffer == null) {
			buffer = new BufferBuilder(allocator, PIPELINE.getVertexFormatMode(), PIPELINE.getVertexFormat());
		}
		return buffer;
	}

	/** Vẽ những gì đã ghi (nếu có). */
	public void flush(Minecraft mc) {
		if (buffer == null) return;

		MeshData built = buffer.buildOrThrow();
		MeshData.DrawState drawState = built.drawState();
		VertexFormat format = drawState.format();

		GpuBuffer vertices = upload(drawState, format, built);
		draw(mc, built, drawState, vertices);

		vertexBuffer.rotate();
		buffer = null;
	}

	/** Bỏ dữ liệu đang ghi dở (dùng khi có lỗi giữa chừng). */
	public void discard() {
		if (buffer == null) return;
		try {
			MeshData md = buffer.build();
			if (md != null) md.close();
		} catch (RuntimeException ignored) {
			// bỏ qua
		}
		buffer = null;
	}

	private GpuBuffer upload(MeshData.DrawState drawState, VertexFormat format, MeshData built) {
		int size = drawState.vertexCount() * format.getVertexSize();

		if (vertexBuffer == null || vertexBuffer.size() < size) {
			if (vertexBuffer != null) vertexBuffer.close();
			vertexBuffer = new MappableRingBuffer(
					() -> SimpleESP.MOD_ID + " vertex buffer",
					GpuBuffer.USAGE_VERTEX | GpuBuffer.USAGE_MAP_WRITE,
					size);
		}

		CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
		try (GpuBuffer.MappedView view = encoder.mapBuffer(
				vertexBuffer.currentBuffer().slice(0, built.vertexBuffer().remaining()), false, true)) {
			MemoryUtil.memCopy(built.vertexBuffer(), view.data());
		}
		return vertexBuffer.currentBuffer();
	}

	private void draw(Minecraft mc, MeshData built, MeshData.DrawState drawState, GpuBuffer vertices) {
		GpuBuffer indices;
		VertexFormat.IndexType indexType;

		if (PIPELINE.getVertexFormatMode() == VertexFormat.Mode.QUADS) {
			built.sortQuads(allocator, RenderSystem.getProjectionType().vertexSorting());
			indices = PIPELINE.getVertexFormat().uploadImmediateIndexBuffer(built.indexBuffer());
			indexType = built.drawState().indexType();
		} else {
			RenderSystem.AutoStorageIndexBuffer shape =
					RenderSystem.getSequentialBuffer(PIPELINE.getVertexFormatMode());
			indices = shape.getBuffer(drawState.indexCount());
			indexType = shape.type();
		}

		GpuBufferSlice transforms = RenderSystem.getDynamicUniforms()
				.writeTransform(RenderSystem.getModelViewMatrix(), COLOR_MODULATOR, MODEL_OFFSET, TEXTURE_MATRIX);

		try (RenderPass pass = RenderSystem.getDevice()
				.createCommandEncoder()
				.createRenderPass(
						() -> SimpleESP.MOD_ID + " render pass",
						mc.getMainRenderTarget().getColorTextureView(),
						OptionalInt.empty(),
						mc.getMainRenderTarget().getDepthTextureView(),
						OptionalDouble.empty())) {
			pass.setPipeline(PIPELINE);
			RenderSystem.bindDefaultUniforms(pass);
			pass.setUniform("DynamicTransforms", transforms);
			pass.setVertexBuffer(0, vertices);
			pass.setIndexBuffer(indices, indexType);
			pass.drawIndexed(0, 0, drawState.indexCount(), 1);
		}

		built.close();
	}

	@Override
	public void close() {
		allocator.close();
		if (vertexBuffer != null) {
			vertexBuffer.close();
			vertexBuffer = null;
		}
	}
}
