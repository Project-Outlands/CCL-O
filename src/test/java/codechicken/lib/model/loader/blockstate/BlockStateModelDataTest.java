package codechicken.lib.model.loader.blockstate;

import com.google.common.collect.ImmutableMap;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelBlockDefinition;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.common.model.IModelState;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.function.Function;

import static org.junit.Assert.assertEquals;

public class BlockStateModelDataTest {
    @Test
    public void forwardsInheritedAndOverriddenJsonToModel() {
        String json = "{ccl_marker:1,variant_sets:['axis'],root:[1,2],priority:'root',"
                + "defaults:{model:'test:box',priority:'default',custom:{inherited:true}},"
                + "variants:{axis:{x:{priority:'variant',payload:{a:1},custom:{priority:'explicit',nil:null}},y:{}}}}";
        ModelBlockDefinition definition = CCBlockStateLoader.load(new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)));
        Recorder model = new Recorder();
        ((CCFinalVariant) definition.getVariant("axis=x").getVariantList().get(0)).configureModel(model);
        assertEquals(Map.of("root", "[1,2]", "priority", "\"explicit\"", "inherited", "true", "payload", "{\"a\":1}", "nil", "null"), model.received);
        ((CCFinalVariant) definition.getVariant("axis=y").getVariantList().get(0)).configureModel(model);
        assertEquals(Map.of("root", "[1,2]", "priority", "\"default\"", "inherited", "true"), model.received);
    }

    private static class Recorder implements IModel {
        Map<String, String> received;

        @Override
        public IModel process(ImmutableMap<String, String> data) {
            received = data;
            return this;
        }

        @Override
        public IBakedModel bake(IModelState state, VertexFormat format, Function<ResourceLocation, TextureAtlasSprite> textures) {
            throw new AssertionError("processing should not bake a model");
        }
    }
}
