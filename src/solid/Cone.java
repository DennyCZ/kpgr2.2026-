package solid;

import transform.Col;

/** Kužel: podstava je pravidelný n-úhelník, všechny vrcholy podstavy spojené s vrcholem. */
public class Cone extends Solid {

    public Cone(int n) {
        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / n;
            addVertex(0.5 * Math.cos(a), 0.5 * Math.sin(a), -0.5);
        }
        int apex = addVertex(0, 0, 0.5);
        for (int i = 0; i < n; i++) {
            addEdge(i, (i + 1) % n);
            addEdge(i, apex);
        }
        color = new Col(0x40c0ff);
        name = "Kužel";
    }
}
