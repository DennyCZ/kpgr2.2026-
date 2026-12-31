package view;

import raster.Raster;
import raster.RasterBufferedImage;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Kreslicí plocha; přes obraz vypisuje stav aplikace a nápovědu ke klávesám. */
public class Panel extends JPanel {

    private static final String[] HELP = {
            "Kamera: WSAD pohyb, Q/E otočení, Shift nahoru, Ctrl dolů, tažení myší = rozhlížení",
            "Těleso: klik / Tab výběr, šipky + PgUp/PgDn posun, I/K rotace X, J/L rotace Y, U/O rotace Z, +/- měřítko",
            "G lokální/globální, P projekce, T animace, [ ] přesnost křivek, H nápověda"
    };

    private final Raster raster;
    private List<String> status = new ArrayList<>();
    private boolean helpVisible = true;

    public Panel(int width, int height) {
        setPreferredSize(new Dimension(width, height));
        raster = new RasterBufferedImage(width, height);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(((RasterBufferedImage) raster).getImage(), 0, 0, null);
        g.setColor(Color.LIGHT_GRAY);
        int y = 18;
        for (String line : status) {
            g.drawString(line, 8, y);
            y += 15;
        }
        if (helpVisible) {
            y = getHeight() - 8 - 15 * (HELP.length - 1);
            for (String line : HELP) {
                g.drawString(line, 8, y);
                y += 15;
            }
        }
    }

    public Raster getRaster() {
        return raster;
    }

    public void setStatus(List<String> status) {
        this.status = new ArrayList<>(status);
    }

    public void toggleHelp() {
        helpVisible = !helpVisible;
    }
}
