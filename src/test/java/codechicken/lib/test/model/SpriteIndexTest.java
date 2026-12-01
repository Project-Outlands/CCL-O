package codechicken.lib.test.model;

import codechicken.lib.texture.TextureUtils;
import codechicken.lib.util.VertexDataUtils;
import codechicken.lib.vec.uv.UV;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraftforge.client.event.TextureStitchEvent;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SpriteIndexTest {
    @Test
    public void dispatchesModernAndLegacySubscribersToTheSameAtlas() {
        List<TextureMap> calls = new ArrayList<>();
        TextureUtils.IIconRegister legacy = calls::add;
        TextureUtils.addIconRegister(legacy);
        TextureUtils.registerAtlasSprites(calls::add);
        TextureMap atlas = new TextureMap("textures");
        new TextureUtils().textureLoad(new TextureStitchEvent.Pre(atlas));
        assertEquals(List.of(atlas, atlas), calls);
    }

    @Test
    public void snapshotIsReplacedOnRestitchAndPreservesBoundaryHits() {
        TextureMap atlas = new TextureMap("textures");
        TextureUtils listener = new TextureUtils();
        TextureAtlasSprite left = sprite("a", 0);
        TextureAtlasSprite right = sprite("b", 8);
        atlas.mapUploadedSprites.put("a", left);
        atlas.mapUploadedSprites.put("b", right);
        listener.textureStitched(new TextureStitchEvent.Post(atlas));
        assertSame(right, VertexDataUtils.getSpriteForUV(atlas, new UV(right.getMaxU(), right.getMinV())));
        assertSame(left, VertexDataUtils.getSpriteForUV(atlas, new UV(.25, .25)));
        assertSame(atlas.getMissingSprite(), VertexDataUtils.getSpriteForUV(atlas, new UV(.5, .9)));
        listener.textureLoad(new TextureStitchEvent.Pre(atlas));
        assertSame(atlas.getMissingSprite(), VertexDataUtils.getSpriteForUV(atlas, new UV(.25, .25)));
        atlas.mapUploadedSprites.clear();
        TextureAtlasSprite replacement = sprite("c", 0);
        atlas.mapUploadedSprites.put("c", replacement);
        listener.textureStitched(new TextureStitchEvent.Post(atlas));
        assertSame(replacement, VertexDataUtils.getSpriteForUV(atlas, new UV(.25, .25)));
        assertSame(atlas.getMissingSprite(), VertexDataUtils.getSpriteForUV(atlas, new UV(.75, .25)));
    }

    private static TextureAtlasSprite sprite(String name, int x) {
        TextureAtlasSprite sprite = new TextureAtlasSprite(name) {};
        sprite.setIconWidth(8);
        sprite.setIconHeight(8);
        sprite.initSprite(16, 16, x, 0, false);
        return sprite;
    }
}
