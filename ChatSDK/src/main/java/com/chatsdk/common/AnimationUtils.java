package com.chatsdk.common;

import android.content.Context;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.Animation.AnimationListener;
import android.widget.ImageButton;

import com.chatsdk.R;

public class AnimationUtils {

    // show button new msg trong contact information
    public static void runAnimationShowView(final View mView) {
        mView.clearAnimation();
        float alpha = mView.getAlpha();
        Animation faceUp = new AlphaAnimation(alpha, 1);
        faceUp.setInterpolator(new AccelerateInterpolator());
        faceUp.setDuration(500);
        faceUp.setFillAfter(true);

        final Animation faceIn = new AlphaAnimation(1, 1);
        faceIn.setInterpolator(new AccelerateInterpolator());
        faceIn.setDuration(1000);
        faceIn.setFillAfter(true);

        final Animation faceDown = new AlphaAnimation(1, 0.2f);
        faceDown.setInterpolator(new AccelerateInterpolator());
        faceDown.setDuration(1000);
        faceDown.setFillAfter(true);

        faceUp.setAnimationListener(new Animation.AnimationListener() {

            @Override
            public void onAnimationStart(Animation animation) {
            }

            @Override
            public void onAnimationRepeat(Animation animation) {
            }

            @Override
            public void onAnimationEnd(Animation animation) {
                mView.startAnimation(faceIn);
            }
        });

        faceIn.setAnimationListener(new AnimationListener() {

            @Override
            public void onAnimationStart(Animation animation) {
            }

            @Override
            public void onAnimationRepeat(Animation animation) {
            }

            @Override
            public void onAnimationEnd(Animation animation) {
                mView.startAnimation(faceDown);
            }
        });

        mView.startAnimation(faceUp);
    }

    // show alpha = 0 -> 1
    public static void showView(View view) {
        view.setVisibility(View.VISIBLE);
        Animation faceUp = new AlphaAnimation(0, 1);
        faceUp.setInterpolator(new AccelerateInterpolator());
        faceUp.setDuration(200);
        faceUp.setFillAfter(true);
        view.startAnimation(faceUp);
    }

    // show alpha = 1 -> 0
    public static void hideView(final View view) {
        Animation faceDown = new AlphaAnimation(1, 0);
        faceDown.setInterpolator(new AccelerateInterpolator());
        faceDown.setDuration(200);
        faceDown.setFillAfter(true);
        faceDown.setAnimationListener(new AnimationListener() {

            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation arg0) {
                view.setVisibility(View.GONE);
            }
        });
        view.startAnimation(faceDown);
    }

    public static void changeButtonImage(Context context, final ImageButton imvButton, final int rid) {
        imvButton.clearAnimation();
        final Animation zoomIn = android.view.animation.AnimationUtils.loadAnimation(context, R.anim.azstack_zoom_in);
        zoomIn.setDuration(80);
        Animation zoomOut = android.view.animation.AnimationUtils.loadAnimation(context, R.anim.azstack_zoom_out);
        zoomOut.setDuration(80);

        zoomOut.setAnimationListener(new AnimationListener() {

            @Override
            public void onAnimationStart(Animation animation) {
            }

            @Override
            public void onAnimationRepeat(Animation animation) {
            }

            @Override
            public void onAnimationEnd(Animation animation) {
                imvButton.setImageResource(rid);
                imvButton.setAnimation(zoomIn);
            }
        });
        imvButton.setAnimation(zoomOut);
    }

    public static void slideHideButtonAttach(Context context, final View imvButton) {
        imvButton.clearAnimation();
        final Animation slideOutRight = android.view.animation.AnimationUtils.loadAnimation(context,
                R.anim.azstack_slide_out_right);
        slideOutRight.setDuration(160);

        slideOutRight.setAnimationListener(new AnimationListener() {

            @Override
            public void onAnimationStart(Animation animation) {
            }

            @Override
            public void onAnimationRepeat(Animation animation) {
            }

            @Override
            public void onAnimationEnd(Animation animation) {
                // imvButton.setAlpha(0);
                imvButton.setVisibility(View.GONE);
            }
        });
        imvButton.setAnimation(slideOutRight);
    }

    public static void slideShowButtonAttach(Context context, final View imvButton) {
        imvButton.setVisibility(View.VISIBLE);
        imvButton.clearAnimation();
        final Animation slideOutLeft = android.view.animation.AnimationUtils.loadAnimation(context,
                R.anim.azstack_slide_out_left);
        slideOutLeft.setDuration(160);

        slideOutLeft.setAnimationListener(new AnimationListener() {

            @Override
            public void onAnimationStart(Animation animation) {
            }

            @Override
            public void onAnimationRepeat(Animation animation) {
            }

            @Override
            public void onAnimationEnd(Animation animation) {
                // imvButton.setAlpha(1.0f);
            }
        });
        imvButton.setAnimation(slideOutLeft);
    }

    /**
     * Slide view from top
     *
     * @param view
     * @param context
     */
    public static void slideViewFromTop(View view, Context context) {
        view.setVisibility(View.VISIBLE);
        Animation animation = android.view.animation.AnimationUtils.loadAnimation(context, R.anim.azstack_slide_from_top);
        view.startAnimation(animation);
    }

    public static void slideViewFromBottom(final View view, Context context) {
        Animation animation = android.view.animation.AnimationUtils.loadAnimation(context, R.anim.azstack_slide_from_bottom);
        animation.setAnimationListener(new AnimationListener() {
            @Override
            public void onAnimationStart(Animation animation) {

            }

            @Override
            public void onAnimationEnd(Animation animation) {
                view.setVisibility(View.GONE);
            }

            @Override
            public void onAnimationRepeat(Animation animation) {

            }
        });
        view.startAnimation(animation);
    }
}
