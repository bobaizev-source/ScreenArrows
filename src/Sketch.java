package app.screenarrows.overlay;

import java.util.ArrayList;

final class Sketch {
    static final long SWITCH_MS = 1000;
    static final class Line {
        final float x, y;
        final boolean bent;
        final long start;
        float endX, endY;
        boolean red;
        Line(float x, float y, boolean bent, long start) {
            this.x=endX=x;
            this.y=endY=y;
            this.bent=bent;
            this.start=start;
        }
        boolean isRedAt(long time) { return time-start>=SWITCH_MS; }
        float progress(long time) {
            return Math.max(0f,Math.min(1f,(time-start)/(float)SWITCH_MS));
        }
        void update(float x, float y, long time) {
            endX=x;
            endY=y;
            red=isRedAt(time);
        }
    }
    final ArrayList<Line> lines=new ArrayList<>();
    Line current;
    void finish(float x, float y, long time, int slop) {
        if (current==null) return;
        current.update(x,y,time);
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
