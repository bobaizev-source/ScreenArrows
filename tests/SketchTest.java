package app.screenarrows.overlay;

public class SketchTest {
    public static void main(String[] args) {
        assert Sketch.BEIGE==0xfff5e1bc;
        assert Math.round(Sketch.OPACITY*255)==204;
        assert Sketch.WIDTH_DP==6f;
        Sketch s=new Sketch();
        for (boolean bent:new boolean[]{false,true}) {
            s.current=new Sketch.Line(10,80,bent);
            s.current.update(51,32);
            assert s.current.endX==51 && s.current.endY==32;
            s.finish(100,20,8);
            Sketch.Line line=s.lines.get(s.lines.size()-1);
            assert line.bent==bent && line.endX==100 && line.endY==20;
            assert s.current==null;
        }
        s.current=new Sketch.Line(10,80,false);
        s.finish(10,81,8);
        assert s.lines.size()==2;
        s.undo();
        assert s.lines.size()==1 && !s.lines.get(0).bent;
        s.current=new Sketch.Line(0,0,false);
        s.clear();
        s.finish(40,40,8);
        s.undo();
        assert s.lines.isEmpty();
        System.out.println("Sketch tests passed");
    }
}
