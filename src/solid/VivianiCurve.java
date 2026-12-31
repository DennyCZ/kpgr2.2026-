package solid;

import transform.Col;

/** Vivianiho křivka – průnik koule a válce, parametricky pro t z <0; 4π>. */
public class VivianiCurve extends Solid implements Tessellated {

    private int segments;

    public VivianiCurve(int segments) {
        color = new Col(0xffff80);
        name = "Vivianiho křivka";
        setSegments(segments);
    }

    @Override
    public void setSegments(int segments) {
        this.segments = Math.max(4, segments);
        clearBuffers();
        double a = 0.25;
        for (int i = 0; i <= this.segments; i++) {
            double t = 4 * Math.PI * i / this.segments;
            addVertex(a * (1 + Math.cos(t)) - a, a * Math.sin(t), 2 * a * Math.sin(t / 2));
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
