package codechicken.lib.render;

import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Material-aware OBJ output. Diffuse texture IDs name actual pack files, not atlas sprite IDs. */
public final class ObjMaterials {
    private ObjMaterials() {}

    public record Part(String group, String material, CCModel geometry) {}
    public record Material(float red, float green, float blue, float opacity, ResourceLocation diffuseTexture) {}
    public record Scene(List<Part> parts, Map<String, Material> materials) {}

    static Scene load(IResourceManager resources, ResourceLocation obj, List<String> libraries, List<Part> parts) throws IOException {
        Map<String, Material> materials = new LinkedHashMap<>();
        for (String library : libraries) {
            ResourceLocation id = resolve(obj, library);
            try (IResource file = resources.getResource(id)) {
                readLibrary(id, file.getInputStream(), materials);
            }
        }
        for (Part part : parts) {
            if (part.material != null && !materials.containsKey(part.material)) {
                throw new IOException(obj + ": unknown material '" + part.material + "' in " + part.group);
            }
        }
        return new Scene(List.copyOf(parts), Map.copyOf(materials));
    }

    /** Support RGB Kd, d/Tr opacity and an unmodified map_Kd. Ignore unrelated MTL properties. */
    private static void readLibrary(ResourceLocation id, InputStream stream, Map<String, Material> materials) throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
        String name = null;
        float r = 1, g = 1, b = 1, opacity = 1;
        ResourceLocation texture = null;
        int lineNumber = 0;
        for (String line; (line = in.readLine()) != null;) {
            lineNumber++;
            String[] tokens = line.split("#", 2)[0].strip().split("\\s+", 2);
            String value = tokens.length > 1 ? tokens[1] : "";
            try {
                switch (tokens[0]) {
                    case "newmtl" -> {
                        if (value.isEmpty()) throw new IllegalArgumentException("missing material name");
                        if (name != null) materials.put(name, new Material(r, g, b, opacity, texture));
                        name = value;
                        r = g = b = opacity = 1;
                        texture = null;
                    }
                    case "Kd" -> {
                        String[] rgb = value.split("\\s+");
                        if (rgb.length != 3) throw new IllegalArgumentException("expected three diffuse components");
                        r = Float.parseFloat(rgb[0]); g = Float.parseFloat(rgb[1]); b = Float.parseFloat(rgb[2]);
                    }
                    case "d" -> opacity = Float.parseFloat(value);
                    case "Tr" -> opacity = 1 - Float.parseFloat(value);
                    case "map_Kd" -> {
                        if (value.isEmpty() || value.startsWith("-")) throw new IllegalArgumentException("expected plain diffuse texture path (map options unsupported)");
                        texture = resolve(id, value);
                    }
                    default -> { }
                }
            } catch (IllegalArgumentException ex) {
                throw new IOException(id + ":" + lineNumber + ": " + ex.getMessage(), ex);
            }
        }
        if (name != null) materials.put(name, new Material(r, g, b, opacity, texture));
    }

    private static ResourceLocation resolve(ResourceLocation parent, String path) throws IOException {
        if (path.contains(":")) return new ResourceLocation(path);
        Deque<String> components = new ArrayDeque<>();
        String combined = parent.getPath().substring(0, parent.getPath().lastIndexOf('/') + 1) + path;
        for (String part : combined.split("/")) {
            if (part.equals("..")) {
                if (components.isEmpty()) throw new IOException("Path escapes resource namespace: " + path);
                components.removeLast();
            } else if (!part.equals(".") && !part.isEmpty()) components.addLast(part);
        }
        return new ResourceLocation(parent.getNamespace(), String.join("/", components));
    }
}
