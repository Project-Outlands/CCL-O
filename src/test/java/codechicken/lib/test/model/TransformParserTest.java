package codechicken.lib.test.model;

import codechicken.lib.util.TransformUtils;
import com.google.gson.*;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType;
import net.minecraft.client.renderer.block.model.ModelBlock;
import net.minecraftforge.client.model.PerspectiveMapWrapper;
import net.minecraftforge.common.model.IModelState;
import net.minecraftforge.common.model.TRSRTransformation;
import org.junit.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.Assert.*;

public class TransformParserTest {
    private static JsonObject json(String value) {
        return JsonParser.parseString(value).getAsJsonObject();
    }

    @Test
    public void displayMatchesMinecraftForEveryCamera() {
        JsonObject root = json("{elements:[],display:{firstperson_righthand:{translation:[16,-128,96]},"
                + "thirdperson_righthand:{rotation:[30,40,50]},thirdperson_lefthand:{},"
                + "gui:{scale:[5,-6,2]},head:{translation:[0,8,0]},ground:{scale:[0.5,1,1]},fixed:{rotation:[0,180,0]}}}");
        Map<TransformType, TRSRTransformation> expected = PerspectiveMapWrapper.getTransforms(
                ModelBlock.deserialize(root.toString()).getAllTransforms());
        IModelState actual = TransformUtils.parseFromJson(root).get();
        for (TransformType type : TransformType.values()) {
            assertTrue(type.name(), expected.getOrDefault(type, TRSRTransformation.identity()).getMatrix().epsilonEquals(
                    actual.apply(Optional.of(type)).orElse(TRSRTransformation.identity()).getMatrix(), 1e-5f));
        }
    }

    @Test
    public void forgeTransformRetainsBlockUnitsAliasesAndBaseWithoutConsumingJson() {
        JsonObject root = json("{transform:{translation:[0,2,0],firstperson:{translation:[1,0,0]},"
                + "firstperson_righthand:{translation:[2,0,0]},thirdperson:{translation:[3,0,0]}}}");
        JsonObject original = root.deepCopy();
        IModelState state = TransformUtils.parseFromJson(root).get();
        assertEquals(original, root);
        assertEquals(2, state.apply(Optional.empty()).get().getMatrix().m13, 0);
        assertEquals(2, state.apply(Optional.of(TransformType.FIRST_PERSON_RIGHT_HAND)).get().getMatrix().m03, 0);
        assertEquals(3, state.apply(Optional.of(TransformType.THIRD_PERSON_RIGHT_HAND)).get().getMatrix().m03, 0);
    }

    @Test
    public void blockRotationCoexistsWithDisplayAndRejectsInvalidAngles() {
        IModelState rotation = TransformUtils.parseFromJson(json("{x:90,y:180}")).get();
        IModelState withDisplay = TransformUtils.parseFromJson(json("{x:90,y:180,display:{gui:{translation:[16,0,0]}}}")).get();
        assertEquals(rotation.apply(Optional.empty()), withDisplay.apply(Optional.empty()));
        assertEquals(1, withDisplay.apply(Optional.of(TransformType.GUI)).get().getMatrix().m03, 0);
        assertThrows(JsonParseException.class, () -> TransformUtils.parseFromJson(json("{x:30}")));
    }

    @Test
    public void cclPresetsKeepInheritedGeneratedItemViews() {
        for (String kind : new String[] {"item", "tool", "bow", "handheld-rod"}) {
            IModelState preset = TransformUtils.parseFromJson(json("{transform:'ccl:default-" + kind + "'}")).get();
            assertEquals(-1, preset.apply(Optional.of(TransformType.FIXED)).get().getMatrix().m00, 1e-5f);
            assertEquals(13f / 16, preset.apply(Optional.of(TransformType.HEAD)).get().getMatrix().m13, 1e-5f);
        }
    }
}
