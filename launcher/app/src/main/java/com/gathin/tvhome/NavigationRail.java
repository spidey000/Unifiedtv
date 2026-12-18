package com.gathin.tvhome;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.MotionEvent;
import android.widget.LinearLayout;

/** Keeps the expanded layout stable while revealing the menu from left to right. */
final class NavigationRail extends LinearLayout {
    private final Drawable surface;
    private final Rect clip = new Rect();
    private int visibleWidth;

    NavigationRail(Context context, int collapsedWidth) {
        super(context);
        visibleWidth = collapsedWidth;
        surface = StreamUi.rail(context);
        setOrientation(VERTICAL);
        setWillNotDraw(false);
    }

    int visibleWidth() {
        return visibleWidth;
    }

    void reveal(int width) {
        if (width == visibleWidth) return;
        visibleWidth = width;
        updateClip();
    }

    @Override protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        updateClip();
    }

    private void updateClip() {
        clip.set(0, 0, visibleWidth, getHeight());
        setClipBounds(clip);
        surface.setBounds(clip);
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        surface.draw(canvas);
        super.onDraw(canvas);
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN && event.getX() >= visibleWidth)
            return false;
        return super.dispatchTouchEvent(event);
    }
}
