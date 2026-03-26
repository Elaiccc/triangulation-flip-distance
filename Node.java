/**
 * @Ziyi Liu
 */

import acm.graphics.*;
import java.awt.*;

public class Node extends GCompound {
    int index;
    int totalDeg = 0;
    Color color = Color.BLACK;

    public Node(int index, double w, double h) {
        this.index = index;
        GOval oval = new GOval(w, h);
        oval.setFilled(true);
        add(oval, -w/2, -h/2);
    }
    
    public Node(int index, double w, double h, Color c) {
        this.index = index;
        GOval oval = new GOval(w, h);
        oval.setFilled(true);
        oval.setColor(c);
        add(oval, -w/2, -h/2);
    }

    public Node(int index, double x, double y, double w, double h, Color c) {
        this(index, w, h, c);
        setLocation(x, y);
    }
    
    public int getIndex() {
      return index;
    }
}