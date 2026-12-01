package codechicken.lib.model.loader.blockstate;

import codechicken.lib.model.DummyBakedModel;
import codechicken.lib.render.particle.IModelParticleProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.*;
import net.minecraftforge.client.model.IModel;
import org.junit.Test;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.Assert.*;

public class SidedParticleTest {
    @Test
    public void stitchesAndUsesInheritedAndOverriddenFaceSprites() {
        String json = "{ccl_marker:1,variant_sets:['axis'],texture_domain:'demo',defaults:{model:'demo:cube',"
                + "textures:{particle_up:'cap',particle_north:'old'}},variants:{axis:{x:{textures:{particle_north:'other:side'}}}}}";
        var definition = CCBlockStateLoader.load(new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)));
        var variant = (CCFinalVariant) definition.getVariant("axis=x").getVariantList().get(0);
        TextureAtlasSprite fallback = new TextureAtlasSprite("ordinary") {};
        IModel base = (state, format, getter) -> new DummyBakedModel() {
            public TextureAtlasSprite getParticleTexture() { return fallback; }
        };
        IModel model = variant.configureModel(base);
        assertEquals(Set.of(new ResourceLocation("demo:cap"), new ResourceLocation("other:side")), new HashSet<>(model.getTextures()));
        Map<ResourceLocation, TextureAtlasSprite> atlas = new HashMap<>();
        model.getTextures().forEach(id -> atlas.put(id, new TextureAtlasSprite(id.toString()) {}));
        var baked = (IModelParticleProvider) model.bake(model.getDefaultState(), DefaultVertexFormats.BLOCK, atlas::get);
        for (EnumFacing side : EnumFacing.values()) {
            TextureAtlasSprite expected = side == EnumFacing.UP ? atlas.get(new ResourceLocation("demo:cap"))
                    : side == EnumFacing.NORTH ? atlas.get(new ResourceLocation("other:side")) : fallback;
            assertEquals(Set.of(expected), baked.getHitEffects(new RayTraceResult(Vec3d.ZERO, side), null, null, BlockPos.ORIGIN));
        }
        assertEquals(3, baked.getDestroyEffects(null, null, BlockPos.ORIGIN).size());
    }
}
