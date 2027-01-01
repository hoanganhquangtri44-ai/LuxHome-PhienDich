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
        past.setTextSize(14);
        past.setTextColor(0xffc1cedb);
        past.setIncludeFontPadding(false);
        past.setLineSpacing(dp(3),1);
        history=new ScrollView(context);
        history.addView(past);
        addView(history,new LayoutParams(-1,2*past.getLineHeight()));
        View rule=new View(context);
        rule.setBackgroundColor(0x28ffffff);
        LayoutParams line=new LayoutParams(-1,dp(1));
        line.setMargins(0,dp(6),0,dp(4));
        addView(rule,line);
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

    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}

    void language(String name){language.setText(name);}
    void receiving(boolean active){
        language.setTextColor(active?0xff80ffd7:0xffcedcea);
        language.setTypeface(Typeface.DEFAULT,active?Typeface.BOLD:Typeface.NORMAL);
    }

    void display(String prior,String value,boolean animate){
        if(!past.getText().toString().equals(prior)){
            past.setText(prior);
            history.post(()->history.scrollTo(0,past.getHeight()));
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
