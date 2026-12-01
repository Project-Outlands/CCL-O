package codechicken.lib.test.model;

import codechicken.lib.render.buffer.BakingVertexBuffer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.junit.Test;
import org.lwjgl.opengl.GL11;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class BakingVertexBufferTest {
    private static final TextureAtlasSprite FIRST = new TextureAtlasSprite("test:first") {};
    private static final TextureAtlasSprite SECOND = new TextureAtlasSprite("test:second") {};

    private static void vertex(BakingVertexBuffer buffer, int n) {
        buffer.pos(n, n % 2, 0).tex(n / 8f, n / 16f).endVertex();
    }

    @Test
    public void quadulatesEachTriangleWithItsOwnSpriteAndAllAttributes() {
        BakingVertexBuffer buffer = BakingVertexBuffer.create();
        buffer.begin(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION_TEX);
        for (int n = 0; n < 6; n++) {
            buffer.setSprite(n < 3 ? FIRST : SECOND);
            vertex(buffer, n);
        }
        buffer.finishDrawing();
        int[] source = buffer.getVertexState().getRawBuffer();
        List<BakedQuad> quads = buffer.bake();
        int stride = DefaultVertexFormats.POSITION_TEX.getIntegerSize();
        assertEquals(2, quads.size());
        for (int i = 0; i < 2; i++) {
            int[] packed = quads.get(i).getVertexData();
            assertEquals(4 * stride, packed.length);
            assertArrayEquals(Arrays.copyOfRange(source, 3*i*stride, 3*(i+1)*stride), Arrays.copyOf(packed, 3*stride));
            assertArrayEquals(Arrays.copyOfRange(packed, 2*stride, 3*stride), Arrays.copyOfRange(packed, 3*stride, 4*stride));
            assertSame(i == 0 ? FIRST : SECOND, quads.get(i).getSprite());
        }
    }

    @Test
    public void leavesCompleteQuadsUnchangedAndRejectsTruncatedPrimitives() {
        BakingVertexBuffer buffer = BakingVertexBuffer.create();
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX);
        buffer.setSprite(FIRST);
        for (int i = 0; i < 4; i++) vertex(buffer, i);
        buffer.finishDrawing();
        assertArrayEquals(buffer.getVertexState().getRawBuffer(), buffer.bake().get(0).getVertexData());
        for (int mode : new int[]{GL11.GL_TRIANGLES, GL11.GL_QUADS}) {
            buffer.begin(mode, DefaultVertexFormats.POSITION_TEX);
            vertex(buffer, 0);
            buffer.finishDrawing();
            assertThrows(IllegalStateException.class, buffer::bake);
        }
    }
}
