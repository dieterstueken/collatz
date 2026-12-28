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
        return color(n2(n) + n3(n));
    }

    Color color(int len) {
        return len==0 ? Color.GRAY : COLORS.get(len%6);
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


    /**
     * convert a turn into a radius
     * @param turn
     * @return radius
     */
    double radius(double turn) {
        //double r = Math.log(1+Math.log(turn+1));
        //double r = L15*(1-Math.pow(1.5, -turn));
        //double r = Math.log(turn+1) / (turn+1);
        return turn;
    }

    /**
     * Convert a radius back into a turn factor;
     * @param radius
     * @return turn
     */
    double turn(double radius) {
        return radius;
    }

    /**
     * Transform an index into a turn.
     * @param index to transform.
     * @return turn
     */
    double turn(long index) {
        return Math.log(index)/L15;
    }

    @Override
    public void send(EventType type, double x, double y) {
        if(type==EventType.pressed) {
            double tau = Math.atan2(x,y)/Math.TAU;
            tau -= Math.floor(tau);

            double dist = Math.hypot(x, y);
            double turn = turn(Math.rint(dist-tau) + tau);

            double p = Math.pow(1.5, turn);
            long n = Math.round(p);

            int n2 = n2(n);
            int n3 = n3(n);
            long k = n/p2(n2)/p3(n3);
            long nx = k * p3(n2+n3)-1;
            long n2x = n2(nx);

            System.out.format("%5.0f° %8d %10d * %d/%d:%d = %d >> %d\n",
                    360*tau, n, k, n2, n3, n2x, nx, nx>>n2x);
        }
    }

    class Paint {
        final Graphics2D g;

        double x0 = 0;
        double y0 = 0;
        double step = 0;

        Paint(Graphics2D g) {
            this.g = g;
        }

        void paint() {
            for(long n=1; n<MAX; ++n) {
                drawGroup(n);
                if(step<1)
                    break;
            }
        }

        private void drawGroup(long n) {
            int n2 = n2(n);
            int n3 = n3(n);
            Color color = color(n2+n3);
            double t = turn(n);

            // find if it is a group origin
            if(n2!=0 && n3==0) {
                // group end
                long nx = n * p3(n2) / p2(n2);
                drawAt(nx, this::resetTo);
                g.setColor(color);
                turnAt(t, this::lineTo);
            } else {
                // just jump to
                turnAt(t, this::resetTo);
            }

            double px = this.x0;
            double py = this.y0;
            g.setColor(Color.GRAY);

            double dt = turn(n+1) - t;
            int m = (int) Math.ceil(dt*36);  // allow 10° steps
            dt /= m;
            t += dt;
            for(int k=0; k<m; ++k, t += dt) {
                turnAt(t, this::lineTo);
            }

            g.setColor(color);
            resetTo(px, py);
            drawPoint(px, py);
        }

        void drawAt(long n, Draw draw) {
            turnAt(turn(n), draw);
        }

        void turnAt(double turn, Draw draw) {
            double phi = turn*Math.TAU;

            double r = radius(turn);
            double x  = r*Math.sin(phi);
            double y  = r*Math.cos(phi);
            draw.at(x, y);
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
            step = Math.hypot((x - x0)*scales.sx.dpu, (y-y0)*scales.sy.dpu);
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

        void drawPoint(double x, double y) {
            int s = Math.min((int)step/3, 5);
            if(s>1) {
                int ix = scales.sx.pix(x) - s;
                int iy = scales.sy.pix(y) - s;
                s *= 2;
                g.fillOval(ix, iy, s, s);
            }
        }
    }
}
