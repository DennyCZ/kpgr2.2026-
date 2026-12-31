package solid;

import transform.Col;

/** Krychle <-0.5; 0.5>^3. Slouží hlavně jako "rám" pro kubiky (jejich body leží ve vrcholech). */
public class Cube extends Solid {

    public Cube() {
        for (int i = 0; i < 8; i++) {
            addVertex((i & 1) == 0 ? -0.5 : 0.5, (i & 2) == 0 ? -0.5 : 0.5, (i & 4) == 0 ? -0.5 : 0.5);
        }
        // hrana spojuje vrcholy, které se liší právě v jednom bitu indexu
        for (int i = 0; i < 8; i++) {
            for (int bit = 1; bit < 8; bit <<= 1) {
                if ((i & bit) == 0) {
                    addEdge(i, i | bit);
                }
            }
        }
        color = new Col(0x808080);
        name = "Krychle";
    }
}
