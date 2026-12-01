package codechicken.lib.render.buffer;

import codechicken.lib.internal.CCLLog;
import codechicken.lib.texture.TextureUtils;
import codechicken.lib.util.VectorUtils;
import codechicken.lib.util.VertexDataUtils;
import codechicken.lib.vec.Vector3;
import codechicken.lib.vec.uv.UV;
import com.google.common.collect.ImmutableList;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.client.model.pipeline.LightUtil;
import org.apache.logging.log4j.Level;
import org.lwjgl.opengl.GL11;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;

/**
 * Created by covers1624 on 4/10/2016.
 * Creates a List of BakedQuads from a VertexBuffer. That's it really..
 * Independent triangles are baked as (a, b, c, c); all four packed vertices retain their attributes.
 */
public class BakingVertexBuffer extends BufferBuilder {

    private HashMap<Integer, TextureAtlasSprite> spriteMap;
    private record QuadMetadata(int tint, EnumFacing face, boolean diffuse) {}
    private HashMap<Integer, QuadMetadata> quadMetadata;
    private boolean useSprites = true;
    private boolean useDiffuseLighting = true;
    private TextureAtlasSprite damageSprite;
    private boolean remapDamageUV;

    private static ThreadLocal<BakingVertexBuffer> threadBuffers = new ThreadLocal<BakingVertexBuffer>() {
        @Override
        protected BakingVertexBuffer initialValue() {
            return new BakingVertexBuffer(0x200000);
        }
    };

    public static BakingVertexBuffer create() {
        return threadBuffers.get();
    }

    private BakingVertexBuffer(int bufferSizeIn) {
        super(bufferSizeIn);
    }

    @Override
    public void begin(int glMode, VertexFormat format) {
        if (glMode != GL11.GL_QUADS && glMode != GL11.GL_TRIANGLES) {
            throw new IllegalArgumentException("Baking requires GL_QUADS or GL_TRIANGLES, got " + glMode);
        }
        super.begin(glMode, format);
    }

    @Override
    public void reset() {
        spriteMap = new HashMap<>();
        quadMetadata = new HashMap<>();
        useSprites = true;
        useDiffuseLighting = true;
        damageSprite = null;
        remapDamageUV = false;
        super.reset();
    }

    /**
     * Sets the sprite for a specific vertex.
     *
     * @param sprite The sprite to set.
     */
    public BakingVertexBuffer setSprite(TextureAtlasSprite sprite) {
        spriteMap.put(getVertexCount() / verticesPerPrimitive(), sprite);
        return this;
    }

    private int verticesPerPrimitive() {
        return getDrawMode() == GL11.GL_TRIANGLES ? 3 : 4;
    }

    public void setQuadMetadata(int tint, EnumFacing face, boolean diffuse) {
        quadMetadata.put(getVertexCount() / verticesPerPrimitive(), new QuadMetadata(tint, face, diffuse));
    }

    /** Select the damage stage for this batch. Legacy callbacks already emit crack UVs; ordinary geometry needs remapping. */
    public void setDamageSprite(TextureAtlasSprite sprite, boolean remapUV) {
        damageSprite = sprite;
        remapDamageUV = remapUV;
    }

    /**
     * Sets the baker to ignore all sprite calculations and just use the missing icon.
     * This should only be used in cases where you know the quads are not going to be transformed by another mod at any point.
     */
    public BakingVertexBuffer ignoreSprites() {
        useSprites = false;
        return this;
    }

    /**
     * Sets the baker to use any set vertex range sprite, or calculate sprites for a given UV mapping.
     * This is enabled by default.
     */
    public BakingVertexBuffer useSprites() {
        useSprites = true;
        return this;
    }

    /**
     * Disables DiffuseLighting on quads.
     */
    public BakingVertexBuffer dissableDiffuseLighting() {
        useDiffuseLighting = false;
        return this;
    }

    /**
     * Enables DiffuseLighting on quads.
     * This is enabled by default.
     */
    public BakingVertexBuffer enableDiffuseLighting() {
        useDiffuseLighting = true;
        return this;
    }

    /**
     * Bakes the data inside the VertexBuffer to a baked quad.
     *
     * @return The list of quads baked.
     */
    public List<BakedQuad> bake() {
        if (isDrawing) {
            CCLLog.log(Level.WARN, new IllegalStateException("Bake called before finishDrawing!"), "Someone is calling bake before finishDrawing!");
            finishDrawing();
        }
        State state = getVertexState();
        VertexFormat format = state.getVertexFormat();
        if (!format.hasUvOffset(0)) {
            throw new IllegalStateException("Unable to bake format that does not have UV mappings!");
        }
        int[] rawBuffer = state.getRawBuffer();
        int vertices = verticesPerPrimitive();
        if (state.getVertexCount() % vertices != 0) {
            throw new IllegalStateException("Incomplete primitive: " + state.getVertexCount() + " vertices for groups of " + vertices);
        }
        int stride = format.getIntegerSize();

        List<BakedQuad> quads = new LinkedList<>();
        for (int curr = 0, i = 0; curr < rawBuffer.length; curr += vertices * stride, i++) {
            int[] quadData = Arrays.copyOfRange(rawBuffer, curr, curr + 4 * stride);
            if (vertices == 3) {
                System.arraycopy(quadData, 2 * stride, quadData, 3 * stride, stride);
            }
            Vector3 normal = new Vector3();
            if (format.hasNormal()) {
                //Grab first normal.
                float[] normalData = new float[4];
                LightUtil.unpack(quadData, normalData, format, 0, VertexDataUtils.getNormalElement(format));
                normal = Vector3.fromArray(normalData);
            } else {
                //No normal provided in format, so we calculate.
                float[][] posData = new float[4][4];
                for (int v = 0; v < 4; v++) {
                    LightUtil.unpack(quadData, posData[v], format, v, VertexDataUtils.getPositionElement(format));
                }
                normal.set(VectorUtils.calculateNormal(Vector3.fromArray(posData[0]), Vector3.fromArray(posData[1]), Vector3.fromArray(posData[3])));
            }
            TextureAtlasSprite sprite;
            if (damageSprite != null && !remapDamageUV) {
                sprite = damageSprite;
            } else if (useSprites || remapDamageUV) {
                //Attempt to get sprite for vertex.
                if (spriteMap.get(i) != null) {
                    //Use provided sprite for vertex.
                    sprite = spriteMap.get(i);
                } else {
                    //Sprite not found for vertex, so we attempt to calculate the sprite.
                    float[] uvData = new float[4];
                    LightUtil.unpack(quadData, uvData, format, 0, VertexDataUtils.getUVElement(format));
                    UV uv = new UV(uvData[0], uvData[1]);
                    sprite = VertexDataUtils.getSpriteForUV(TextureUtils.getTextureMap(), uv);
                }
                if (remapDamageUV) {
                    int element = VertexDataUtils.getUVElement(format);
                    float[] uv = new float[4];
                    for (int v = 0; v < 4; v++) {
                        LightUtil.unpack(quadData, uv, format, v, element);
                        uv[0] = damageSprite.getInterpolatedU(sprite.getUnInterpolatedU(uv[0]));
                        uv[1] = damageSprite.getInterpolatedV(sprite.getUnInterpolatedV(uv[1]));
                        LightUtil.pack(uv, quadData, format, v, element);
                    }
                    sprite = damageSprite;
                }
            } else {
                sprite = TextureUtils.getMissingSprite();
            }
            //Use normal to calculate facing.
            EnumFacing facing = VectorUtils.calcNormalSide(normal);
            if (facing == null) {
                facing = EnumFacing.UP;
            }
            QuadMetadata meta = quadMetadata.get(i);
            if (meta != null && meta.face != null) facing = meta.face;
            BakedQuad quad = new BakedQuad(quadData, meta == null ? -1 : meta.tint, facing, sprite,
                    useDiffuseLighting && (meta == null || meta.diffuse), format);
            quads.add(quad);
        }
        return ImmutableList.copyOf(quads);
    }
}
