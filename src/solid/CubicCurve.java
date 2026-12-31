package solid;

import transform.Col;
import transform.Cubic;
import transform.Mat4;
import transform.Point3D;

/** Kubika (Bézier / Ferguson / Coons) daná čtyřmi pevnými body, vykreslená jako lomená čára. */
public class CubicCurve extends Solid implements Tessellated {

    private final Cubic cubic;
    private int segments;

    /**
     * @param baseMat bázová matice, např. Cubic.BEZIER
     * @param points  4 body; u Fergusona [P0, P1, tečna v P0, tečna v P1]
     */
    public CubicCurve(Mat4 baseMat, Point3D[] points, int segments, Col color, String name) {
        this.cubic = new Cubic(baseMat, points);
        this.color = color;
        this.name = name;
        setSegments(segments);
    }

    @Override
    public void setSegments(int segments) {
        this.segments = Math.max(1, segments);
        clearBuffers();
        for (int i = 0; i <= this.segments; i++) {
            vertexBuffer.add(cubic.compute(i / (double) this.segments));
            if (i > 0) {
                addEdge(i - 1, i);
            }
        }
    }

    @Override
    public int getSegments() {
        return segments;
    }
}
