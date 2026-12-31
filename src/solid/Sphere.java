package solid;

import transform.Col;

/** Koule jako síť poledníků a rovnoběžek. */
public class Sphere extends Solid {

    public Sphere(int meridians, int parallels) {
        // vrcholy na rovnoběžkách (bez pólů), sférické souřadnice: theta = zeměpisná šířka
        for (int p = 1; p < parallels; p++) {
            double theta = Math.PI * p / parallels - Math.PI / 2;
            for (int m = 0; m < meridians; m++) {
                double phi = 2 * Math.PI * m / meridians;
                addVertex(0.5 * Math.cos(theta) * Math.cos(phi), 0.5 * Math.cos(theta) * Math.sin(phi),
                        0.5 * Math.sin(theta));
            }
        }
        int south = addVertex(0, 0, -0.5);
        int north = addVertex(0, 0, 0.5);
        int rings = parallels - 1;
        for (int p = 0; p < rings; p++) {
            for (int m = 0; m < meridians; m++) {
                int v = p * meridians + m;
                addEdge(v, p * meridians + (m + 1) % meridians);
                if (p + 1 < rings) {
                    addEdge(v, v + meridians);
                }
            }
        }
        for (int m = 0; m < meridians; m++) {
            addEdge(south, m);
            addEdge(north, (rings - 1) * meridians + m);
        }
        color = new Col(0x80ffff);
        name = "Koule";
    }
}
