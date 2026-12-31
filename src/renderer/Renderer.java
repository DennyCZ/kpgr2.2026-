package renderer;

import rasterize.LineRasterizer;
import solid.Solid;
import transform.Col;
import transform.Mat4;
import transform.Point3D;
import transform.Vec3D;

/**
 * Vykreslení drátového modelu: model -> svět -> kamera -> clip space -> ořezání
 * -> dehomogenizace -> okno -> rasterizace.
 */
public class Renderer {
    private final int width;
    private final int height;
    private LineRasterizer lineRasterizer;

    private Mat4 view;
    private Mat4 proj;

    public Renderer(int width, int height, LineRasterizer lineRasterizer, Mat4 view, Mat4 proj) {
        this.width = width;
        this.height = height;
        this.lineRasterizer = lineRasterizer;
        this.view = view;
        this.proj = proj;
    }

    public void render(Solid solid) {
        render(solid, solid.getColor());
    }

    /** Vykreslí těleso zadanou barvou (např. žlutou pro vybrané těleso). */
    public void render(Solid solid, Col color) {
        lineRasterizer.setColor(color);
        Mat4 mvp = solid.getModel().mul(view).mul(proj);
        for (int i = 0; i + 1 < solid.getIndexBuffer().size(); i += 2) {
            Vec3D a = toWindow(solid.getVertexBuffer().get(solid.getIndexBuffer().get(i)), mvp);
            Vec3D b = toWindow(solid.getVertexBuffer().get(solid.getIndexBuffer().get(i + 1)), mvp);
            // přísné ořezání: hrana, která aspoň zčásti leží mimo zobrazovací objem, se zahodí
            if (a == null || b == null) {
                continue;
            }
            lineRasterizer.rasterize(
                    (int) Math.round(a.getX()), (int) Math.round(a.getY()),
                    (int) Math.round(b.getX()), (int) Math.round(b.getY()));
        }
    }

    /**
     * Nejmenší vzdálenost (v pixelech) bodu obrazovky od viditelných hran tělesa.
     * Používá se pro výběr tělesa kliknutím.
     */
    public double distanceOnScreen(Solid solid, double x, double y) {
        Mat4 mvp = solid.getModel().mul(view).mul(proj);
        double best = Double.MAX_VALUE;
        for (int i = 0; i + 1 < solid.getIndexBuffer().size(); i += 2) {
            Vec3D a = toWindow(solid.getVertexBuffer().get(solid.getIndexBuffer().get(i)), mvp);
            Vec3D b = toWindow(solid.getVertexBuffer().get(solid.getIndexBuffer().get(i + 1)), mvp);
            if (a != null && b != null) {
                best = Math.min(best, distanceToSegment(a, b, x, y));
            }
        }
        return best;
    }

    /** @return bod v souřadnicích okna, nebo null, pokud leží mimo zobrazovací objem */
    private Vec3D toWindow(Point3D point, Mat4 mvp) {
        Point3D p = point.mul(mvp);
        if (!isInsideClipVolume(p)) {
            return null;
        }
        Vec3D v = p.mul(1 / p.getW()).ignoreW();
        return transformToWindow(v);
    }

    /** Zobrazovací objem v clip space: -w <= x <= w, -w <= y <= w, 0 <= z <= w. */
    private boolean isInsideClipVolume(Point3D p) {
        double w = p.getW();
        return w > 0
                && -w <= p.getX() && p.getX() <= w
                && -w <= p.getY() && p.getY() <= w
                && 0 <= p.getZ() && p.getZ() <= w;
    }

    public Vec3D transformToWindow(Vec3D vec) {
        return vec.mul(new Vec3D(1, -1, 1))
                .add(new Vec3D(1, 1, 0))
                .mul(new Vec3D((width - 1) / 2.d, (height - 1) / 2.d, 1));
    }

    private static double distanceToSegment(Vec3D a, Vec3D b, double x, double y) {
        double dx = b.getX() - a.getX();
        double dy = b.getY() - a.getY();
        double len2 = dx * dx + dy * dy;
        double t = len2 == 0 ? 0 : ((x - a.getX()) * dx + (y - a.getY()) * dy) / len2;
        t = Math.max(0, Math.min(1, t));
        return Math.hypot(a.getX() + t * dx - x, a.getY() + t * dy - y);
    }

    public void setLineRasterizer(LineRasterizer lineRasterizer) {
        this.lineRasterizer = lineRasterizer;
    }

    public void setView(Mat4 view) {
        this.view = view;
    }

    public void setProj(Mat4 proj) {
        this.proj = proj;
    }
}
