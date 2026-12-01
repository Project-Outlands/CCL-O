package codechicken.lib.reflect;

import net.minecraft.launchwrapper.Launch;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class DevMappingsTest {
    @Rule public TemporaryFolder temp = new TemporaryFolder();

    @Test
    public void loadsLauncherTsrgWithoutCsvFiles() throws Exception {
        File home = temp.newFolder();
        File mappings = new File(home, "mappings");
        assertTrue(mappings.mkdir());
        Files.createFile(new File(mappings, "deobf_data-1.12.2.tsrg").toPath());
        File tsrg = temp.newFile("srg2mcp.tsrg");
        String owner = "net/minecraft/client/Minecraft";
        Files.writeString(tsrg.toPath(), owner + " " + owner + "\n"
                + "\tfield_71439_g player\n\tfunc_71410_x ()L" + owner + "; getMinecraft\n");

        String key = "net.minecraftforge.gradle.GradleStart.srg.srg-mcp";
        String previous = System.setProperty(key, tsrg.getAbsolutePath());
        File previousHome = Launch.minecraftHome;
        try {
            Launch.minecraftHome = home;
            ObfMapping.MCPRemapper remapper = new ObfMapping.MCPRemapper();
            assertEquals("player", remapper.mapFieldName(owner, "field_71439_g", "Lnet/minecraft/client/entity/EntityPlayerSP;"));
            assertEquals("getMinecraft", remapper.mapMethodName(owner, "func_71410_x", "()L" + owner + ";"));
            assertFalse(new File(mappings, "mcp_stable-39-1.12.zip").exists());
        } finally {
            Launch.minecraftHome = previousHome;
            if (previous == null) System.clearProperty(key);
            else System.setProperty(key, previous);
        }
    }
}
