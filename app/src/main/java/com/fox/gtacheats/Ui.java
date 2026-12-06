package com.fox.gtacheats;
import android.content.Context;import android.graphics.drawable.GradientDrawable;import android.view.Gravity;import android.widget.*;
final class Ui{
 static final int BG=0xff101719,PANEL=0xff1d292c,KEY=0xff314146,TEXT=0xfff4f3ec,MUTED=0xffafbdba,ACCENT=0xffffbe55;
 static int d(Context c,int n){return Math.round(n*c.getResources().getDisplayMetrics().density);}
 static GradientDrawable shape(Context c,int col,int radius){GradientDrawable g=new GradientDrawable();g.setColor(col);g.setCornerRadius(d(c,radius));return g;}
 static TextView text(Context c,String s,int size,int color){TextView t=new TextView(c);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
 static TextView button(Context c,String s,Runnable action){TextView t=text(c,s,14,TEXT);t.setGravity(Gravity.CENTER);t.setPadding(d(c,6),d(c,5),d(c,6),d(c,5));t.setBackground(shape(c,KEY,9));t.setClickable(true);t.setFocusable(false);t.setOnClickListener(v->action.run());return t;}
 static void add(LinearLayout parent,TextView t,int h){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,h<0?h:d(parent.getContext(),h));p.setMargins(0,d(parent.getContext(),3),0,d(parent.getContext(),3));parent.addView(t,p);}
 static LinearLayout column(Context c){LinearLayout l=new LinearLayout(c);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(d(c,8),d(c,8),d(c,8),d(c,8));l.setBackground(shape(c,BG,12));return l;}
}