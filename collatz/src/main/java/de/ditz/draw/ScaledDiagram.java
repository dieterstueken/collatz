package de.ditz.draw;

import java.awt.*;

/**
 * Created by IntelliJ IDEA.
 * User: stueken
 * Date: 26.12.26
 * Time: 19:14
 */
abstract public class ScaledDiagram implements Paint2D {

    protected final Scale2D scales;

    public ScaledDiagram(Scale2D scales) {
        this.scales = scales;
    }

    @Override
    abstract public void paint2D(Graphics2D g);
}
