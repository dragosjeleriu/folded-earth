package com.foldedearth.home.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import com.foldedearth.home.R;

public final class RangeGaugeView extends View {
    private final Paint mTrackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mProgressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF mArcBounds = new RectF();

    private float mStrokeWidth;
    private int mProgress;

    public RangeGaugeView(Context context) {
        this(context, null);
    }

    public RangeGaugeView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public RangeGaugeView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initialize(context);
    }

    private void initialize(Context context) {
        mStrokeWidth = context.getResources().getDimension(R.dimen.fe_range_gauge_stroke);
        configurePaint(mTrackPaint, context.getColor(R.color.fe_range_gauge_track));
        configurePaint(mProgressPaint, context.getColor(R.color.fe_moss));
    }

    private void configurePaint(Paint paint, int color) {
        paint.setColor(color);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(mStrokeWidth);
    }

    public void setProgress(int progress) {
        int boundedProgress = Math.max(0, Math.min(100, progress));
        if (mProgress == boundedProgress) {
            return;
        }
        mProgress = boundedProgress;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float inset = mStrokeWidth / 2f + 1f;
        mArcBounds.set(inset, inset, getWidth() - inset, getHeight() - inset);
        canvas.drawArc(mArcBounds, -90f, 360f, false, mTrackPaint);
        canvas.drawArc(mArcBounds, -90f, 3.6f * mProgress, false, mProgressPaint);
    }
}
