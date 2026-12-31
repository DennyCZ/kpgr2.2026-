package solid;

import transform.Bicubic;
import transform.Col;
import transform.Cubic;
import transform.Point3D;

/** Bikubická Bézierova plocha zadaná 16 pevnými body (mřížka 4x4), vykreslená jako síť. */
public class BicubicSurface extends Solid implements Tessellated {

    private final Bicubic bicubic;
    private int segments;

    public BicubicSurface(int segments) {
        Point3D[] points = new Point3D[16];
        double[][] heights = {
                {0.0, 0.3, 0.3, 0.0},
                {0.2, 0.8, -0.4, 0.2},
                {0.2, -0.4, 0.8, 0.2},
                {0.0, 0.3, 0.3, 0.0}};
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                points[i * 4 + j] = new Point3D(i / 3.0 - 0.5, j / 3.0 - 0.5, heights[i][j] * 0.5);
            }
        }
        bicubic = new Bicubic(Cubic.BEZIER, points);
        color = new Col(0x60a0ff);
        name = "Bikubická plocha";
        setSegments(segments);
    }

    @Override
    public void setSegments(int segments) {
        this.segments = Math.max(1, segments);
        clearBuffers();
        int n = this.segments;
        for (int i = 0; i <= n; i++) {
            for (int j = 0; j <= n; j++) {
                vertexBuffer.add(bicubic.compute(i / (double) n, j / (double) n));
                int v = i * (n + 1) + j;
                if (j > 0) {
                    addEdge(v - 1, v);
                }
                if (i > 0) {
                    addEdge(v - (n + 1), v);
                }
            }
        }
    }

    @Override
    public int getSegments() {
        return segments;
    }
}
