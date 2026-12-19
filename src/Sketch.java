package app.screenarrows.overlay;

import java.util.ArrayList;

final class Sketch {
    static final int BEIGE = 0xfff5e1bc;
    static final float OPACITY = 0.8f;
    static final float WIDTH_DP = 6f;
    static final class Line {
        final float x, y;
        final boolean bent;
        float endX, endY;
        Line(float x, float y, boolean bent) {
            this.x=endX=x;
            this.y=endY=y;
            this.bent=bent;
        }
        void update(float x, float y) {
            endX=x;
            endY=y;
        }
    }
    final ArrayList<Line> lines=new ArrayList<>();
    Line current;
    void finish(float x, float y, int slop) {
        if (current==null) return;
        current.update(x,y);
        if (Math.hypot(x-current.x,y-current.y)>slop) lines.add(current);
        current=null;
    }
    void undo() {
        if (!lines.isEmpty()) lines.remove(lines.size()-1);
    }
    void clear() {
        current=null;
        lines.clear();
    }
}
