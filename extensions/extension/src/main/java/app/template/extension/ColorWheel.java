package app.template.extension;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.view.MotionEvent;
import android.view.View;

/** Hue is the angle (clockwise from 3 o'clock), saturation the distance from the centre. */
final class ColorWheel extends View {
    final float[] hsv = new float[3];
    Runnable onPicked;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    ColorWheel(Context c, int start) {
        super(c);
        Color.colorToHSV(start, hsv);
    }

    int color() {
        return Color.HSVToColor(hsv);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float x = getWidth() / 2f, y = getHeight() / 2f, mark = x / 10, r = x - mark;
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new SweepGradient(x, y, new int[]{Color.RED, Color.YELLOW, Color.GREEN,
                Color.CYAN, Color.BLUE, Color.MAGENTA, Color.RED}, null));
        canvas.drawCircle(x, y, r, paint);
        paint.setShader(new RadialGradient(x, y, r, Color.WHITE, 0x00ffffff, Shader.TileMode.CLAMP));
        canvas.drawCircle(x, y, r, paint);
        paint.setShader(null);
        double a = Math.toRadians(hsv[0]);
        float mx = x + (float) Math.cos(a) * hsv[1] * r, my = y + (float) Math.sin(a) * hsv[1] * r;
        paint.setColor(color());
        canvas.drawCircle(mx, my, mark, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(mark / 3);
        paint.setColor(Color.WHITE);
        canvas.drawCircle(mx, my, mark, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        getParent().requestDisallowInterceptTouchEvent(true);
        float x = e.getX() - getWidth() / 2f, y = e.getY() - getHeight() / 2f;
        float r = getWidth() / 2f * 0.9f;
        hsv[0] = (float) (Math.toDegrees(Math.atan2(y, x)) + 360) % 360;
        hsv[1] = Math.min(1f, (float) Math.hypot(x, y) / r);
        invalidate();
        // Apply on release: changing the overlay reloads the screen.
        if (e.getAction() == MotionEvent.ACTION_UP && onPicked != null) onPicked.run();
        return true;
    }
}
