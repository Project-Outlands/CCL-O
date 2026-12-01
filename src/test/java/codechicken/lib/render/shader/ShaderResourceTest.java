package codechicken.lib.render.shader;

import net.minecraft.client.resources.*;
import net.minecraft.util.ResourceLocation;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class ShaderResourceTest {
    @Test
    public void cachesByResourceUntilReloadOrManagerReplacement() throws IOException {
        Pack pack = new Pack();
        ResourceLocation id = new ResourceLocation("test:shader");
        assertEquals("source1\n", ShaderHelper.readResource(pack, id));
        assertEquals("source1\n", ShaderHelper.readResource(pack, id));
        assertEquals("source2\n", ShaderHelper.readResource(pack, new ResourceLocation("test:other")));
        ShaderHelper.invalidateSources(pack);
        assertEquals("source3\n", ShaderHelper.readResource(pack, id));
        assertEquals("source1\n", ShaderHelper.readResource(new Pack(), id));
    }

    @Test
    public void includesDriverDiagnosticInReport() {
        String report = ShaderProgram.failure("link program", 17, "FRAGMENT #3", "varying mismatch")
                .getCrashReport().getCompleteReport();
        assertTrue(report.contains("CodeChickenLib shader"));
        assertTrue(report.contains("GL object ID: 17"));
        assertTrue(report.contains("FRAGMENT #3"));
        assertTrue(report.contains("Driver log: varying mismatch"));
    }

    private static class Pack implements IResourceManager {
        int reads;
        public Set<String> getResourceDomains() { return Set.of("test"); }
        public List<IResource> getAllResources(ResourceLocation id) { return List.of(getResource(id)); }
        public IResource getResource(ResourceLocation id) {
            byte[] data = ("source" + ++reads).getBytes(StandardCharsets.UTF_8);
            return new SimpleResource("test", id, new ByteArrayInputStream(data), null, null);
        }
    }
}
