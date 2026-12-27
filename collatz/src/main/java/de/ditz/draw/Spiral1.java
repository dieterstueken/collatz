package de.ditz.draw;

import javax.swing.*;
import java.awt.*;
import java.util.List;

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

    static final List<Color> COLORS = List.of(
            new Color(0xcc, 0x00, 0x00),
            new Color(0x00, 0x99, 0x00),
            new Color(0x00, 0x66, 0xff),
            new Color(0xcc, 0x99, 0x00),
            new Color(0x99, 0x00, 0xcc),
            new Color(0x00, 0xff, 0xcc)
    );

    Color color(long n) {

        int l = n2(n) + n3(n);
        if(l==0)
            return Color.GRAY;

        return COLORS.get(l%6);
    }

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

    static long p2(int n) {
        return 1<<n;
    }

    static long p3(int n) {
        long p3 = 1;
        while(n-->0) {
            p3 *= 3;
        }
        return p3;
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

            int n2 = n2(n);
            int n3 = n3(n);
            long k = n/p2(n2)/p3(n3);
            long nx = k * p3(n2+n3)-1;
            long n2x = n2(nx);

            System.out.format("%5.0f° %8d %10d * %d/%d:%d = %d >> %d\n",
                    360*tau, n, k, n2, n3, n2x, nx, nx>>n2x);

            Color c = color(n);
        }
    }

    class Paint {
        final Graphics2D g;

        double x0 = 0;
        double y0 = 0;
        int step = 0;

        Paint(Graphics2D g) {
            this.g = g;
        }

        void paint() {
            spiral();
        }
        
        void pointAt(long n, Draw draw) {
            pointAt(n, color(n), draw);
        }

        void pointAt(long n, Color color, Draw draw) {
            g.setColor(color);
            drawAt(n, draw);
        }

        void drawAt(long n, Draw draw) {
            turnAt(Math.log(n)/L15, draw);
        }

        void segmentAt(long n) {
            if(n%2==0) {
                drawAt(3*n/2, this::resetTo);
                pointAt(n, this::segPoint);
            } else
                pointAt(n, this::drawOval);
        }

        void segPoint(double x, double y) {
            segmentTo(x,y);
            drawOval(x, y);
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

            // draw inner spiral
            g.setColor(Color.GRAY);
            for(double t=0; t<12.25; t+=1/72.0)
                turnAt(t, this::lineTo);

            long n = Math.round(Math.ceil(Math.pow(1.5, 12.25)));
            drawAt(n, this::lineTo);

            // draw inner dots
            for(int i=1; i<n; ++i) {
                segmentAt(i);
            }

            drawAt(n, this::resetTo);

            do {
               lineDot(n++);
            } while(this.step>0);
        }

        /**
         * Draw a line from the last position to the given one.
         * The color is changed to GRAY.
         */
        public void lineTo(double x, double y) {
            segmentTo(x, y);
            resetTo(x, y);
        }

        public void resetTo(double x, double y) {
            // distance by pixel
            double dx = Math.hypot((x - x0)*scales.sx.dpu, (y-y0)*scales.sy.dpu);
            step = (int)(dx/3);

            x0 = x;
            y0 = y;
        }

        /**
         * Draw a segment to a target position without remembering it.
         */
        public void segmentTo(double x, double y) {
            int ix0 = scales.sx.pix(x0);
            int iy0 = scales.sy.pix(y0);
            int ix1 = scales.sx.pix(x);
            int iy1 = scales.sy.pix(y);
            g.drawLine(ix0, iy0, ix1, iy1);
        }

        void lineDot(long n) {
            g.setColor(color(n));
            if(n%2==0) {
                long k = 3*n/2;
                drawAt(k, this::segmentTo);
            }
            drawAt(n+1, this::lineDot);
        }

        /**
         * Draw a line to the given position and place a dot at the previous position.
         * Use the current color to draw the dot.
         */
        void lineDot(double x, double y) {

            Color saved = g.getColor();
            g.setColor(Color.GRAY);
            segmentTo(x, y);
            g.setColor(saved);

            if(step>0) {
                drawOval(x0, y0, Math.min(step, 5));
            }

            resetTo(x, y);
        }

        void drawOval(double x, double y) {
            drawOval(x, y, 5);
        }

        void drawOval(double x, double y, int s) {
            int ix = scales.sx.pix(x)-s;
            int iy = scales.sy.pix(y)-s;
            s *= 2;
            g.fillOval(ix, iy, s, s);
        }
    }
}
