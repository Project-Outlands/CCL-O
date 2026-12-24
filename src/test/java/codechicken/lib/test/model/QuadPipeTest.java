package codechicken.lib.test.model;

import codechicken.lib.colour.ColourRGBA;
import codechicken.lib.render.CCQuad;
import codechicken.lib.render.CCRenderState;
import codechicken.lib.render.buffer.BakingVertexBuffer;
import codechicken.lib.vec.Vector3;
import codechicken.lib.vec.Vertex5;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.EnumFacing;
import org.junit.Test;
import org.lwjgl.opengl.GL11;

import java.util.List;

import static org.junit.Assert.*;

public class QuadPipeTest {
    @Test
    public void lightMapApiStaysSynchronizedWithLegacyField() {
        CCQuad quad = new CCQuad();
        assertFalse(quad.hasLightMap(0));
        assertEquals(0, quad.getLightMap(0));

        quad.setLightMap(0, 0x00E00050);
        assertTrue(quad.hasLightMap(0));
        assertEquals(0x00E00050, quad.getLightMap(0));
        assertEquals(0x00E00050, quad.lightMaps[0].intValue());

        quad.lightMaps[1] = 0x00102030;
        assertTrue(quad.hasLightMap(1));
        assertEquals(0x00102030, quad.getLightMap(1));

        quad.lightMaps[1] = null;
        assertFalse(quad.hasLightMap(1));
        assertEquals(0, quad.getLightMap(1));

        quad.clearLightMap(0);
        assertFalse(quad.hasLightMap(0));
        assertNull(quad.lightMaps[0]);
        assertThrows(IndexOutOfBoundsException.class, () -> quad.getLightMap(4));
    }

    @Test
    public void copyAndQuadulatePreserveLightMaps() {
        CCQuad source = new CCQuad(
                new Vertex5(0, 0, 0, 0, 0),
                new Vertex5(1, 0, 0, 1, 0),
                new Vertex5(0, 1, 0, 0, 1));
        source.setLightMap(0, 0x00010002);
        source.setLightMap(1, 0x00030004);
        source.setLightMap(2, 0x00050006);
        for (int i = 0; i < source.colours.length; i++) {
            source.colours[i] = new ColourRGBA(0xFFFFFFFF);
            source.normals[i] = new Vector3(0, 0, 1);
        }
        source.vertices[3] = source.vertices[2].copy();

        CCQuad copy = source.copy();
        assertEquals(0x00010002, copy.getLightMap(0));
        assertEquals(0x00030004, copy.getLightMap(1));
        assertEquals(0x00050006, copy.getLightMap(2));
        assertFalse(copy.hasLightMap(3));

        source.quadulate();
        assertTrue(source.hasLightMap(3));
        assertEquals(0x00050006, source.getLightMap(3));
    }

    @Test
    public void appendsAndConvertsCclAndForgeQuads() {
        CCRenderState state = CCRenderState.instance();
        state.reset();
        BakingVertexBuffer buffer = BakingVertexBuffer.create();
        TextureAtlasSprite sprite = new TextureAtlasSprite("test:quad") {};
        CCQuad source = new CCQuad(new Vertex5(0,0,0,0,0), new Vertex5(1,0,0,1,0), new Vertex5(0,1,0,0,1));
        source.sprite = sprite;
        source.tintIndex = 7;
        source.face = EnumFacing.SOUTH;
        source.applyDifuseLighting = false;
        source.lightMaps[0] = 0x00E00050;
        state.startDrawing(GL11.GL_QUADS, DefaultVertexFormats.BLOCK, buffer);
        state.pipe(source);
        buffer.finishDrawing();
        BakedQuad packed = buffer.bake().get(0);
        assertEquals(7, packed.getTintIndex());
        assertFalse(packed.shouldApplyDiffuseLighting());
        assertSame(sprite, packed.getSprite());
        assertEquals(EnumFacing.SOUTH, packed.getFace());
        CCQuad decoded = new CCQuad(packed);
        assertEquals(0x00E00050, decoded.lightMaps[0].intValue());
        assertEquals(-1, decoded.colours[0].rgba());

        state.startDrawing(GL11.GL_QUADS, DefaultVertexFormats.ITEM, buffer);
        state.renderQuads(List.of(packed, packed));
        assertTrue(buffer.isDrawing);
        assertEquals(8, buffer.getVertexCount());
        buffer.finishDrawing();
        List<BakedQuad> result = buffer.bake();
        assertEquals(2, result.size());
        for (BakedQuad quad : result) {
            assertEquals(DefaultVertexFormats.ITEM, quad.getFormat());
            assertEquals(7, quad.getTintIndex());
            assertEquals(1, new CCQuad(quad).normals[0].z, 0);
        }
        assertThrows(IllegalStateException.class, () -> state.pipe(source));
    }
}
