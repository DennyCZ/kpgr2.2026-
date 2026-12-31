package solid;

import transform.Col;

/** Válec: dvě podstavy (n-úhelníky) spojené svislými hranami. */
public class Cylinder extends Solid {

    public Cylinder(int n) {
        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / n;
            addVertex(0.5 * Math.cos(a), 0.5 * Math.sin(a), -0.5);
            addVertex(0.5 * Math.cos(a), 0.5 * Math.sin(a), 0.5);
        }
        for (int i = 0; i < n; i++) {
            int bottom = 2 * i;
            int nextBottom = 2 * ((i + 1) % n);
            addEdge(bottom, nextBottom);
            addEdge(bottom + 1, nextBottom + 1);
            addEdge(bottom, bottom + 1);
        }
        color = new Col(0x40ffa0);
        name = "Válec";
    }
}
