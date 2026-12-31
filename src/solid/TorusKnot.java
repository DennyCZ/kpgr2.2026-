package solid;

import transform.Col;

/** Torusový uzel (2, 3): trubice podél křivky, která se 2x obtočí kolem osy a 3x projde torusem. */
public class TorusKnot extends Solid {

    public TorusKnot(int along, int tube) {
        double tubeR = 0.07;
        for (int i = 0; i < along; i++) {
            double t = 2 * Math.PI * i / along;
            // středová křivka uzlu: bod na torusu s poloměry 0.3 a 0.15
            double r = 0.3 + 0.15 * Math.cos(3 * t);
            double cx = r * Math.cos(2 * t);
            double cy = r * Math.sin(2 * t);
            double cz = 0.15 * Math.sin(3 * t);
            // kolem středu kružnice trubice ve svislé rovině ve směru od osy z
            double dirX = Math.cos(2 * t);
            double dirY = Math.sin(2 * t);
            for (int j = 0; j < tube; j++) {
                double a = 2 * Math.PI * j / tube;
                addVertex(cx + tubeR * Math.cos(a) * dirX,
                        cy + tubeR * Math.cos(a) * dirY,
                        cz + tubeR * Math.sin(a));
            }
        }
        for (int i = 0; i < along; i++) {
            for (int j = 0; j < tube; j++) {
                int v = i * tube + j;
                addEdge(v, i * tube + (j + 1) % tube);
                addEdge(v, ((i + 1) % along) * tube + j);
            }
        }
        color = new Col(0xa0ff40);
        name = "Torus knot";
    }
}
