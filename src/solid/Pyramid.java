package solid;

import transform.Col;

/** Pravidelný čtyřboký jehlan, čtvercová podstava v rovině z = -0.5. */
public class Pyramid extends Solid {

    public Pyramid() {
        addVertex(-0.5, -0.5, -0.5);
        addVertex(0.5, -0.5, -0.5);
        addVertex(0.5, 0.5, -0.5);
        addVertex(-0.5, 0.5, -0.5);
        int apex = addVertex(0, 0, 0.5);
        for (int i = 0; i < 4; i++) {
            addEdge(i, (i + 1) % 4);
            addEdge(i, apex);
        }
        color = new Col(0xff4040);
        name = "Pyramida";
    }
}
