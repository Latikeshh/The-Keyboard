package com.laki.keyboard.games.dialog.render;

import android.graphics.Canvas;
import android.graphics.RectF;

import com.laki.keyboard.games.dialog.config.GameDialogConfig;

public final class DialogRenderer {
    private final RenderResources resources;
    private final BackdropRenderer backdropRenderer;
    private final SurfaceRenderer surfaceRenderer;
    private final ContentRenderer contentRenderer;

    public DialogRenderer(float dp) {
        this.resources = new RenderResources(dp);
        this.backdropRenderer = new BackdropRenderer(resources);
        this.surfaceRenderer = new SurfaceRenderer(resources);
        this.contentRenderer = new ContentRenderer(resources);
    }

    public void drawBackdrop(Canvas canvas, float width, float height, GameDialogConfig config, float angle, float introProgress) {
        backdropRenderer.draw(canvas, width, height, config, angle, introProgress);
    }

    public void drawDialogBody(Canvas canvas, RectF dialogRect, GameDialogConfig config, float introProgress, float shimmerShift) {
        surfaceRenderer.draw(canvas, dialogRect, config, introProgress, shimmerShift);
    }

    public void drawHeaderIcon(Canvas canvas, RectF iconRect, GameDialogConfig config, float introProgress) {
        contentRenderer.drawHeaderIcon(canvas, iconRect, config, introProgress);
    }

    public void drawTitle(Canvas canvas, String title, float centerX, float y, GameDialogConfig config) {
        contentRenderer.drawTitle(canvas, title, centerX, y, config);
    }

    public void drawSubtitle(Canvas canvas, String subtitle, float centerX, float y, float width, GameDialogConfig config) {
        contentRenderer.drawSubtitle(canvas, subtitle, centerX, y, width, config);
    }

    public void drawStatBlock(Canvas canvas, RectF rect, String label, String value, GameDialogConfig config, boolean highlight) {
        contentRenderer.drawStatBlock(canvas, rect, label, value, config, highlight);
    }

    public void drawButton(Canvas canvas, RectF rect, String text, GameDialogConfig config, boolean isPrimary, float scale) {
        contentRenderer.drawButton(canvas, rect, text, config, isPrimary, scale);
    }
}
