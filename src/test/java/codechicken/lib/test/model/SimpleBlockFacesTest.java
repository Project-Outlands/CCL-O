package codechicken.lib.test.model;

import codechicken.lib.model.bakery.SimpleBlockRenderer;
import codechicken.lib.vec.uv.IconTransformation;
import codechicken.lib.vec.uv.UVTransformation;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.property.IExtendedBlockState;
import org.apache.commons.lang3.tuple.Triple;
import org.junit.Test;

import java.util.List;
import static org.junit.Assert.*;

public class SimpleBlockFacesTest {
    private static class Cube extends SimpleBlockRenderer {
        boolean cull;
        int side, turn;
        final UVTransformation texture = new IconTransformation(new TextureAtlasSprite("test:cube") {});
        public boolean shouldCull() { return cull; }
        public Triple<Integer, Integer, UVTransformation> getWorldTransforms(IExtendedBlockState state) { return Triple.of(side, turn, texture); }
        public Triple<Integer, Integer, UVTransformation> getItemTransforms(ItemStack stack) { return Triple.of(side, turn, texture); }
        public void registerIcons(TextureMap map) {}
    }

    @Test
    public void emitsOnlyTheRequestedWorldFaceForEveryOrientation() {
        Cube cube = new Cube();
        cube.cull = true;
        for (cube.side = 0; cube.side < 6; cube.side++) {
            for (cube.turn = 0; cube.turn < 4; cube.turn++) {
                assertTrue(cube.bakeQuads(null, null).isEmpty());
                for (EnumFacing face : EnumFacing.values()) {
                    List<BakedQuad> faces = cube.bakeQuads(face, null);
                    assertEquals(1, faces.size());
                    assertEquals(face, faces.get(0).getFace());
                }
            }
        }
        cube.cull = false;
        cube.side = cube.turn = 0;
        assertEquals(6, cube.bakeItemQuads(null, null).size());
        for (EnumFacing face : EnumFacing.values()) assertTrue(cube.bakeItemQuads(face, null).isEmpty());
    }
}
