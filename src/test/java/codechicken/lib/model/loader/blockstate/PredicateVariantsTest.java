package codechicken.lib.model.loader.blockstate;

import codechicken.lib.model.DummyBakedModel;
import net.minecraft.client.renderer.block.model.*;
import com.google.gson.Gson;
import net.minecraft.util.ResourceLocation;
import org.junit.Test;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class PredicateVariantsTest {
    @Test
    public void buildsVanillaThresholdsInReverseMatchOrderAndAllowsExplicitVariantTargets() {
        String json = "{ccl_marker:1,variant_sets:['mode'],defaults:{model:'demo:base'},"
                + "overrides:[{predicate:{'demo:charge':0.25},model:'demo:item/partial'},"
                + "{predicate:{'demo:charge':0.75},model:'demo:tool',variant:'mode=full'}],"
                + "variants:{mode:{normal:{},full:{overrides:[]}}}}";
        ModelBlockDefinition definition = CCBlockStateLoader.load(new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8)));
        var normal = (PredicateVariants) definition.getVariant("mode=normal");
        var full = (PredicateVariants) definition.getVariant("mode=full");
        assertTrue(full.rules.isEmpty());
        var original = new DummyBakedModel();
        var list = PredicateVariants.decorate(original, normal.rules).getOverrides();
        var ordered = list.getOverrides();
        assertEquals(new ModelResourceLocation("demo:tool", "mode=full"), ordered.get(0).getLocation());
        assertEquals(new ResourceLocation("demo:item/partial"), ordered.get(1).getLocation());
        String vanillaJson = "{\"elements\":[],\"overrides\":[{\"predicate\":{\"demo:charge\":0.25},\"model\":\"demo:item/partial\"}]}";
        var vanilla = ModelBlock.deserialize(vanillaJson).getOverrides().get(0);
        Gson gson = new Gson();
        assertEquals(gson.toJsonTree(vanilla), gson.toJsonTree(ordered.get(1)));
    }
}
