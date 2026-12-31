package solid;

import transform.Col;

/** Pravidelný čtyřstěn vepsaný do krychle (každý druhý vrchol krychle). */
public class Tetrahedron extends Solid {

    public Tetrahedron() {
        addVertex(0.5, 0.5, 0.5);
        addVertex(0.5, -0.5, -0.5);
        addVertex(-0.5, 0.5, -0.5);
        addVertex(-0.5, -0.5, 0.5);
        for (int i = 0; i < 4; i++) {
            for (int j = i + 1; j < 4; j++) {
                addEdge(i, j);
            }
        }
        color = new Col(0xff8800);
        name = "Čtyřstěn";
    }
}
