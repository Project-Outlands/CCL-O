package codechicken.lib.test.model;

import codechicken.lib.render.CCModel;
import codechicken.lib.render.pipeline.attribute.NormalAttribute;
import codechicken.lib.vec.Vector3;
import codechicken.lib.vec.Vertex5;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class CCModelTest {

    @Test
    public void acceptsAnEmptyModel() {
        CCModel model = CCModel.newModel(4, 0);
        assertSame(model, model.smoothNormals());
    }

    @Test
    public void averagesRepeatedPositionsInVertexOrderAndLeavesUniquePositionsAlone() {
        Vector3[] positions = {
                new Vector3(1, 2, 3),
                new Vector3(1, 2, 3),
                new Vector3(1, 2, 3),
                new Vector3(4, 5, 6)
        };
        Vector3[] normals = {
                new Vector3(1, 0, 0),
                new Vector3(0, 2, 0),
                new Vector3(0, 0, 3),
                new Vector3(0, 0, -5)
        };
        CCModel model = model(positions, normals);

        assertSame(model, model.smoothNormals());

        Vector3 expected = new Vector3(1, 2, 3).normalize();
        for (int i = 0; i < 3; i++) {
            assertVector(expected, normals[i]);
        }
        assertVector(new Vector3(0, 0, -5), normals[3]);
    }

    @Test
    public void preservesSignedZeroAndNaNPositionSemantics() {
        Vector3[] positions = {
                new Vector3(0.0, 0.0, 0.0),
                new Vector3(-0.0, -0.0, -0.0),
                new Vector3(Double.NaN, 0, 0),
                new Vector3(Double.NaN, 0, 0)
        };
        Vector3[] normals = {
                new Vector3(1, 0, 0),
                new Vector3(0, 1, 0),
                new Vector3(0, 0, 1),
                new Vector3(0, 0, -1)
        };
        CCModel model = model(positions, normals);

        model.smoothNormals();

        Vector3 signedZeroAverage = new Vector3(1, 1, 0).normalize();
        assertVector(signedZeroAverage, normals[0]);
        assertVector(signedZeroAverage, normals[1]);
        assertVector(new Vector3(0, 0, 1), normals[2]);
        assertVector(new Vector3(0, 0, -1), normals[3]);
    }

    @Test
    public void leavesAZeroAverageAtZero() {
        Vector3[] positions = {
                new Vector3(1, 1, 1),
                new Vector3(1, 1, 1)
        };
        Vector3[] normals = {
                new Vector3(1, 0, 0),
                new Vector3(-1, 0, 0)
        };
        CCModel model = model(positions, normals);

        model.smoothNormals();

        assertVector(new Vector3(), normals[0]);
        assertVector(new Vector3(), normals[1]);
    }

    @Test
    public void matchesTheOriginalLinearAlgorithm() {
        Random random = new Random(0xC0DE);
        Vector3[] positions = new Vector3[512];
        Vector3[] normals = new Vector3[positions.length];
        Vector3[] expectedNormals = new Vector3[positions.length];
        for (int i = 0; i < positions.length; i++) {
            int position = random.nextInt(64);
            positions[i] = new Vector3(position % 8, position / 8, position % 3);
            normals[i] = new Vector3(random.nextDouble() - 0.5, random.nextDouble() - 0.5, random.nextDouble() - 0.5);
            expectedNormals[i] = normals[i].copy();
        }

        CCModel expected = model(positions, expectedNormals);
        referenceSmoothNormals(expected);
        CCModel actual = model(positions, normals);
        actual.smoothNormals();

        for (int i = 0; i < normals.length; i++) {
            assertVector(expected.normals()[i], normals[i]);
        }
    }

    private static CCModel model(Vector3[] positions, Vector3[] normals) {
        CCModel model = CCModel.newModel(4, positions.length);
        Vector3[] normalAttribute = model.getOrAllocate(NormalAttribute.attributeKey);
        for (int i = 0; i < positions.length; i++) {
            model.verts[i] = new Vertex5(positions[i], 0, 0);
            normalAttribute[i] = normals[i];
        }
        return model;
    }

    private static void referenceSmoothNormals(CCModel model) {
        class Entry {
            final Vector3 position;
            final List<Vector3> normals = new ArrayList<>();

            Entry(Vector3 position) {
                this.position = position;
            }
        }

        List<Entry> entries = new ArrayList<>();
        Vector3[] normals = model.normals();
        for (int i = 0; i < model.verts.length; i++) {
            Vector3 position = model.verts[i].vec;
            Entry match = null;
            for (Entry entry : entries) {
                if (entry.position.x == position.x && entry.position.y == position.y && entry.position.z == position.z) {
                    match = entry;
                    break;
                }
            }
            if (match == null) {
                match = new Entry(position);
                entries.add(match);
            }
            match.normals.add(normals[i]);
        }

        for (Entry entry : entries) {
            if (entry.normals.size() <= 1) {
                continue;
            }
            Vector3 average = new Vector3();
            for (Vector3 normal : entry.normals) {
                average.add(normal);
            }
            average.normalize();
            for (Vector3 normal : entry.normals) {
                normal.set(average);
            }
        }
    }

    private static void assertVector(Vector3 expected, Vector3 actual) {
        assertEquals(expected.x, actual.x, 0.0);
        assertEquals(expected.y, actual.y, 0.0);
        assertEquals(expected.z, actual.z, 0.0);
        assertTrue(Double.isFinite(actual.x) && Double.isFinite(actual.y) && Double.isFinite(actual.z));
    }
}
