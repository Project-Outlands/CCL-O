package codechicken.lib.test.model;

import codechicken.lib.render.CCModelLibrary;
import org.junit.Test;
import static org.junit.Assert.*;

public class PlatonicModelTest {
    @Test
    public void octahedronHasEightOutwardFacesInBothModes() {
        var tris = CCModelLibrary.octahedron(4);
        var quads = CCModelLibrary.octahedron(7);
        assertEquals(24, tris.verts.length);
        assertEquals(32, quads.verts.length);
        for (int i = 0; i < 8; i++) {
            for (int j = 0; j < 3; j++) {
                var v = tris.verts[i * 3 + j].vec;
                assertEquals(1, v.mag(), 1e-12);
                assertEquals(v, quads.verts[i * 4 + j].vec);
                assertEquals(1 / Math.sqrt(3), v.dotProduct(tris.normals()[i * 3]), 1e-12);
            }
            assertEquals(quads.verts[i * 4 + 2].vec, quads.verts[i * 4 + 3].vec);
        }
    }
}
