package amit.keyboard;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;

/** A see-through key that catches light at two corners. Drawn in code, so it needs no images. */
final class Glass extends Drawable {
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG), shine = new Paint(Paint.ANTI_ALIAS_FLAG),
            rim = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private final boolean dark;
    private final float radius;

    Glass(int color, boolean dark, float radius, float line) {
        this.dark = dark;
        this.radius = radius;
        fill.setColor(color);
        rim.setStyle(Paint.Style.STROKE);
        rim.setStrokeWidth(line);
    }

    /** Soft neutral light behind the keys, so there is something to see through them. */
    static Drawable backdrop(boolean dark, float corner) {
        GradientDrawable light = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                dark ? new int[]{0xff3d4149, 0xff131417, 0xff2b2e35}
                        : new int[]{0xfff0f2f6, 0xffbcc3cf, 0xffe2e6ec});
        light.setCornerRadius(corner);
        return light;
    }

    private Shader diagonal(int... colors) {
        return new LinearGradient(box.left, box.top, box.right, box.bottom, colors, null, Shader.TileMode.CLAMP);
    }

    @Override protected void onBoundsChange(Rect bounds) {
        float inset = rim.getStrokeWidth() / 2;
        box.set(bounds);
        box.inset(inset, inset);
        // Solid keys get the softer shine, or they look like metal.
        shine.setShader(dark || fill.getAlpha() == 255 ? diagonal(0x38ffffff, 0x05ffffff, 0x1affffff) : diagonal(0xb3ffffff, 0x0dffffff, 0x66ffffff));
        rim.setShader(dark ? diagonal(0xb3ffffff, 0x1affffff, 0x73ffffff) : diagonal(0xffffffff, 0x2e5a6475, 0xe6ffffff));
    }

    @Override public void draw(Canvas canvas) {
        canvas.drawRoundRect(box, radius, radius, fill);
        canvas.drawRoundRect(box, radius, radius, shine);
        canvas.drawRoundRect(box, radius, radius, rim);
    }

    // Keys never fade or change tint as a whole.
    @Override public void setAlpha(int alpha) { }
    @Override public void setColorFilter(ColorFilter filter) { }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
