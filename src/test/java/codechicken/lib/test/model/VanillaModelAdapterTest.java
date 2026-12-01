package codechicken.lib.test.model;

import codechicken.lib.model.modelbase.*;
import net.minecraft.client.model.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class VanillaModelAdapterTest {
    @Test
    public void preservesMirroredFaceUvsAndSnapshotsIndependentHierarchy() {
        ModelBase vanilla = new ModelBase() {};
        ModelRenderer root = new ModelRenderer(vanilla);
        ModelRenderer child = new ModelRenderer(vanilla, 4, 8);
        root.addChild(child);
        child.mirror = true;
        child.addBox(1, 2, 3, 4, 5, 6, .5f);
        VanillaModelAdapter<ModelBase> adapter = new VanillaModelAdapter<>(vanilla);
        var converted = adapter.part(child).cubeList.get(0).toModel();
        for (int i = 0; i < 24; i++) {
            var original = child.cubeList.get(0).quadList[i / 4].vertexPositions[i % 4];
            var v = converted.verts[i];
            assertEquals(original.vector3D.x, v.vec.x, 0);
            assertEquals(original.vector3D.y, v.vec.y, 0);
            assertEquals(original.vector3D.z, v.vec.z, 0);
            assertEquals(original.texturePositionX, v.uv.u, 0);
            assertEquals(original.texturePositionY, v.uv.v, 0);
        }
        CCModelBase copy = adapter.copy();
        assertEquals(2, copy.boxList.size());
        assertSame(copy.boxList.get(1), copy.boxList.get(0).childModels.get(0));
        adapter.animate(model -> { child.rotateAngleX = (float)(Math.PI / 2); root.setRotationPoint(8, 0, 0); });
        var rotated = adapter.part(root).bake(1).verts[0].vec;
        assertEquals(8 + converted.verts[0].vec.x, rotated.x, 1e-5);
        assertEquals(-converted.verts[0].vec.z, rotated.y, 1e-5);
        assertEquals(converted.verts[0].vec.y, rotated.z, 1e-5);
        assertEquals(rotated.x / 2, adapter.part(root).bake(.5f).verts[0].vec.x, 1e-5);
        assertEquals(converted.verts[0].vec, copy.boxList.get(0).bake(1).verts[0].vec);
        adapter.animate(model -> child.showModel = false);
        assertEquals(0, adapter.part(root).bake(1).verts.length);
        assertEquals(24, copy.boxList.get(0).bake(1).verts.length);
    }
}
