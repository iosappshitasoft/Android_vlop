package com.app.alhawanajd.home;

import android.content.Context;
import android.util.AttributeSet;
import android.view.KeyEvent;

import com.hendraanggrian.appcompat.socialview.widget.SocialAutoCompleteTextView;

public class CommentAutoCompleteTextView extends SocialAutoCompleteTextView {

    public interface OnBackImeListener {
        void onBackIme();
    }

    private OnBackImeListener onBackImeListener;

    public CommentAutoCompleteTextView(Context context) {
        super(context);
    }

    public CommentAutoCompleteTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public CommentAutoCompleteTextView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void setOnBackImeListener(OnBackImeListener onBackImeListener) {
        this.onBackImeListener = onBackImeListener;
    }

    @Override
    public boolean onKeyPreIme(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK && onBackImeListener != null
                && (event.getAction() == KeyEvent.ACTION_DOWN || event.getAction() == KeyEvent.ACTION_UP)) {
            onBackImeListener.onBackIme();
        }
        return super.onKeyPreIme(keyCode, event);
    }
}
