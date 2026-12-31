package solid;

import transform.Col;

/** Netriviální hranol s podstavou ve tvaru pěticípé hvězdy. */
public class StarPrism extends Solid {

    public StarPrism() {
        int corners = 10; // 5 cípů + 5 vnitřních vrcholů
        for (int i = 0; i < corners; i++) {
            double a = Math.PI / 2 + 2 * Math.PI * i / corners;
            double r = (i % 2 == 0) ? 0.5 : 0.22;
            addVertex(r * Math.cos(a), r * Math.sin(a), -0.5);
            addVertex(r * Math.cos(a), r * Math.sin(a), 0.5);
        }
        for (int i = 0; i < corners; i++) {
            int bottom = 2 * i;
            int nextBottom = 2 * ((i + 1) % corners);
            addEdge(bottom, nextBottom);
            addEdge(bottom + 1, nextBottom + 1);
            addEdge(bottom, bottom + 1);
        }
        color = new Col(0xffe0a0);
        name = "Hvězdicový hranol";
    }
}
