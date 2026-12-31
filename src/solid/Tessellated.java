package solid;

/** Těleso, u kterého jde měnit přesnost vykreslení (počet úseků křivky / plochy). */
public interface Tessellated {
    void setSegments(int segments);

    int getSegments();
}
