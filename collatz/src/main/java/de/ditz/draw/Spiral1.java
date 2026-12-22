package de.ditz.draw;

import javax.swing.*;
import java.awt.*;

/**
 * Created by IntelliJ IDEA.
 * User: stueken
 * Date: 14.02.26
 * Time: 16:31
 */
public class Spiral1 extends AbstractDiagram {

    public static void main(String ... args) {
        SwingUtilities.invokeLater(Spiral1::openFrame);
    }

    int turns = 16;
    static final double STEP = 0.0125;
    static final double L15 = Math.log(1.5);

    static void openFrame() {
        Pane2D pane = openPane();
        Pane2D.openFrame(pane);
        pane.center();
    }

    static Pane2D openPane() {

        Pane2D pane = new Pane2D(32) {
            @Override
            protected void mouseMoved(double x, double y) {
                super.mouseMoved(x, y);
            }
        };

        return pane.addLabels().addPainter(Spiral1::new);
    }

    Spiral1(Scale2D scales) {
        super(scales);
    }

    public void paint2D(Graphics2D g) {
        new Paint(g).paint();
    }

    class Paint {
        final Graphics2D g;

        Paint(Graphics2D g) {
            this.g = g;
        }

        void paint() {
            spiral(Color.GRAY);
            dots(Color.BLUE);
        }

        void pointAt(double p, Draw draw) {
            double t = Math.log(p)/L15;
            double phi = t*2*Math.PI;
            double x  = t*Math.sin(phi);
            double y  = t*Math.cos(phi);
            draw.at(x, y);
        }

        class DrawLine implements Draw {
            double x0 = 0;
            double y0 = 0;

            @Override
            public void at(double x1, double y1) {
                int ix0 = scales.sx.pix(x0);
                int iy0 = scales.sy.pix(y0);
                int ix1 = scales.sx.pix(x1);
                int iy1 = scales.sy.pix(y1);
                g.drawLine(ix0, iy0, ix1, iy1);
                x0 = x1;
                y0 = y1;
            }
        }

        void spiral(Color color) {
            g.setColor(color);
            DrawLine dl = new DrawLine();
            double p;
            for(p=1; p<64; p*=1.03125)
                pointAt(p, dl);

            for(p=Math.ceil(p); p<657; p+=1)
                pointAt(p, dl);
        }

        void dots(Color color) {
            g.setColor(color);
            for(int i=1; i<657; ++i) {
                pointAt(i, this::drawOval);
            }
        }

        private void drawOval(double x, double y) {
            int s = 5;
            int ix = scales.sx.pix(x);
            int iy = scales.sy.pix(y);
            g.fillOval(ix-s, iy-s, 2*s, 2*s);
        }
    }
}
