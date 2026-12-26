package android.animation;

public abstract class AnimatorListenerAdapter implements Animator.AnimatorListener {
    @Override public void onAnimationStart(Animator a) { }
    @Override public void onAnimationEnd(Animator a) { }
    @Override public void onAnimationCancel(Animator a) { }
    @Override public void onAnimationRepeat(Animator a) { }
}
