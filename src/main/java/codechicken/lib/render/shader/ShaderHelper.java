package codechicken.lib.render.shader;

import codechicken.lib.util.ResourceUtils;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Created by covers1624 on 22/06/2017.
 */
public class ShaderHelper {

    private static IResourceManager sourceManager;
    private static final Map<ResourceLocation, String> sources = new HashMap<>();

    public static synchronized void invalidateSources(IResourceManager manager) {
        sourceManager = manager;
        sources.clear();
    }

    /** Read the active resource pack's shader once per reload. Anonymous streams remain uncached. */
    public static String readShader(ResourceLocation id) throws IOException {
        return readResource(ResourceUtils.getResourceManager(), id);
    }

    static synchronized String readResource(IResourceManager manager, ResourceLocation id) throws IOException {
        if (sourceManager != manager) invalidateSources(manager);
        String source = sources.get(id);
        if (source == null) {
            try (IResource resource = manager.getResource(id)) {
                source = readText(resource.getInputStream());
            }
            sources.put(id, source);
        }
        return source;
    }

    /**
     * Appends a shader to another shader.
     * This is essentially a crude "#Include X" for shaders.
     * The literal contents of toAppend is added to the bottom of your shader.
     * So be sure not to have any conflicts or you will experience linkage errors.
     *
     * @param parent   The parent shader.
     * @param toAppend The shader to append.
     * @return The new shader with the appendage.
     * @throws IOException if an I/O error occurs.
     */
    public static String appendShader(String parent, InputStream toAppend) throws IOException {
        String appendage = readShader(toAppend);
        return parent + "\n" + appendage;
    }

    /**
     * Reads a shader from an InputStream.
     *
     * @param stream The stream to read.
     * @return The shader read from disk.
     * @throws IOException if an I/O error occurs.
     */
    public static String readShader(InputStream stream) throws IOException {
        try (stream) {
            return readText(stream);
        }
    }

    private static String readText(InputStream stream) throws IOException {
        StringBuilder sb = new StringBuilder();
        BufferedReader bin = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
        String line;
        while ((line = bin.readLine()) != null) {
            sb.append(line).append('\n');
        }
        return sb.toString();
    }

    /**
     * Helper for getting an input stream.
     *
     * @param location InputStream to get.
     * @return The InputStream.
     */
    public static InputStream getStream(String location) {
        return ShaderHelper.class.getResourceAsStream(location);
    }

}
