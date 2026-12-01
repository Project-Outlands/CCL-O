package codechicken.lib.test.model;

import codechicken.lib.render.OBJParser;
import net.minecraft.client.resources.*;
import net.minecraft.util.ResourceLocation;
import org.junit.Test;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.junit.Assert.*;

public class ObjMaterialsTest {
    private static final String OBJ = "mtllib materials/colors.mtl\ng box\nv 0 0 0\nv 1 0 0\nv 0 1 0\n"
            + "usemtl red\nf 1 2 3\nusemtl clear\nf 3 2 1\n";
    private static final String MTL = "newmtl red\nKd 1 0.25 0\nmap_Kd ../../textures/red.png\nNs 16\nnewmtl clear\nTr 0.75\n";
    private static final ResourceLocation MODEL = new ResourceLocation("demo:models/box.obj");

    @Test
    public void preservesMaterialRunsAndGeometryOnlyApi() throws IOException {
        var scene = OBJParser.parseMaterials(pack(MTL), MODEL, 4, null);
        assertEquals(2, scene.parts().size());
        assertEquals("box", scene.parts().get(0).group());
        assertEquals("red", scene.parts().get(0).material());
        assertEquals("clear", scene.parts().get(1).material());
        assertEquals(3, scene.parts().get(0).geometry().verts.length);
        var red = scene.materials().get("red");
        assertEquals(new ResourceLocation("demo:textures/red.png"), red.diffuseTexture());
        assertEquals(.25f, red.green(), 0);
        assertEquals(.25f, scene.materials().get("clear").opacity(), 0);
        assertEquals(6, OBJParser.parseModels(bytes(OBJ), 4, null).get("box").verts.length);
    }

    @Test
    public void diagnosesUnknownMaterialsAndUnsupportedTextureOptions() {
        assertTrue(assertThrows(IOException.class, () -> OBJParser.parseMaterials(pack("newmtl red"), MODEL, 7, null))
                .getMessage().contains("unknown material 'clear'"));
        assertTrue(assertThrows(IOException.class, () -> OBJParser.parseMaterials(pack("newmtl red\nmap_Kd -s 1 1 1 x.png"), MODEL, 7, null))
                .getMessage().contains("colors.mtl:2"));
    }

    private static ByteArrayInputStream bytes(String s) { return new ByteArrayInputStream(s.getBytes(StandardCharsets.UTF_8)); }
    private static IResourceManager pack(String mtl) {
        var files = Map.of(MODEL, OBJ, new ResourceLocation("demo:models/materials/colors.mtl"), mtl);
        return new IResourceManager() {
            public Set<String> getResourceDomains() { return Set.of("demo"); }
            public List<IResource> getAllResources(ResourceLocation id) throws IOException { return List.of(getResource(id)); }
            public IResource getResource(ResourceLocation id) throws IOException {
                if (!files.containsKey(id)) throw new FileNotFoundException(id.toString());
                return new SimpleResource("test", id, bytes(files.get(id)), null, null);
            }
        };
    }
}
