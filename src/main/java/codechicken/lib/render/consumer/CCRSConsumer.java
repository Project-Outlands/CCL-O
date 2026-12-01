package codechicken.lib.render.consumer;

import codechicken.lib.colour.Colour;
import codechicken.lib.render.CCRenderState;
import codechicken.lib.render.buffer.BakingVertexBuffer;
import codechicken.lib.vec.Vector3;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.client.renderer.vertex.VertexFormatElement;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.client.model.pipeline.IVertexConsumer;

/**
 * Adapts one Forge quad producer to a bound render state's output format. Keep the per-quad metadata and
 * optional positional offset on this adapter, not on the thread's general-purpose render state.
 */
public class CCRSConsumer implements IVertexConsumer {

    private final CCRenderState ccrs;
    private Vector3 offset = Vector3.zero;
    private EnumFacing face;
    private int tint = -1;
    private boolean diffuse = true;

    public CCRSConsumer(CCRenderState ccrs) {
        this.ccrs = ccrs;
    }

    @Override
    public VertexFormat getVertexFormat() {
        return ccrs.getVertexFormat();
    }

    @Override
    public void setTexture(TextureAtlasSprite texture) {
        ccrs.sprite = texture;
    }

    @Override
    public void put(int e, float... data) {
        VertexFormat format = getVertexFormat();

        VertexFormatElement fmte = format.getElement(e);
        switch (fmte.getUsage()) {
            case POSITION:
                if (data.length == 0) throw new IllegalArgumentException("Missing quad position");
                ccrs.vert.vec.set(data).add(offset);
                break;
            case UV:
                if (fmte.getIndex() == 0) {
                    ccrs.vert.uv.set(data.length == 0 ? 0 : data[0], data.length == 0 ? 0 : data[1]);
                } else {
                    ccrs.brightness = data.length == 0 ? 0 : Math.round(data[1] * 32767) << 16 | (Math.round(data[0] * 32767) & 0xFFFF);
                }
                break;
            case COLOR:
                ccrs.colour = data.length == 0 ? -1 : Colour.packRGBA(data);
                break;
            case NORMAL:
                if (data.length != 0) ccrs.normal.set(data);
                else if (face != null) ccrs.normal.set(face.getXOffset(), face.getYOffset(), face.getZOffset());
                else ccrs.normal.set(0, 0, 0);
                break;
            case PADDING:
                break;
            default:
                throw new UnsupportedOperationException("Generic vertex format element");
        }
        if (e == format.getElementCount() - 1) {
            if (ccrs.r instanceof BakingVertexBuffer baker && baker.getVertexCount() % 4 == 0) {
                baker.setQuadMetadata(tint, face, diffuse);
            }
            ccrs.writeVert();
        }
    }

    public void setOffset(Vector3 offset) {
        this.offset = offset;
    }

    public void setOffset(BlockPos offset) {
        this.offset = Vector3.fromBlockPos(offset);
    }

    @Override
    public void setQuadTint(int tint) {
        this.tint = tint;
    }

    @Override
    public void setQuadOrientation(EnumFacing orientation) {
        face = orientation;
    }

    @Override
    public void setApplyDiffuseLighting(boolean diffuse) {
        this.diffuse = diffuse;
    }
}
