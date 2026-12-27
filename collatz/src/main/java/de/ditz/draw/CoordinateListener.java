package de.ditz.draw;

/**
 * Created by IntelliJ IDEA.
 * User: stueken
 * Date: 26.12.26
 * Time: 19:30
 */
public interface CoordinateListener {

    enum EventType {pressed, moved}

    void send(EventType type, double x, double y);
}
