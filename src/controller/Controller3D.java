package controller;

import rasterize.LineRasterizer;
import rasterize.LineRasterizerGraphics;
import renderer.Renderer;
import solid.*;
import transform.*;
import view.Panel;

import javax.swing.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Ovládání 3D scény: kamera, projekce, výběr a transformace těles,
 * přesnost křivek a animace.
 */
public class Controller3D {
    private static final double MOVE_STEP = 0.2;
    private static final double TURN_STEP = Math.toRadians(5);
    private static final double MOUSE_SENSITIVITY = 0.005;
    private static final double TRANSLATE_STEP = 0.1;
    private static final double ROTATE_STEP = Math.toRadians(10);
    private static final double SCALE_STEP = 1.1;
    private static final int PICK_DISTANCE = 10;
    private static final Col SELECTED_COLOR = new Col(0xffff00);

    private final Panel panel;
    private final Renderer renderer;

    private Camera camera;
    private boolean perspective = true;
    private boolean localTransform = true;

    private final Solid axisX = new AxisX();
    private final Solid axisY = new AxisY();
    private final Solid axisZ = new AxisZ();
    private final Solid gizmoX = new AxisX();
    private final Solid gizmoY = new AxisY();
    private final Solid gizmoZ = new AxisZ();

    private final List<Solid> solids = new ArrayList<>();
    private int selected = 0;

    private int curveSegments = 30;
    private Solid animated;
    private final Timer animationTimer;

    private int dragStartX, dragStartY, lastX, lastY;
    private boolean dragged;

    public Controller3D(Panel panel) {
        this.panel = panel;
        LineRasterizer lineRasterizer = new LineRasterizerGraphics(panel.getRaster());

        camera = new Camera()
                .withPosition(new Vec3D(0.8, -2.8, 2.2))
                .withAzimuth(Math.toRadians(90))
                .withZenith(Math.toRadians(-25))
                .withFirstPerson(true);

        renderer = new Renderer(panel.getRaster().getWidth(), panel.getRaster().getHeight(),
                lineRasterizer, camera.getViewMatrix(), projection());

        createScene();

        animationTimer = new Timer(30, e -> {
            if (animated != null) {
                animated.transformLocal(new Mat4RotZ(Math.toRadians(2)));
                drawScene();
            }
        });

        initListeners();
        drawScene();
    }

    /** Rozmístí tělesa: řady podle skupin, vpředu křivky a plocha. */
    private void createScene() {
        // 1. skupina
        add(new Tetrahedron(), 0.6, -2.0, 1.0);
        add(new Pyramid(), 0.6, -1.0, 1.0);
        // 2. skupina
        add(new Cone(16), 0.6, -2.0, 2.5);
        add(new Cylinder(16), 0.6, -1.0, 2.5);
        add(new Icosahedron(), 0.7, 0.0, 2.5);
        add(new StarPrism(), 0.6, 1.0, 2.5);
        // 3. skupina
        add(new Torus(0.35, 0.12, 24, 12), 1.0, -1.8, 4.0);
        add(new Sphere(16, 10), 0.7, -0.5, 4.0);
        add(new TorusKnot(120, 8), 1.2, 0.9, 4.0);

        // kubiky s krajními body v protilehlých vrcholech krychle
        Mat4 cubeModel = new Mat4Scale(0.8).mul(new Mat4Transl(2.2, 0.8, 0.4));
        Cube cube = new Cube();
        cube.setModel(cubeModel);
        solids.add(cube);
        Point3D a = new Point3D(-0.5, -0.5, -0.5);
        Point3D b = new Point3D(0.5, 0.5, 0.5);
        Point3D c1 = new Point3D(0.5, -0.5, -0.5);
        Point3D c2 = new Point3D(-0.5, 0.5, 0.5);
        addCurve(new CubicCurve(Cubic.BEZIER, new Point3D[]{a, c1, c2, b}, curveSegments,
                new Col(0xff6060), "Bézierova kubika"), cubeModel);
        addCurve(new CubicCurve(Cubic.FERGUSON, new Point3D[]{a, b, new Point3D(2, 0, 0), new Point3D(0, 2, 0)},
                curveSegments, new Col(0x60ff60), "Fergusonova kubika"), cubeModel);
        addCurve(new CubicCurve(Cubic.COONS, new Point3D[]{a, c1, c2, b}, curveSegments,
                new Col(0x6080ff), "Coonsova kubika"), cubeModel);

        addCurve(new VivianiCurve(curveSegments * 2), new Mat4Scale(1.2).mul(new Mat4Transl(3.6, 1.2, 0.5)));
        addCurve(new BicubicSurface(12), new Mat4Scale(1.2).mul(new Mat4Transl(2.6, 2.6, 0.4)));
    }

    private void add(Solid solid, double scale, double x, double y) {
        solid.setModel(new Mat4Scale(scale).mul(new Mat4Transl(x, y, scale / 2)));
        solids.add(solid);
    }

    private void addCurve(Solid curve, Mat4 model) {
        curve.setModel(model);
        solids.add(curve);
    }

    private void initListeners() {
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                panel.requestFocusInWindow();
                dragStartX = lastX = e.getX();
                dragStartY = lastY = e.getY();
                dragged = false;
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (Math.abs(e.getX() - dragStartX) + Math.abs(e.getY() - dragStartY) > 3) {
                    dragged = true;
                }
                camera = camera.addAzimuth(-(e.getX() - lastX) * MOUSE_SENSITIVITY)
                        .addZenith(-(e.getY() - lastY) * MOUSE_SENSITIVITY);
                lastX = e.getX();
                lastY = e.getY();
                drawScene();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (!dragged) {
                    selectAt(e.getX(), e.getY());
                    drawScene();
                }
            }
        };
        panel.addMouseListener(mouse);
        panel.addMouseMotionListener(mouse);
        panel.setFocusTraversalKeysEnabled(false); // jinak Swing spotřebuje klávesu Tab

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKey(e);
                drawScene();
            }
        });
    }

    private void handleKey(KeyEvent e) {
        Solid s = solids.get(selected);
        switch (e.getKeyCode()) {
            // kamera
            case KeyEvent.VK_W:
                camera = camera.forward(MOVE_STEP);
                break;
            case KeyEvent.VK_S:
                camera = camera.backward(MOVE_STEP);
                break;
            case KeyEvent.VK_A:
                camera = camera.left(MOVE_STEP);
                break;
            case KeyEvent.VK_D:
                camera = camera.right(MOVE_STEP);
                break;
            case KeyEvent.VK_Q:
                camera = camera.addAzimuth(TURN_STEP);
                break;
            case KeyEvent.VK_E:
                camera = camera.addAzimuth(-TURN_STEP);
                break;
            case KeyEvent.VK_SHIFT:
                camera = camera.up(MOVE_STEP);
                break;
            case KeyEvent.VK_CONTROL:
                camera = camera.down(MOVE_STEP);
                break;
            // výběr
            case KeyEvent.VK_TAB:
                selected = (selected + 1) % solids.size();
                break;
            // posun
            case KeyEvent.VK_LEFT:
                transform(s, new Mat4Transl(-TRANSLATE_STEP, 0, 0));
                break;
            case KeyEvent.VK_RIGHT:
                transform(s, new Mat4Transl(TRANSLATE_STEP, 0, 0));
                break;
            case KeyEvent.VK_UP:
                transform(s, new Mat4Transl(0, TRANSLATE_STEP, 0));
                break;
            case KeyEvent.VK_DOWN:
                transform(s, new Mat4Transl(0, -TRANSLATE_STEP, 0));
                break;
            case KeyEvent.VK_PAGE_UP:
                transform(s, new Mat4Transl(0, 0, TRANSLATE_STEP));
                break;
            case KeyEvent.VK_PAGE_DOWN:
                transform(s, new Mat4Transl(0, 0, -TRANSLATE_STEP));
                break;
            // rotace kolem os
            case KeyEvent.VK_I:
                transform(s, new Mat4RotX(ROTATE_STEP));
                break;
            case KeyEvent.VK_K:
                transform(s, new Mat4RotX(-ROTATE_STEP));
                break;
            case KeyEvent.VK_J:
                transform(s, new Mat4RotY(ROTATE_STEP));
                break;
            case KeyEvent.VK_L:
                transform(s, new Mat4RotY(-ROTATE_STEP));
                break;
            case KeyEvent.VK_U:
                transform(s, new Mat4RotZ(ROTATE_STEP));
                break;
            case KeyEvent.VK_O:
                transform(s, new Mat4RotZ(-ROTATE_STEP));
                break;
            // měřítko
            case KeyEvent.VK_PLUS:
            case KeyEvent.VK_ADD:
            case KeyEvent.VK_EQUALS:
                transform(s, new Mat4Scale(SCALE_STEP));
                break;
            case KeyEvent.VK_MINUS:
            case KeyEvent.VK_SUBTRACT:
                transform(s, new Mat4Scale(1 / SCALE_STEP));
                break;
            // přepínače
            case KeyEvent.VK_G:
                localTransform = !localTransform;
                break;
            case KeyEvent.VK_P:
                perspective = !perspective;
                renderer.setProj(projection());
                break;
            case KeyEvent.VK_T:
                toggleAnimation(s);
                break;
            case KeyEvent.VK_OPEN_BRACKET:
                changeSegments(-5);
                break;
            case KeyEvent.VK_CLOSE_BRACKET:
                changeSegments(5);
                break;
            case KeyEvent.VK_H:
                panel.toggleHelp();
                break;
            default:
                break;
        }
    }

    private void transform(Solid solid, Mat4 delta) {
        if (localTransform) {
            solid.transformLocal(delta);
        } else {
            solid.transformGlobal(delta);
        }
    }

    private void toggleAnimation(Solid solid) {
        if (animationTimer.isRunning() && animated == solid) {
            animationTimer.stop();
            animated = null;
        } else {
            animated = solid;
            animationTimer.start();
        }
    }

    private void changeSegments(int delta) {
        curveSegments = Math.max(5, Math.min(200, curveSegments + delta));
        for (Solid s : solids) {
            if (s instanceof BicubicSurface) {
                // plocha má hustší síť než křivky, proto má méně úseků
                ((BicubicSurface) s).setSegments(curveSegments * 2 / 5);
            } else if (s instanceof Tessellated) {
                ((Tessellated) s).setSegments(curveSegments);
            }
        }
    }

    /** Vybere těleso, jehož hrana je na obrazovce nejblíž kliknutí. */
    private void selectAt(int x, int y) {
        double best = PICK_DISTANCE;
        for (int i = 0; i < solids.size(); i++) {
            double d = renderer.distanceOnScreen(solids.get(i), x, y);
            if (d < best) {
                best = d;
                selected = i;
            }
        }
    }

    private Mat4 projection() {
        double ratio = panel.getRaster().getHeight() / (double) panel.getRaster().getWidth();
        if (perspective) {
            return new Mat4PerspRH(Math.toRadians(70), ratio, 0.1, 100);
        }
        return new Mat4OrthoRH(8, 8 * ratio, 0.1, 100);
    }

    private void drawScene() {
        panel.getRaster().clear();
        renderer.setView(camera.getViewMatrix());

        // osy jen s pohledovou a projekční maticí (model = identita)
        renderer.render(axisX);
        renderer.render(axisY);
        renderer.render(axisZ);

        Solid active = solids.get(selected);
        for (Solid s : solids) {
            if (s == active) {
                renderer.render(s, SELECTED_COLOR);
            } else {
                renderer.render(s);
            }
        }

        // gizmo ve středu aktivního tělesa (lokální osy tělesa)
        Mat4 gizmoModel = new Mat4Scale(0.75).mul(active.getModel());
        gizmoX.setModel(gizmoModel);
        gizmoY.setModel(gizmoModel);
        gizmoZ.setModel(gizmoModel);
        renderer.render(gizmoX);
        renderer.render(gizmoY);
        renderer.render(gizmoZ);

        panel.setStatus(List.of(
                "Aktivní těleso: " + active.getName(),
                "Projekce: " + (perspective ? "perspektivní" : "pravoúhlá")
                        + "   Transformace: " + (localTransform ? "lokální" : "globální"),
                "Přesnost křivek: " + curveSegments + " úseků"
                        + "   Animace: " + (animated != null ? animated.getName() : "vypnuta")));
        panel.repaint();
    }
}
