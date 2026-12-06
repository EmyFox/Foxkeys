package com.fox.floatkeys;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.widget.*;
import android.view.Gravity;
final class Ui {
 static final int BG=0xff101319,PANEL=0xff1b202a,KEY=0xff303847,TEXT=0xfff3f5f7,MUTED=0xffaeb8ca,ACCENT=0xffff9a56;
 static int dp(Context c,float n){return Math.round(n*c.getResources().getDisplayMetrics().density);}
 static GradientDrawable shape(Context c,int color,int radius){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(c,radius));return g;}
 static TextView text(Context c,String s,int size,int color){TextView t=new TextView(c);t.setText(s);t.setTextColor(color);t.setTextSize(size);return t;}
 static TextView button(Context c,String s,int color){TextView t=text(c,s,14,TEXT);t.setGravity(Gravity.CENTER);t.setBackground(shape(c,color,9));t.setClickable(true);t.setFocusable(false);return t;}
}