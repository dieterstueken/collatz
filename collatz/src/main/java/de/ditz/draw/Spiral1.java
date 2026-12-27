package de.ditz.draw;

import javax.swing.*;
import java.awt.*;

/**
 * Created by IntelliJ IDEA.
 * User: stueken
 * Date: 14.02.26
 * Time: 16:31
 */
public class Spiral1 extends AbstractDiagram implements CoordinateListener {

    static void main(String ... args) {
        SwingUtilities.invokeLater(Spiral1::openFrame);
    }

    static final double STEP = 0.0125;
    static final double L15 = Math.log(1.5);
    static final long MAX = 100000;

    static void openFrame() {
        Pane2D pane = openPane();
        Pane2D.openFrame(pane);
        pane.center();
    }

    static Pane2D openPane() {
        Pane2D pane = new Pane2D(32);
        return pane.addLabels().addPainter(Spiral1::new);
    }

    Spiral1(Scale2D scales) {
        super(scales);
    }

    public void paint2D(Graphics2D g) {
        new Paint(g).paint();
    }

    @Override
    public void send(EventType type, double x, double y) {
        if(type==EventType.pressed) {
            double tau = Math.atan2(x,y)/Math.TAU;
            tau -= Math.floor(tau);

            double dist = Math.hypot(x, y);
            double turn = Math.rint(dist-tau) + tau;

            double p = Math.pow(1.5, turn);
            long n = Math.round(p);

            System.out.format("%5.2f %8.2f %8.1f    %d:%d\n", tau, turn, p, n2(n), n3(n));
        }
    }

    class Paint {
        final Graphics2D g;

        Paint(Graphics2D g) {
            this.g = g;
        }

        void paint() {
            spiral();
        }

        void pointAt(double n, Draw draw) {
            turnAt(Math.log(n)/L15, draw);
        }

        void turnAt(double turn, Draw draw) {
            double phi = turn*Math.TAU;
            //double r = Math.log(1+Math.log(turn+1));
            //double r = L15*(1-Math.pow(1.5, -turn));
            //double r = Math.log(turn+1) / (turn+1);
            double r = turn;
            double x  = r*Math.sin(phi);
            double y  = r*Math.cos(phi);
            draw.at(x, y);
        }

        void spiral() {

            DrawLine dl = new DrawLine();

            g.setColor(Color.GRAY);
            for(double t=0; t<12.25; t+=1/72.0)
                turnAt(t, dl);

            long n = Math.round(Math.ceil(Math.pow(1.5, 12.25)));

            g.setColor(Color.RED);
            for(int i=1; i<n; ++i)
                pointAt(i, this::drawOval);

            g.setColor(Color.GRAY);
            pointAt(n++, dl);
            
            while(dl.step>0) {
                pointAt(n, dl::dot);
                ++n;
            }
        }

        void dots(long max, Color color) {
            g.setColor(color);
            for(int i=1; i<max; ++i) {
                pointAt(i, this::drawOval);
            }
        }

        double drawOval(double x, double y) {
            return drawOval(x, y, 5);
        }

        double drawOval(double x, double y, int s) {
            int ix = scales.sx.pix(x)-s;
            int iy = scales.sy.pix(y)-s;
            s *= 2;
            g.fillOval(ix, iy, s, s);
            // return diameter by pixel
            return s;
        }

        class DrawLine implements Draw {
            double x0 = 0;
            double y0 = 0;
            int step = 0;

            @Override
            public void at(double x1, double y1) {
                int ix0 = scales.sx.pix(x0);
                int iy0 = scales.sy.pix(y0);
                int ix1 = scales.sx.pix(x1);
                int iy1 = scales.sy.pix(y1);
                g.drawLine(ix0, iy0, ix1, iy1);

                // distance by pixel
                double dx = Math.hypot((x1 - x0)*scales.sx.dpu, (y1-y0)*scales.sy.dpu);
                step = (int)(dx/3);

                x0 = x1;
                y0 = y1;
            }

            void dot(double x, double y) {
                double x0 = this.x0;
                double y0 = this.y0;

                at(x, y);

                if(step>0) {
                    Color sav = g.getColor();
                    g.setColor(Color.BLUE);
                    drawOval(x0, y0, Math.min(step, 5));
                    g.setColor(sav);
                }
            }

            public void reset() {
                reset(0,0);
            }

            public void reset(double x, double y) {
                x0 = x;
                y0 = y;
                step = 0;
            }
        }
    }
}
