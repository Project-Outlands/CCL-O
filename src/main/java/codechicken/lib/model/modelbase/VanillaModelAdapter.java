package codechicken.lib.model.modelbase;

import net.minecraft.client.model.*;
import java.util.*;
import java.util.function.Consumer;

/** Snapshot the source hierarchy once. Call animate before a draw to update only pose and visibility. */
public final class VanillaModelAdapter<T extends ModelBase> extends CCModelBase {
    private final T source;
    private final Map<ModelRenderer, CCModelRenderer> parts = new IdentityHashMap<>();

    public VanillaModelAdapter(T source) {
        this.source = source;
        textureWidth = source.textureWidth;
        textureHeight = source.textureHeight;
        for (ModelRenderer renderer : source.boxList) importPart(renderer);
        syncPose();
    }

    private CCModelRenderer importPart(ModelRenderer renderer) {
        if (parts.containsKey(renderer)) return parts.get(renderer);
        CCModelRenderer part = new CCModelRenderer(this, renderer.boxName);
        parts.put(renderer, part);
        part.textureWidth = renderer.textureWidth;
        part.textureHeight = renderer.textureHeight;
        part.mirror = renderer.mirror;
        for (ModelBox box : renderer.cubeList) part.cubeList.add(new CCModelBox(box));
        if (renderer.childModels != null) for (ModelRenderer child : renderer.childModels) part.addChild(importPart(child));
        return part;
    }

    public CCModelRenderer part(ModelRenderer sourcePart) { return parts.get(sourcePart); }

    public void animate(Consumer<? super T> animation) {
        animation.accept(source);
        syncPose();
    }

    public void syncPose() {
        swingProgress = source.swingProgress; isChild = source.isChild; isRiding = source.isRiding;
        parts.forEach((v, p) -> {
            p.rotateAngleX = v.rotateAngleX; p.rotateAngleY = v.rotateAngleY; p.rotateAngleZ = v.rotateAngleZ;
            p.setRotationPoint(v.rotationPointX, v.rotationPointY, v.rotationPointZ);
            p.offsetX = v.offsetX; p.offsetY = v.offsetY; p.offsetZ = v.offsetZ;
            p.isHidden = v.isHidden; p.showModel = v.showModel;
        });
    }
}
