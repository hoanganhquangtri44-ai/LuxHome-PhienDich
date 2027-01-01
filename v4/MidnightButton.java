package com.luxhome.phiendich;

import android.content.Context;
import android.graphics.*;
import android.view.View;

final class MidnightButton extends View {
    enum Icon { SETTINGS, GUEST, OWNER, MIC, STOP, COPY }
    private final Icon icon;
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path star=new Path();
    private int flag;
    private boolean listening;

    MidnightButton(Context context,Icon icon,String label,Runnable action){
        super(context);
        this.icon=icon;
        setContentDescription(label);
        setFocusable(true);
        setOnClickListener(v->{
            if(icon==Icon.GUEST||icon==Icon.OWNER){
                performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY);
                animate().cancel();
                setScaleX(.86f);
                setScaleY(.86f);
                animate().scaleX(1f).scaleY(1f).setDuration(180).start();
            }
            action.run();
        });
        for(int i=0;i<10;i++){
            double a=i*Math.PI/5-Math.PI/2;
            float radius=i%2==0?7.5f:2.865f;
            float x=(float)Math.cos(a)*radius,y=(float)Math.sin(a)*radius;
            if(i==0)star.moveTo(x,y);else star.lineTo(x,y);
        }
        star.close();
    }

    void flag(int id){
        flag=id;
        setContentDescription((icon==Icon.GUEST?"Khách, ":"Bạn, ")+LanguageCatalog.NAMES[id]+". Chạm để nói, giữ để đổi ngôn ngữ");
        invalidate();
    }

    private final Paint ring=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix rotation=new Matrix();
    private android.animation.ValueAnimator orbit;

    void speaking(boolean active){
        if(active==(orbit!=null))return;
        if(!active){
            orbit.cancel();
            orbit=null;
            invalidate();
            return;
        }
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(2.5f*getResources().getDisplayMetrics().density);
        ring.setShader(new SweepGradient(getWidth()/2f,getHeight()/2f,
                new int[]{0x4463ffc9,0xff4ddaff,0xff73ffd2,0xffffffff,0x4463ffc9},
                new float[]{0,.58f,.84f,.98f,1}));
        orbit=android.animation.ValueAnimator.ofFloat(0f,360f);
        orbit.setDuration(1100);
        orbit.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        orbit.setInterpolator(new android.view.animation.LinearInterpolator());
        orbit.addUpdateListener(a->{
            rotation.setRotate((float)a.getAnimatedValue(),getWidth()/2f,getHeight()/2f);
            ring.getShader().setLocalMatrix(rotation);
            invalidate();
        });
        orbit.start();
    }

    @Override protected void onDetachedFromWindow(){
        speaking(false);
        super.onDetachedFromWindow();
    }

    void listening(boolean value){listening=value;invalidate();}
    @Override protected void drawableStateChanged(){super.drawableStateChanged();invalidate();}
    @Override public CharSequence getAccessibilityClassName(){return "android.widget.Button";}

    @Override protected void onDraw(Canvas c){
        if(isSelected()){
            c.drawColor(0x2980ffd7);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xff80ffd7);
            float density=getResources().getDisplayMetrics().density;
            c.drawCircle(getWidth()-7*density,7*density,3*density,paint);
            c.drawRect(0,getHeight()-3*getResources().getDisplayMetrics().density,getWidth(),getHeight(),paint);
        }
        if(isPressed()||isFocused())c.drawColor(0x223bc9ff);
        if(orbit!=null){
            float inset=ring.getStrokeWidth()*1.25f;
            c.drawRoundRect(inset,inset,getWidth()-inset,getHeight()-inset,4*inset,4*inset,ring);
        }
        c.translate(getWidth()/2f,getHeight()/2f);
        float scale=Math.min(getWidth()/60f,getHeight()/44f);
        c.scale(scale,scale);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.2f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(listening?0xff69edbb:0xffb1c7d8);
        switch(icon){
            case SETTINGS:
                c.drawCircle(0,0,9,paint);
                c.drawCircle(0,0,3,paint);
                for(int i=0;i<8;i++){c.drawLine(0,9,0,12,paint);c.rotate(45);}
                break;
            case MIC:
                c.drawRoundRect(-5,-14,5,5,5,5,paint);
                c.drawArc(-10,-10,10,10,0,180,false,paint);
                c.drawLine(0,10,0,15,paint);
                break;
            case STOP:c.drawRoundRect(-9,-9,9,9,2,2,paint);break;
            case COPY:
                c.drawRoundRect(-6,-8,10,11,2,2,paint);
                c.drawLine(-11,-12,4,-12,paint);
                c.drawLine(-11,-12,-11,7,paint);
                break;
            default:drawFlag(c);
        }
    }

    private void drawFlag(Canvas c){
        paint.setStyle(Paint.Style.FILL);
        if(flag==0){
            paint.setColor(0xffda251d);
            c.drawRect(-20,-12,20,12,paint);
            paint.setColor(0xffffff00);
            c.drawPath(star,paint);
        }else if(flag==1){
            paint.setColor(Color.WHITE);
            c.drawRect(-20,-12,20,12,paint);
            paint.setColor(0xff0039a6);
            c.drawRect(-20,-4,20,4,paint);
            paint.setColor(0xffd52b1e);
            c.drawRect(-20,4,20,12,paint);
        }else{
            paint.setTextSize(34);
            paint.setTextAlign(Paint.Align.CENTER);
            c.drawText(LanguageCatalog.FLAGS[flag],0,-(paint.ascent()+paint.descent())/2,paint);
        }
    }
}
