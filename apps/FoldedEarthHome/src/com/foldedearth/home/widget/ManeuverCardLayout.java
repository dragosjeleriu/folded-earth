package com.foldedearth.home.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;

import com.foldedearth.home.R;

public final class ManeuverCardLayout extends FrameLayout {
    private static final float REFERENCE_WIDTH = 282f;
    private static final float REFERENCE_HEIGHT = 161f;
    private static final float CHAMFER_START_Y = 131f;
    private static final float CHAMFER_END_X = 262f;

    private final Path mCardPath = new Path();
    private final Path mRidgeShadowPath = new Path();

    private final Paint mFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mRidgePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mRidgeShadowPaint =
            new Paint(Paint.ANTI_ALIAS_FLAG);

    private float mChamferStartY;
    private float mChamferEndX;

    public ManeuverCardLayout(Context context) {
        this(context, null);
    }

    public ManeuverCardLayout(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public ManeuverCardLayout(
            Context context,
            AttributeSet attrs,
            int defaultStyleAttribute) {
        super(context, attrs, defaultStyleAttribute);
        initialise();
    }

    private void initialise() {
        setWillNotDraw(false);

        mStrokePaint.setStyle(Paint.Style.STROKE);
        mStrokePaint.setStrokeWidth(
                getResources().getDimension(
                        R.dimen.fe_card_stroke_width));
        mStrokePaint.setColor(
                getContext().getColor(R.color.fe_card_stroke));

        mRidgePaint.setStyle(Paint.Style.STROKE);
        mRidgePaint.setStrokeWidth(
                getResources().getDisplayMetrics().density);
        mRidgePaint.setStrokeCap(Paint.Cap.ROUND);
        mRidgePaint.setColor(
                getContext().getColor(
                        R.color.fe_maneuver_chamfer_ridge));

        mRidgeShadowPaint.setStyle(Paint.Style.FILL);

        setOutlineProvider(
                new ViewOutlineProvider() {
                    @Override
                    public void getOutline(View view, Outline outline) {
                        if (mCardPath.isEmpty()) {
                            outline.setEmpty();
                            return;
                        }

                        outline.setPath(mCardPath);
                        outline.setAlpha(1f);
                    }
                });

        setClipToOutline(true);
    }

    @Override
    protected void onSizeChanged(
            int width,
            int height,
            int oldWidth,
            int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);

        float scaleX = width / REFERENCE_WIDTH;
        float scaleY = height / REFERENCE_HEIGHT;

        float radius =
                Math.min(
                        getResources().getDimension(
                                R.dimen.fe_card_radius),
                        Math.min(width, height) / 2f);

        mChamferStartY = CHAMFER_START_Y * scaleY;
        mChamferEndX = CHAMFER_END_X * scaleX;

        mCardPath.reset();
        mCardPath.moveTo(radius, 0f);
        mCardPath.lineTo(width - radius, 0f);
        mCardPath.quadTo(width, 0f, width, radius);
        mCardPath.lineTo(width, mChamferStartY);
        mCardPath.lineTo(mChamferEndX, height);
        mCardPath.lineTo(radius, height);
        mCardPath.quadTo(0f, height, 0f, height - radius);
        mCardPath.lineTo(0f, radius);
        mCardPath.quadTo(0f, 0f, radius, 0f);
        mCardPath.close();

        mFillPaint.setShader(
                new LinearGradient(
                        0f,
                        height / 2f,
                        width,
                        height / 2f,
                        getContext().getColor(R.color.fe_ink),
                        getContext().getColor(R.color.fe_forest),
                        Shader.TileMode.CLAMP));

        buildRidgeShadow(width, height);

        invalidateOutline();
        invalidate();
    }

    private void buildRidgeShadow(int width, int height) {
        float deltaX = mChamferEndX - width;
        float deltaY = height - mChamferStartY;
        float length = (float) Math.hypot(deltaX, deltaY);

        mRidgeShadowPath.reset();

        if (length <= 0f) {
            mRidgeShadowPaint.setShader(null);
            return;
        }

        // This normal points from the chamfer edge into the card.
        float normalX = -deltaY / length;
        float normalY = deltaX / length;

        float depth =
                getResources().getDimension(
                        R.dimen.fe_maneuver_chamfer_shadow_depth);

        float innerStartX = width + normalX * depth;
        float innerStartY =
                mChamferStartY + normalY * depth;

        float innerEndX =
                mChamferEndX + normalX * depth;
        float innerEndY = height + normalY * depth;

        mRidgeShadowPath.moveTo(width, mChamferStartY);
        mRidgeShadowPath.lineTo(mChamferEndX, height);
        mRidgeShadowPath.lineTo(innerEndX, innerEndY);
        mRidgeShadowPath.lineTo(innerStartX, innerStartY);
        mRidgeShadowPath.close();

        float edgeMidX = (width + mChamferEndX) / 2f;
        float edgeMidY = (mChamferStartY + height) / 2f;

        mRidgeShadowPaint.setShader(
                new LinearGradient(
                        edgeMidX,
                        edgeMidY,
                        edgeMidX + normalX * depth,
                        edgeMidY + normalY * depth,
                        new int[] {
                            getContext().getColor(
                                    R.color.fe_maneuver_chamfer_shadow),
                            getContext().getColor(
                                    R.color.fe_maneuver_chamfer_soft_shadow),
                            Color.TRANSPARENT,
                        },
                        new float[] {0f, 0.4f, 1f},
                        Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawPath(mCardPath, mFillPaint);

        if (!mRidgeShadowPath.isEmpty()) {
            canvas.drawPath(
                    mRidgeShadowPath,
                    mRidgeShadowPaint);
        }

        canvas.drawPath(mCardPath, mStrokePaint);

        // A material ridge remains crisp; only its shadow fades.
        canvas.drawLine(
                getWidth(),
                mChamferStartY,
                mChamferEndX,
                getHeight(),
                mRidgePaint);

        super.onDraw(canvas);
    }
}
