package com.laki.keyboard.games.amazingbrick.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;

import com.laki.keyboard.games.amazingbrick.model.AmazingBrickObstacle;
import com.laki.keyboard.games.amazingbrick.model.AmazingBrickParticle;
import com.laki.keyboard.games.amazingbrick.model.AmazingBrickPlayer;
import com.laki.keyboard.games.amazingbrick.model.AmazingBrickState;
import com.laki.keyboard.games.amazingbrick.model.AmazingBrickTrailPoint;
import com.laki.keyboard.utils.ui.PaintUtils;

import java.util.Random;

public class AmazingBrickView extends View {
    private AmazingBrickState state;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint particlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rectF = new RectF();
    private final Random random = new Random();

    public AmazingBrickView(Context context) {
        super(context);
    }

    public AmazingBrickView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setState(AmazingBrickState state) {
        this.state = state;
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        if (state == null) return;

        // Apply Screen Shake
        if (state.screenShake > 0) {
            canvas.translate((random.nextFloat() - 0.5f) * state.screenShake, 
                             (random.nextFloat() - 0.5f) * state.screenShake);
        }

        // Background via Mode
        state.gameMode.onDrawBackground(canvas, getWidth(), getHeight());

        // Draw Obstacles
        for (AmazingBrickObstacle obs : state.obstacles) {
            drawObstacle(canvas, obs);
        }
        
        // Draw Particles
        drawParticles(canvas);
        
        // Draw Trail
        drawTrail(canvas);
        
        // Draw Player
        drawPlayer(canvas);
        
        // Draw Overlay via Mode
        state.gameMode.onDrawOverlay(canvas, state, getWidth(), getHeight());
        
        // Draw UI
        drawUI(canvas);
    }

    private void drawTrail(Canvas canvas) {
        AmazingBrickPlayer player = state.player;
        PaintUtils.setupFillPaint(paint, state.playerColor);
        for (AmazingBrickTrailPoint tp : player.trail) {
            paint.setAlpha((int) (tp.life * 80)); // Faded trail
            canvas.save();
            canvas.rotate(tp.rotation + 45, tp.x, tp.y - state.worldOffsetY);
            float size = player.width * (0.5f + tp.life * 0.5f);
            rectF.set(tp.x - size/2, tp.y - state.worldOffsetY - size/2, 
                      tp.x + size/2, tp.y - state.worldOffsetY + size/2);
            canvas.drawRect(rectF, paint);
            canvas.restore();
        }
        paint.setAlpha(255);
    }

    private void drawParticles(Canvas canvas) {
        for (AmazingBrickParticle p : state.particles) {
            PaintUtils.setupFillPaint(particlePaint, p.color);
            particlePaint.setAlpha((int) (p.life * 255));
            canvas.drawCircle(p.x, p.y - state.worldOffsetY, p.size * p.life, particlePaint);
        }
    }

    private void drawPlayer(Canvas canvas) {
        AmazingBrickPlayer player = state.player;
        float drawY = player.y - state.worldOffsetY;
        
        PaintUtils.setupFillPaint(paint, state.playerColor);
        
        canvas.save();
        float baseRotation = 45f;
        float velocityTilt = player.vx * 2.2f;
        canvas.rotate(baseRotation + velocityTilt, player.x + player.width/2, drawY + player.height/2);
        
        rectF.set(player.x, drawY, player.x + player.width, drawY + player.height);
        canvas.drawRect(rectF, paint);
        canvas.restore();
    }

    private void drawObstacle(Canvas canvas, AmazingBrickObstacle obs) {
        float drawY = obs.y - state.worldOffsetY;
        if (drawY + obs.height < -200 || drawY > getHeight() + 200) return;

        PaintUtils.setupFillPaint(paint, obs.color);

        if (obs.type == AmazingBrickObstacle.Type.GATE) {
            canvas.drawRect(0, drawY, obs.gapX, drawY + obs.height, paint);
            canvas.drawRect(obs.gapX + obs.gapWidth, drawY, getWidth(), drawY + obs.height, paint);
        } else {
            canvas.drawRect(obs.x, drawY, obs.x + obs.width, drawY + obs.height, paint);
        }
    }

    private void drawUI(Canvas canvas) {
        PaintUtils.setupTextPaint(getContext(), paint, state.gameMode.getUiColor(), 25f, PaintUtils.TF_BOLD, Paint.Align.RIGHT);
        paint.setTextSize(70);
        canvas.drawText(String.valueOf(state.score), getWidth() - 40, 100, paint);
        
        if (state.status == AmazingBrickState.Status.START) {
            PaintUtils.setupTextPaint(getContext(), paint, state.gameMode.getUiColor(), 20f, PaintUtils.TF_NORMAL, Paint.Align.CENTER);
            paint.setTextSize(55);
            canvas.drawText("TAP TO JUMP", getWidth() / 2f, getHeight() / 2f + 250, paint);
        }
    }
}
