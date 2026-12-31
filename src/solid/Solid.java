package solid;

import transform.Col;
import transform.Mat4;
import transform.Mat4Identity;
import transform.Point3D;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Drátové těleso: vertex buffer + index buffer (dvojice indexů = jedna hrana)
 * a modelovací matice.
 */
public abstract class Solid {
    protected final List<Point3D> vertexBuffer = new ArrayList<>();
    protected final List<Integer> indexBuffer = new ArrayList<>();

    protected Mat4 model = new Mat4Identity();
    protected Col color = new Col(0xffffff);
    protected String name = getClass().getSimpleName();

    public List<Point3D> getVertexBuffer() {
        return Collections.unmodifiableList(vertexBuffer);
    }

    public List<Integer> getIndexBuffer() {
        return Collections.unmodifiableList(indexBuffer);
    }

    public Mat4 getModel() {
        return model;
    }

    public void setModel(Mat4 model) {
        this.model = model;
    }

    public Col getColor() {
        return color;
    }

    public String getName() {
        return name;
    }

    /**
     * Lokální transformace – provede se v souřadnicích tělesa
     * (rotace kolem vlastního středu, posun podél vlastních os).
     */
    public void transformLocal(Mat4 delta) {
        // řádkové vektory: p * delta * model -> delta se uplatní ještě v prostoru modelu
        model = delta.mul(model);
    }

    /** Globální transformace – provede se ve světových souřadnicích (kolem počátku scény). */
    public void transformGlobal(Mat4 delta) {
        model = model.mul(delta);
    }

    protected int addVertex(double x, double y, double z) {
        vertexBuffer.add(new Point3D(x, y, z));
        return vertexBuffer.size() - 1;
    }

    protected void addEdge(int a, int b) {
        indexBuffer.add(a);
        indexBuffer.add(b);
    }

    protected void clearBuffers() {
        vertexBuffer.clear();
        indexBuffer.clear();
    }
}
