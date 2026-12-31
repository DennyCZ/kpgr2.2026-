package solid;

import transform.Col;
import transform.Point3D;

/** Pravidelný dvacetistěn. */
public class Icosahedron extends Solid {

    public Icosahedron() {
        // vrcholy (0, ±1, ±φ), (±1, ±φ, 0), (±φ, 0, ±1), φ = zlatý řez
        double phi = (1 + Math.sqrt(5)) / 2;
        double s = 0.5 / Math.sqrt(1 + phi * phi); // vrcholy na kouli o poloměru 0.5
        for (int a = -1; a <= 1; a += 2) {
            for (int b = -1; b <= 1; b += 2) {
                addVertex(0, s * a, s * b * phi);
                addVertex(s * a, s * b * phi, 0);
                addVertex(s * b * phi, 0, s * a);
            }
        }
        // hrana = dvojice vrcholů ve vzdálenosti 2 (před škálováním)
        double edge = 2 * s;
        for (int i = 0; i < vertexBuffer.size(); i++) {
            for (int j = i + 1; j < vertexBuffer.size(); j++) {
                if (Math.abs(dist(vertexBuffer.get(i), vertexBuffer.get(j)) - edge) < 1e-6) {
                    addEdge(i, j);
                }
            }
        }
        color = new Col(0xc080ff);
        name = "Dvacetistěn";
    }

    private static double dist(Point3D a, Point3D b) {
        return Math.sqrt(Math.pow(a.getX() - b.getX(), 2) + Math.pow(a.getY() - b.getY(), 2)
                + Math.pow(a.getZ() - b.getZ(), 2));
    }
}
