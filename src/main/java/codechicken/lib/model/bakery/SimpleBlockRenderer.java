package codechicken.lib.model.bakery;

import codechicken.lib.model.bakery.generation.ISimpleBlockBakery;
import codechicken.lib.render.CCModel;
import codechicken.lib.render.CCRenderState;
import codechicken.lib.render.buffer.BakingVertexBuffer;
import codechicken.lib.texture.TextureUtils.IIconRegister;
import codechicken.lib.util.VectorUtils;
import codechicken.lib.vec.Cuboid6;
import codechicken.lib.vec.Rotation;
import codechicken.lib.vec.Vector3;
import codechicken.lib.vec.uv.UVTransformation;
import com.google.common.collect.ImmutableList;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.property.IExtendedBlockState;
import org.apache.commons.lang3.tuple.Triple;

import java.util.List;

/**
 * Created by covers1624 on 26/12/2016.
 * Bakes an oriented unit cube. The transform triples select the attachment side (0..5), quarter turn
 * (0..3) and UV operation. Culled geometry is returned by world face; unculled geometry is general only.
 */
public abstract class SimpleBlockRenderer implements ISimpleBlockBakery, IIconRegister {

    private static final CCModel[][] models = new CCModel[6][4];
    private static final int[][][] faceStarts = new int[6][4][6];

    static {
        CCModel model = CCModel.quadModel(24).generateBlock(0, Cuboid6.full);
        for (int s = 0; s < 6; s++) {
            for (int r = 0; r < 4; r++) {
                CCModel m = model.copy().apply(Rotation.sideOrientation(s, r).at(Vector3.center));
                m.computeNormals();
                m.shrinkUVs(0.0005);
                models[s][r] = m;
                for (int start = 0; start < 24; start += 4) {
                    EnumFacing face = VectorUtils.calcNormalSide(m.normals()[start]);
                    faceStarts[s][r][face.getIndex()] = start;
                }
            }
        }
    }

    public abstract Triple<Integer, Integer, UVTransformation> getWorldTransforms(IExtendedBlockState state);

    public abstract Triple<Integer, Integer, UVTransformation> getItemTransforms(ItemStack stack);

    public abstract boolean shouldCull();

    @Override
    public IExtendedBlockState handleState(IExtendedBlockState state, IBlockAccess world, BlockPos pos) {
        return state;
    }

    @Override
    public List<BakedQuad> bakeQuads(EnumFacing face, IExtendedBlockState state) {
        return (face != null) == shouldCull() ? bake(face, getWorldTransforms(state)) : ImmutableList.of();
    }

    @Override
    public List<BakedQuad> bakeItemQuads(EnumFacing face, ItemStack stack) {
        return (face != null) == shouldCull() ? bake(face, getItemTransforms(stack)) : ImmutableList.of();
    }

    private List<BakedQuad> bake(EnumFacing face, Triple<Integer, Integer, UVTransformation> transforms) {
        BakingVertexBuffer buffer = BakingVertexBuffer.create();
        CCRenderState ccrs = CCRenderState.instance();
        ccrs.reset();
        ccrs.startDrawing(0x7, DefaultVertexFormats.ITEM, buffer);
        int side = transforms.getLeft();
        int rotation = transforms.getMiddle();
        int start = face == null ? 0 : faceStarts[side][rotation][face.getIndex()];
        models[side][rotation].render(ccrs, start, face == null ? 24 : start + 4, transforms.getRight());
        buffer.finishDrawing();
        return buffer.bake();
    }
}
