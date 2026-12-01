package codechicken.lib.test.model;

import codechicken.lib.model.modelbase.CCModelBase;
import codechicken.lib.model.modelbase.CCModelRenderer;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.junit.Test;
import org.lwjgl.opengl.GL11;

import static org.junit.Assert.*;

public class ModelBufferTest {
    @Test
    public void appendsBoxesWithoutFinishingCallerBatch() {
        CCModelBase base = new CCModelBase() {};
        CCModelRenderer box = new CCModelRenderer(base).addBox(1, 2, 3, 1, 1, 1);
        CCModelRenderer hidden = new CCModelRenderer(base);
        hidden.isHidden = true;
        BufferBuilder buffer = new BufferBuilder(2048);
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        buffer.pos(7, 8, 9).endVertex();
        box.render(1, buffer);
        CCModelBase.renderModels(1, buffer, null, hidden, box, box);
        assertTrue(buffer.isDrawing);
        assertSame(DefaultVertexFormats.POSITION, buffer.getVertexFormat());
        assertEquals(1 + 3 * 24, buffer.getVertexCount());
        buffer.finishDrawing();
        assertEquals(7, buffer.getByteBuffer().getFloat(0), 0);
        assertEquals(2, buffer.getByteBuffer().getFloat(12), 0);
    }
}
