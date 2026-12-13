package app.screenarrows.overlay;

public class SketchTest {
    public static void main(String[] args) {
        Sketch s=new Sketch();
        for (long ms:new long[]{120,999,1000,1001,60000}) {
            for (boolean bent:new boolean[]{false,true}) {
                s.current=new Sketch.Line(10,80,bent,500);
                assert s.current.isRedAt(500+ms)==(ms>=1000);
                assert (s.current.progress(500+ms)==1f)==(ms>=1000);
                s.finish(100,20,500+ms,8);
                Sketch.Line line=s.lines.get(s.lines.size()-1);
                assert line.red==(ms>=1000);
                assert line.bent==bent;
            }
        }
        assert s.lines.size()==10;
        s.current=new Sketch.Line(10,80,false,0);
        s.finish(10,81,3000,8);
        assert s.lines.size()==10;
        for (int i=9;i>=0;i--) {
            assert s.lines.get(i).red==(i>=4);
            s.undo();
            assert s.lines.size()==i;
        }
        s.undo();
        s.current=new Sketch.Line(0,0,false,0);
        s.clear();
        s.finish(40,40,3000,8);
        assert s.lines.isEmpty();
        System.out.println("Sketch tests passed");
    }
}
