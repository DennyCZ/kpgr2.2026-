package solid;

import transform.Col;

/** Torus: kružnice o poloměru r otáčená kolem osy z ve vzdálenosti R. */
public class Torus extends Solid {

    public Torus(double bigR, double smallR, int around, int tube) {
        for (int i = 0; i < around; i++) {
            double u = 2 * Math.PI * i / around;
            for (int j = 0; j < tube; j++) {
                double v = 2 * Math.PI * j / tube;
                double d = bigR + smallR * Math.cos(v);
                addVertex(d * Math.cos(u), d * Math.sin(u), smallR * Math.sin(v));
            }
        }
        for (int i = 0; i < around; i++) {
            for (int j = 0; j < tube; j++) {
                int v = i * tube + j;
                addEdge(v, i * tube + (j + 1) % tube);
                addEdge(v, ((i + 1) % around) * tube + j);
            }
        }
        color = new Col(0xff80c0);
        name = "Torus";
    }
}
