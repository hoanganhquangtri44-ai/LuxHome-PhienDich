package com.luxhome.phiendich;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.view.*;
import android.widget.*;
import java.text.BreakIterator;
import java.util.Locale;

final class ConversationPanel extends LinearLayout {
    private final TextView language, past, current;
    private final ScrollView history, latest;
    private ValueAnimator typing;
    private int level;
    private float down;
    private int initial;
    private boolean dragging;
    private final FrameLayout handle;
    private String last="";

    ConversationPanel(Context context,boolean upper){
        super(context);
        setOrientation(VERTICAL);
        if(upper)setRotation(180);
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(upper?0xff26394f:0xff354a61);
        bg.setCornerRadius(dp(12));
        setBackground(bg);
        setPadding(dp(16),dp(9),dp(16),dp(9));
        language=new TextView(context);
        language.setTextSize(15);
        language.setTextColor(0xffcedcea);
        language.setGravity(Gravity.END);
        language.setIncludeFontPadding(false);
        addView(language,new LayoutParams(-1,-2));
        past=new TextView(context);
        past.setTextSize(17);
        past.setTextColor(0xffc1cedb);
        past.setIncludeFontPadding(false);
        past.setLineSpacing(dp(3),1);
        history=new ScrollView(context);
        history.addView(past);
        addView(history,new LayoutParams(-1,2*past.getLineHeight()));
        handle=new FrameLayout(context);
        View rule=new View(context);
        rule.setBackgroundColor(0x28ffffff);
        handle.addView(rule,new FrameLayout.LayoutParams(-1,dp(1),Gravity.CENTER));
        View grip=new View(context);
        GradientDrawable pill=new GradientDrawable();
        pill.setColor(0xff98afc4);
        pill.setCornerRadius(dp(3));
        grip.setBackground(pill);
        handle.addView(grip,new FrameLayout.LayoutParams(dp(48),dp(5),Gravity.CENTER));
        addView(handle,new LayoutParams(-1,dp(32)));
        handle.setContentDescription("Mở rộng hoặc thu gọn lịch sử");
        handle.setFocusable(true);
        handle.setOnClickListener(v->snap(level==0?1:0));
        int slop=ViewConfiguration.get(context).getScaledTouchSlop();
        handle.setOnTouchListener((v,event)->{
            float y=event.getRawY()*(upper?-1:1);
            int delta=Math.round(y-down);
            switch(event.getActionMasked()){
                case MotionEvent.ACTION_DOWN:
                    down=y;
                    initial=history.getHeight();
                    dragging=false;
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if(Math.abs(delta)>slop)dragging=true;
                    if(dragging)resize(initial+delta);
                    return true;
                case MotionEvent.ACTION_UP:
                    if(!dragging)v.performClick();
                    else{
                        int target=initial+delta;
                        snap(target<(heightFor(0)+heightFor(1))/2?0:
                            target<(heightFor(1)+heightFor(2))/2?1:2);
                    }
                    return true;
                case MotionEvent.ACTION_CANCEL:snap(level);return true;
                default:return true;
            }
        });
        latest=new ScrollView(context);
        latest.setFillViewport(true);
        current=new TextView(context);
        current.setGravity(Gravity.CENTER);
        current.setTextColor(0xfff6faff);
        current.setTextSize(27);
        current.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        current.setLineSpacing(dp(3),1);
        latest.addView(current);
        addView(latest,new LayoutParams(-1,0,1));
    }

    private int heightFor(int mode){
        int space=Math.max(0,getHeight()-getPaddingTop()-getPaddingBottom()
                -language.getHeight()-handle.getHeight());
        int minimum=Math.min(space/2,2*past.getLineHeight());
        return mode==0?minimum:mode==1?space/2:space*3/4;
    }

    private void resize(int pixels){
        int height=Math.max(heightFor(0),Math.min(heightFor(2),pixels));
        ViewGroup.LayoutParams params=history.getLayoutParams();
        if(params.height==height)return;
        boolean follow=!history.canScrollVertically(1);
        params.height=height;
        history.setLayoutParams(params);
        if(follow)followLatest();
    }

    private void snap(int mode){
        level=mode;
        resize(heightFor(mode));
        if(mode==0)followLatest();
    }

    private void followLatest(){
        history.addOnLayoutChangeListener(new OnLayoutChangeListener(){
            public void onLayoutChange(View v,int l,int t,int r,int b,int ol,int ot,int or,int ob){
                v.removeOnLayoutChangeListener(this);
                history.scrollTo(0,past.getHeight());
            }
        });
        history.requestLayout();
    }

    @Override protected void onSizeChanged(int w,int h,int oldW,int oldH){
        super.onSizeChanged(w,h,oldW,oldH);
        post(()->snap(level));
    }

    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}

    void language(String name){language.setText(name);}
    void receiving(boolean active){
        language.setTextColor(active?0xff80ffd7:0xffcedcea);
        language.setTypeface(Typeface.DEFAULT,active?Typeface.BOLD:Typeface.NORMAL);
    }

    void display(String prior,String value,boolean animate){
        if(!past.getText().toString().equals(prior)){
            boolean follow=!history.canScrollVertically(1)||!prior.startsWith(past.getText().toString());
            past.setText(prior);
            if(follow)followLatest();
        }
        write(value,animate);
    }

    void write(String value,boolean animate){
        if(typing!=null)typing.cancel();
        int start=value.startsWith(last)?last.length():0;
        last=value;
        current.setText(value);
        latest.scrollTo(0,0);
        if(!animate||start>=value.length())return;
        BreakIterator chars=BreakIterator.getCharacterInstance(Locale.getDefault());
        chars.setText(value);
        typing=ValueAnimator.ofInt(start,value.length());
        typing.setDuration(Math.min(170,10L*(value.length()-start)));
        typing.setInterpolator(new android.view.animation.LinearInterpolator());
        typing.addUpdateListener(a->{
            int n=(Integer)a.getAnimatedValue();
            if(!chars.isBoundary(n))n=chars.following(n);
            SpannableString line=new SpannableString(value);
            if(n<value.length())line.setSpan(new ForegroundColorSpan(0),n,value.length(),Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            current.setText(line);
        });
        typing.start();
    }

    @Override protected void onDetachedFromWindow(){
        if(typing!=null)typing.cancel();
        super.onDetachedFromWindow();
    }
}
