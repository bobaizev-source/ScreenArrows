package app.screenarrows.overlay;

import android.app.*;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.*;
import android.os.IBinder;
import android.provider.Settings;
import android.view.*;
import android.view.WindowManager.LayoutParams;
import java.util.ArrayList;

public class ArrowService extends Service {
    static boolean running;
    private WindowManager wm;
    private Board board;
    private Controls controls;
    private LayoutParams pos;
    private boolean drawing, bent;
    private int unit, slop;
    private float scale;

    @Override public IBinder onBind(Intent intent) { return null; }

    @Override public int onStartCommand(Intent intent,int flags,int id) {
        if ("STOP".equals(intent.getAction())) {
            stopSelf();
            return START_NOT_STICKY;
        }
        if (running) return START_NOT_STICKY;
        NotificationManager nm = getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("overlay","Стрелки",NotificationManager.IMPORTANCE_LOW));
        PendingIntent stop = PendingIntent.getService(this,1,new Intent(this,ArrowService.class).setAction("STOP"),PendingIntent.FLAG_IMMUTABLE);
        startForeground(1,new Notification.Builder(this,"overlay")
            .setSmallIcon(android.R.drawable.ic_menu_edit).setContentTitle("ScreenArrows")
            .setContentText("Нажмите, чтобы убрать кнопку и стрелки")
            .setContentIntent(stop).setOngoing(true).build());
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return START_NOT_STICKY; }
        wm = getSystemService(WindowManager.class);
        scale = getResources().getDisplayMetrics().density;
        unit = Math.round(48*scale);
        slop = ViewConfiguration.get(this).getScaledTouchSlop();
        board = new Board();
        controls = new Controls();
        board.setVisibility(View.GONE);
        pos = params(unit,unit);
        pos.x = unit/3;
        pos.y = 2*unit;
        try {
            wm.addView(board,params(-1,-1));
            wm.addView(controls,pos);
            running = true;
        } catch (RuntimeException e) { stopSelf(); }
        return START_NOT_STICKY;
    }

    private LayoutParams params(int w,int h) {
        LayoutParams p = new LayoutParams(w,h,LayoutParams.TYPE_APPLICATION_OVERLAY,
            LayoutParams.FLAG_NOT_FOCUSABLE | LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.LEFT;
        return p;
    }
    private void move(int x,int y) {
        Point size = new Point();
        wm.getDefaultDisplay().getSize(size);
        pos.width = drawing ? unit*3 : unit;
        pos.x = Math.max(0,Math.min(x,size.x-pos.width));
        pos.y = Math.max(0,Math.min(y,size.y-unit));
        wm.updateViewLayout(controls,pos);
        controls.invalidate();
    }
    private void toggle() {
        drawing = !drawing;
        board.clear();
        board.setVisibility(drawing ? View.VISIBLE : View.GONE);
        move(pos.x,pos.y);
        controls.setContentDescription(drawing ? "Стереть и выйти из рисования" : "Рисовать");
    }
    @Override public void onConfigurationChanged(Configuration config) {
        super.onConfigurationChanged(config);
        if (running) {
            board.clear();
            move(pos.x,pos.y);
        }
    }
    @Override public void onDestroy() {
        running = false;
        if (wm != null) {
            if (board.getParent()!=null) wm.removeViewImmediate(board);
            if (controls.getParent()!=null) wm.removeViewImmediate(controls);
        }
        stopForeground(STOP_FOREGROUND_REMOVE);
        super.onDestroy();
    }
    private static void arrow(Canvas c,Paint p,float x,float y,float endX,float endY,boolean corner,float s) {
        float dx = endX-x, dy = endY-y;
        if (corner) {
            c.drawLine(x,y,x,endY,p);
            if (dx!=0) c.drawLine(x,endY,endX,endY,p);
            if (dx!=0) dy=0;
        } else c.drawLine(x,y,endX,endY,p);
        float len = (float)Math.hypot(dx,dy);
        if (len==0) return;
        float head = Math.min(13*s,len*.75f);
        float a = dx/len*head, b = dy/len*head;
        for (int sign : new int[]{-1,1})
            c.drawLine(endX,endY,endX-a+sign*b*.55f,endY-b-sign*a*.55f,p);
    }

    private class Controls extends View {
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        float startX,startY;
        int oldX,oldY,slot;
        boolean dragged;
        Controls() {
            super(ArrowService.this);
            setContentDescription("Рисовать");
            setClickable(true);
            paint.setStrokeCap(Paint.Cap.ROUND);
        }
        @Override protected void onDraw(Canvas c) {
            c.scale(unit/48f,unit/48f);
            paint.setColor(0xf21a2434);
            c.drawRoundRect(2,2,drawing?142:46,46,22,22,paint);
            paint.setStrokeWidth(3.3f);
            if (!drawing) {
                paint.setColor(0xff67f5ac);
                c.drawLine(14,24,21,31,paint);
                c.drawLine(21,31,35,16,paint);
                return;
            }
            paint.setColor(0xffff6969);
            c.drawLine(16,16,32,32,paint);
            c.drawLine(16,32,32,16,paint);
            paint.setColor(0xffc32636);
            c.drawCircle(bent?120:72,24,19,paint);
            paint.setColor(Color.WHITE);
            paint.setStrokeWidth(2.6f);
            arrow(c,paint,62,34,81,15,false,.65f);
            arrow(c,paint,111,34,130,17,true,.65f);
        }
        @Override public boolean performClick() {
            super.performClick();
            if (slot==0) toggle();
            else { bent = slot==2; invalidate(); }
            return true;
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            float x=e.getRawX(),y=e.getRawY();
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    startX=x; startY=y; oldX=pos.x; oldY=pos.y;
                    slot=(int)e.getX()/unit; dragged=false; break;
                case MotionEvent.ACTION_MOVE:
                    if (Math.hypot(x-startX,y-startY)>slop) dragged=true;
                    if (dragged) move(oldX+Math.round(x-startX),oldY+Math.round(y-startY));
                    break;
                case MotionEvent.ACTION_UP:
                    if (!dragged) performClick();
                    break;
            }
            return true;
        }
    }

    private class Board extends View {
        final Paint pen = new Paint(Paint.ANTI_ALIAS_FLAG);
        final ArrayList<float[]> lines = new ArrayList<>();
        float[] current;
        Board() {
            super(ArrowService.this);
            pen.setColor(Color.RED);
            pen.setStrokeWidth(4*scale);
            pen.setStrokeCap(Paint.Cap.ROUND);
        }
        void clear() { lines.clear(); current=null; invalidate(); }
        void drawOne(Canvas c,float[] v) {
            arrow(c,pen,v[0],v[1],v[2],v[3],v[4]==1,scale);
        }
        @Override protected void onDraw(Canvas c) {
            for (float[] v:lines) drawOne(c,v);
            if (current!=null) drawOne(c,current);
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            float x=e.getX(), y=e.getY();
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    current=new float[]{x,y,x,y,bent?1:0}; break;
                case MotionEvent.ACTION_MOVE:
                case MotionEvent.ACTION_UP:
                    if (current==null) break;
                    current[2]=x; current[3]=y;
                    if (e.getActionMasked()==MotionEvent.ACTION_UP) {
                        if (Math.hypot(x-current[0],y-current[1])>slop) lines.add(current);
                        current=null;
                    }
                    break;
                case MotionEvent.ACTION_POINTER_DOWN:
                case MotionEvent.ACTION_CANCEL:
                    current=null; break;
            }
            invalidate();
            return true;
        }
    }
}
