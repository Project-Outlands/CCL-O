package codechicken.lib.test.model;

import codechicken.lib.render.BlockRenderer;
import codechicken.lib.render.CCRenderState;
import codechicken.lib.render.pipeline.IVertexOperation;
import codechicken.lib.vec.Cuboid6;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.junit.Test;
import org.lwjgl.opengl.GL11;

import static org.junit.Assert.*;

public class UnlitBlockTest {
    @Test
    public void fixedLightSkipsLightingOperationsAndRestoresTheLitPipeline() {
        CCRenderState state = CCRenderState.instance();
        state.reset();
        BufferBuilder buffer = new BufferBuilder(2048);
        state.startDrawing(GL11.GL_QUADS, DefaultVertexFormats.BLOCK, buffer);
        state.setModel(BlockRenderer.fullBlocks.get());
        int lit = 0x00500090;
        int fixed = 0x00C000F0;
        int[] calls = {0};
        state.setPipeline(new IVertexOperation() {
            private final int id = CCRenderState.registerOperation();
            public int operationID() { return id; }
            public boolean load(CCRenderState state) { return state.computeLighting; }
            public void operate(CCRenderState state) { calls[0]++; state.brightness = lit; }
        });
        int oneFace = 0x3e;
        state.brightness = 1234;
        BlockRenderer.renderFullBlockUnlit(state, oneFace, fixed);
        BlockRenderer.renderCuboidUnlit(state, Cuboid6.full, oneFace, fixed);
        assertTrue(state.computeLighting);
        assertEquals(1234, state.brightness);
        assertEquals(0, calls[0]);
        BlockRenderer.renderCuboid(state, Cuboid6.full, oneFace);
        assertEquals(4, calls[0]);
        buffer.finishDrawing();
        assertEquals(12, buffer.getVertexCount());
        for (int i = 0; i < 12; i++) {
            int pos = i * DefaultVertexFormats.BLOCK.getSize() + DefaultVertexFormats.BLOCK.getUvOffsetById(1);
            assertEquals(i < 8 ? fixed : lit, buffer.getByteBuffer().getInt(pos));
        }
        state.reset();
    }
}
