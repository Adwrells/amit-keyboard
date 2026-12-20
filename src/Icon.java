package amit.keyboard;

import android.graphics.*;
import android.graphics.drawable.Drawable;

/** Line icons on a 24-unit grid, so they look the same with every phone font. */
final class Icon extends Drawable {
    static final String SHIFT = "12 4 4 12 8 12 8 19 16 19 16 12 20 12 12 4",
            DELETE = "9 5 21 5 21 19 9 19 3 12 9 5,12 9 18 15,18 9 12 15",
            ENTER = "20 5 20 13 5 13,10 8 5 13 10 18",
            THEME = "12 3 6 10 5 15 8 20 12 21 16 20 19 15 18 10 12 3",
            CLOSE = "6 6 18 18,18 6 6 18",
            MORE = "6 9 12 15 18 9",
            LESS = "6 15 12 9 18 15";

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final float unit;

    Icon(String lines, int color, float unit) {
        this.unit = unit;
        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        for (String line : lines.split(",")) {
            String[] n = line.split(" ");
            path.moveTo(Integer.parseInt(n[0]), Integer.parseInt(n[1]));
            for (int i = 2; i < n.length; i += 2) path.lineTo(Integer.parseInt(n[i]), Integer.parseInt(n[i+1]));
            if (n[0].equals(n[n.length-2]) && n[1].equals(n[n.length-1])) path.close();
        }
        if (lines.equals(THEME)) paint.setPathEffect(new CornerPathEffect(4));
    }

    @Override public void draw(Canvas canvas) {
        canvas.save();
        canvas.translate(getBounds().exactCenterX() - 12*unit, getBounds().exactCenterY() - 12*unit);
        canvas.scale(unit, unit);
        canvas.drawPath(path, paint);
        canvas.restore();
    }

    @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
    @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
