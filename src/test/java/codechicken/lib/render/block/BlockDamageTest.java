package codechicken.lib.render.block;

import codechicken.lib.render.CCQuad;
import codechicken.lib.render.buffer.BakingVertexBuffer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import org.junit.Test;
import static org.junit.Assert.*;

public class BlockDamageTest {
    private final BlockPos pos = new BlockPos(10, 20, 30);
    private final TextureAtlasSprite source = sprite(0), crack = sprite(8);

    private static TextureAtlasSprite sprite(int x) {
        TextureAtlasSprite sprite = new TextureAtlasSprite("test:s" + x) {};
        sprite.setIconWidth(8);
        sprite.setIconHeight(8);
        sprite.initSprite(16, 16, x, x, false);
        return sprite;
    }

    private class Renderer implements ICCBlockRenderer {
        public boolean renderBlock(IBlockAccess world, BlockPos pos, IBlockState state, BufferBuilder buffer) {
            ((BakingVertexBuffer) buffer).setSprite(source);
            emit(buffer, source);
            return true;
        }
        public void renderBrightness(IBlockState state, float brightness) {}
        public void registerTextures(TextureMap map) {}
    }

    private void emit(BufferBuilder buffer, TextureAtlasSprite sprite) {
        for (int i = 0; i < 4; i++) {
            int x = i == 1 || i == 2 ? 1 : 0, y = i >= 2 ? 1 : 0;
            buffer.pos(pos.getX()+x, pos.getY()+y, pos.getZ()).tex(sprite.getInterpolatedU(4+x*8), sprite.getInterpolatedV(3+y*8)).endVertex();
        }
    }

    private void check(ICCBlockRenderer renderer) {
        var quads = BlockRenderingRegistry.bakeDamage(renderer, null, pos, null, crack, DefaultVertexFormats.POSITION_TEX);
        assertEquals(1, quads.size());
        CCQuad quad = new CCQuad(quads.get(0));
        assertSame(crack, quad.sprite);
        assertEquals(0, quad.vertices[0].vec.x, 0);
        assertEquals(1, quad.vertices[2].vec.y, 0);
        assertEquals(crack.getInterpolatedU(4), quad.vertices[0].uv.u, 1e-6);
        assertEquals(crack.getInterpolatedV(11), quad.vertices[2].uv.v, 1e-6);
    }

    @Test
    public void projectsOrdinaryUvsButLeavesManualDamageUvsAlone() {
        check(new Renderer());
        check(new Renderer() {
            public void handleRenderBlockDamage(IBlockAccess world, BlockPos pos, IBlockState state, TextureAtlasSprite sprite, BufferBuilder buffer) {
                emit(buffer, sprite);
            }
        });
    }

    @Test
    public void failedRendererReleasesItsBatch() {
        assertThrows(IllegalStateException.class, () -> check(new Renderer() {
            public boolean renderBlock(IBlockAccess world, BlockPos pos, IBlockState state, BufferBuilder buffer) {
                throw new IllegalStateException("render failed");
            }
        }));
        check(new Renderer());
    }
}
