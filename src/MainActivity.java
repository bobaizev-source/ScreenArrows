package app.screenarrows.overlay;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {
    private boolean waiting;
    private Intent service;
    private Button start;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        service = new Intent(this, ArrowService.class);
        waiting = state != null && state.getBoolean("waiting");
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setGravity(Gravity.CENTER_VERTICAL);
        int p = (int)(26 * getResources().getDisplayMetrics().density);
        page.setPadding(p,p,p,p);
        page.setBackgroundColor(0xff111925);
        TextView title = new TextView(this);
        title.setText("ScreenArrows 1.5");
        title.setTextSize(32);
        title.setTextColor(Color.WHITE);
        page.addView(title);
        TextView info = new TextView(this);
        info.setText("Разрешите показ поверх других приложений и вернитесь сюда.\n\nПеретащите галочку в удобное место. Нажмите её, выберите прямую или Г-образную стрелку и проведите пальцем. Бежевые стрелки толщиной 6 dp и прозрачностью 20% сохраняют цвет при удержании. Кнопка ↶ отменяет последнюю стрелку.\n\nКрестик стирает все стрелки и возвращает управление. Чтобы убрать кнопку, снова откройте ScreenArrows.");
        info.setTextSize(17);
        info.setTextColor(0xffd5dfec);
        info.setPadding(0,p,0,p);
        page.addView(info);
        start = new Button(this);
        start.setOnClickListener(v -> launch());
        page.addView(start);
        Button stop = new Button(this);
        stop.setText("Убрать плавающую кнопку");
        stop.setOnClickListener(v -> { stopService(service); finish(); });
        page.addView(stop);
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.addView(page); setContentView(scroll);
        if (state == null && !ArrowService.running && Settings.canDrawOverlays(this)) launch();
    }
    private void launch() {
        if (Settings.canDrawOverlays(this)) {
            startForegroundService(service);
            finish();
        } else {
            waiting = true;
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:"+getPackageName()));
            try { startActivity(i); }
            catch (android.content.ActivityNotFoundException e) { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
        }
    }
    @Override protected void onResume() {
        super.onResume();
        boolean ok = Settings.canDrawOverlays(this);
        start.setText(!ok ? "Открыть настройки разрешения" : ArrowService.running ? "Вернуться к стрелкам" : "Показать кнопку");
        if (waiting && ok) launch();
        waiting = false;
    }
    @Override protected void onSaveInstanceState(Bundle state) {
        state.putBoolean("waiting",waiting);
        super.onSaveInstanceState(state);
    }
}
