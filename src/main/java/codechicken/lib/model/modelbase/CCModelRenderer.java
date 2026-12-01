package codechicken.lib.model.modelbase;

import codechicken.lib.render.CCModel;
import codechicken.lib.vec.*;
import codechicken.lib.vec.uv.UV;
import com.google.common.collect.Lists;
import net.minecraft.client.renderer.BufferBuilder;

import java.util.LinkedList;
import java.util.List;

/**
 * Created by covers1624 on 8/24/2016.
 * A ModelRenderer that is compatible with FastTESR's.
 */
public class CCModelRenderer {

    public float textureWidth;
    public float textureHeight;
    private int textureOffsetX;
    private int textureOffsetY;
    public float rotationPointX;
    public float rotationPointY;
    public float rotationPointZ;
    public float rotateAngleX;
    public float rotateAngleY;
    public float rotateAngleZ;
    public boolean mirror;
    public boolean showModel;
    public boolean isHidden;

    private CCModel compiledModel;
    public boolean compiled;
    private float compiledScale;

    public List<CCModelBox> cubeList;
    public List<CCModelRenderer> childModels;
    public final String boxName;
    private final CCModelBase baseModel;
    public float offsetX;
    public float offsetY;
    public float offsetZ;

    public CCModelRenderer(CCModelBase model, String boxNameIn) {
        this.textureWidth = 64.0F;
        this.textureHeight = 32.0F;
        this.showModel = true;
        this.cubeList = Lists.newArrayList();
        this.baseModel = model;
        model.boxList.add(this);
        this.boxName = boxNameIn;
        this.setTextureSize(model.textureWidth, model.textureHeight);
    }

    public CCModelRenderer(CCModelBase model) {
        this(model, null);
    }

    public CCModelRenderer(CCModelBase model, int texOffX, int texOffY) {
        this(model);
        this.setTextureOffset(texOffX, texOffY);
    }

    public void addChild(CCModelRenderer renderer) {
        if (this.childModels == null) {
            this.childModels = Lists.newArrayList();
        }

        this.childModels.add(renderer);
    }

    public CCModelRenderer copyTo(CCModelBase target) {
        return copyTo(target, new java.util.IdentityHashMap<>());
    }

    CCModelRenderer copyTo(CCModelBase target, java.util.Map<CCModelRenderer, CCModelRenderer> copied) {
        if (copied.containsKey(this)) return copied.get(this);
        CCModelRenderer part = new CCModelRenderer(target, boxName);
        copied.put(this, part);
        CCModelBase.copyModelAngles(this, part);
        part.offsetX = offsetX; part.offsetY = offsetY; part.offsetZ = offsetZ;
        part.textureWidth = textureWidth; part.textureHeight = textureHeight;
        part.setTextureOffset(textureOffsetX, textureOffsetY);
        part.mirror = mirror; part.isHidden = isHidden; part.showModel = showModel;
        for (CCModelBox box : cubeList) part.cubeList.add(new CCModelBox(box));
        if (childModels != null) for (CCModelRenderer child : childModels) part.addChild(child.copyTo(target, copied));
        return part;
    }

    public CCModelRenderer setTextureOffset(int x, int y) {
        this.textureOffsetX = x;
        this.textureOffsetY = y;
        return this;
    }

    public CCModelRenderer addBox(String partName, float offX, float offY, float offZ, int width, int height, int depth) {
        partName = this.boxName + "." + partName;
        UV textureOffset = this.baseModel.getTextureOffset(partName);
        this.setTextureOffset((int) textureOffset.u, (int) textureOffset.v);
        this.cubeList.add((new CCModelBox(this, this.textureOffsetX, this.textureOffsetY, offX, offY, offZ, width, height, depth, 0.0F)).setBoxName(partName));
        return this;
    }

    public CCModelRenderer addBox(float offX, float offY, float offZ, int width, int height, int depth) {
        this.cubeList.add(new CCModelBox(this, this.textureOffsetX, this.textureOffsetY, offX, offY, offZ, width, height, depth, 0.0F));
        return this;
    }

    public CCModelRenderer addBox(float offX, float offY, float offZ, int width, int height, int depth, boolean mirrored) {
        this.cubeList.add(new CCModelBox(this, this.textureOffsetX, this.textureOffsetY, offX, offY, offZ, width, height, depth, 0.0F, mirrored));
        return this;
    }

    public void addBox(float offX, float offY, float offZ, int width, int height, int depth, float scaleFactor) {
        this.cubeList.add(new CCModelBox(this, this.textureOffsetX, this.textureOffsetY, offX, offY, offZ, width, height, depth, scaleFactor));
    }

    public void setRotationPoint(float rotationPointXIn, float rotationPointYIn, float rotationPointZIn) {
        this.rotationPointX = rotationPointXIn;
        this.rotationPointY = rotationPointYIn;
        this.rotationPointZ = rotationPointZIn;
    }

    public void render(float scale, BufferBuilder buffer) {
        CCModelBase.renderModels(scale, buffer, null, this);
    }

    public CCModel bake(float scale) {
        if (isHidden || !showModel) return CCModel.quadModel(0);
        if (!compiled || scale != compiledScale) {
            List<CCModel> boxes = new LinkedList<>();
            for (CCModelBox box : cubeList) boxes.add(box.toModel());
            compiledModel = boxes.isEmpty() ? CCModel.quadModel(0) : CCModel.combine(boxes).apply(new Scale(scale));
            compiledScale = scale;
            compiled = true;
        }
        List<CCModel> elements = new LinkedList<>();
        if (compiledModel.verts.length != 0) elements.add(compiledModel);
        if (childModels != null) for (CCModelRenderer child : childModels) {
            CCModel model = child.bake(scale);
            if (model.verts.length != 0) elements.add(model);
        }
        if (elements.isEmpty()) return CCModel.quadModel(0);
        Matrix4 pose = new Matrix4().translate(offsetX + rotationPointX * scale, offsetY + rotationPointY * scale,
                offsetZ + rotationPointZ * scale);
        if (rotateAngleZ != 0) pose.rotate(rotateAngleZ, new Vector3(0, 0, 1));
        if (rotateAngleY != 0) pose.rotate(rotateAngleY, new Vector3(0, 1, 0));
        if (rotateAngleX != 0) pose.rotate(rotateAngleX, new Vector3(1, 0, 0));
        return CCModel.combine(elements).apply(pose);
    }

    public CCModelRenderer setTextureSize(int textureWidthIn, int textureHeightIn) {
        this.textureWidth = (float) textureWidthIn;
        this.textureHeight = (float) textureHeightIn;
        return this;
    }
}
