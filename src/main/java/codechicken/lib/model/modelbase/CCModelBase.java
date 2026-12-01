package codechicken.lib.model.modelbase;

import codechicken.lib.render.CCModel;
import codechicken.lib.render.CCRenderState;
import codechicken.lib.vec.uv.IconTransformation;
import codechicken.lib.vec.uv.UV;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.WorldVertexBufferUploader;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Created by covers1624 on 8/24/2016.
 * A buffered model hierarchy. Use {@link VanillaModelAdapter} to snapshot a vanilla model and synchronize poses.
 */
public abstract class CCModelBase {

    public float swingProgress;
    public boolean isRiding;
    public boolean isChild = true;
    public List<CCModelRenderer> boxList = Lists.newArrayList();
    private final Map<String, UV> modelTextureMap = Maps.newHashMap();
    public int textureWidth = 64;
    public int textureHeight = 32;

    /** Detached geometry and pose snapshot, not a clone of a subclass's animation logic. */
    public CCModelBase copy() {
        CCModelBase result = new CCModelBase() {};
        result.setModelAttributes(this);
        result.textureWidth = textureWidth;
        result.textureHeight = textureHeight;
        modelTextureMap.forEach((name, uv) -> result.modelTextureMap.put(name, uv.copy()));
        Map<CCModelRenderer, CCModelRenderer> copied = new java.util.IdentityHashMap<>();
        for (CCModelRenderer part : boxList) part.copyTo(result, copied);
        return result;
    }

    public CCModelRenderer getRandomModelBox(Random rand) {
        return this.boxList.get(rand.nextInt(this.boxList.size()));
    }

    protected void setTextureOffset(String partName, int x, int y) {
        this.modelTextureMap.put(partName, new UV(x, y));
    }

    public UV getTextureOffset(String partName) {
        return this.modelTextureMap.get(partName);
    }

    public static void copyModelAngles(CCModelRenderer source, CCModelRenderer dest) {
        dest.rotateAngleX = source.rotateAngleX;
        dest.rotateAngleY = source.rotateAngleY;
        dest.rotateAngleZ = source.rotateAngleZ;
        dest.rotationPointX = source.rotationPointX;
        dest.rotationPointY = source.rotationPointY;
        dest.rotationPointZ = source.rotationPointZ;
    }

    public void setModelAttributes(CCModelBase model) {
        this.swingProgress = model.swingProgress;
        this.isRiding = model.isRiding;
        this.isChild = model.isChild;
    }

    public static void renderModels(float scale, BufferBuilder buffer, TextureAtlasSprite sprite, CCModelRenderer... modelRenders) {
        CCRenderState state = CCRenderState.instance();
        boolean started = false;
        IconTransformation uv = sprite == null ? null : new IconTransformation(sprite);
        for (CCModelRenderer modelRenderer : modelRenders) {
            CCModel model = modelRenderer.bake(scale);
            if (model.verts.length == 0) continue;
            if (!buffer.isDrawing) {
                state.startDrawing(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_NORMAL, buffer);
                started = true;
            } else {
                state.bind(buffer);
            }
            if (uv == null) model.render(state);
            else model.render(state, uv);
        }
        if (started) {
            buffer.finishDrawing();
            new WorldVertexBufferUploader().draw(buffer);
        }
    }
}
