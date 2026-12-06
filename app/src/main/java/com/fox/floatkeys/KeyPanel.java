package com.fox.floatkeys;
import android.content.Context;
import android.view.KeyEvent;
import android.widget.*;
import java.util.Locale;
final class KeyPanel extends LinearLayout {
 interface Sink{boolean send(int code,String text,int mods);}
 private final Sink sink;
 private boolean shift,ctrl,alt,functions;
 KeyPanel(Context c,Sink sink){super(c);this.sink=sink;setOrientation(VERTICAL);setPadding(d(4),d(4),d(4),d(4));setBackground(Ui.shape(c,Ui.PANEL,12));rebuild();}
 private int d(int n){return Ui.dp(getContext(),n);}
 private LinearLayout row(){LinearLayout r=new LinearLayout(getContext());addView(r,new LayoutParams(-1,-2));return r;}
 private TextView key(LinearLayout r,String label,float weight,Runnable action){TextView v=Ui.button(getContext(),label,Ui.KEY);v.setTextSize(12);v.setContentDescription(label);LayoutParams p=new LayoutParams(0,d(38),weight);p.setMargins(d(2),d(2),d(2),d(2));r.addView(v,p);v.setOnClickListener(w->action.run());return v;}
 private void emit(int code,String text){int m=(shift?KeyEvent.META_SHIFT_ON|KeyEvent.META_SHIFT_LEFT_ON:0)|(ctrl?KeyEvent.META_CTRL_ON|KeyEvent.META_CTRL_LEFT_ON:0)|(alt?KeyEvent.META_ALT_ON|KeyEvent.META_ALT_LEFT_ON:0);sink.send(code,text,m);if(shift||ctrl||alt){shift=ctrl=alt=false;rebuild();}}
 private void special(LinearLayout r,String s,int c,float w){key(r,s,w,()->emit(c,null));}
 private void letters(LinearLayout r,String letters){for(char ch:letters.toCharArray()){String s=String.valueOf(shift?Character.toUpperCase(ch):ch);int code=ch=='ñ'?KeyEvent.KEYCODE_UNKNOWN:KeyEvent.KEYCODE_A+ch-'a';key(r,s,1,()->emit(code,s));}}
 private void rebuild(){removeAllViews();LinearLayout r=row();special(r,"Esc",KeyEvent.KEYCODE_ESCAPE,1);special(r,"Tab",KeyEvent.KEYCODE_TAB,1);key(r,functions?"ABC":"F1–12",1.5f,()->{functions=!functions;rebuild();});special(r,"Supr",KeyEvent.KEYCODE_FORWARD_DEL,1);special(r,"⌫",KeyEvent.KEYCODE_DEL,1);
 if(functions){for(int j=0;j<2;j++){r=row();for(int i=1+j*6;i<=6+j*6;i++)special(r,"F"+i,KeyEvent.KEYCODE_F1+i-1,1);}}
 else{r=row();String symbols=")!@#$%^&*(";for(char ch:"1234567890".toCharArray()){int n=ch-'0';String s=shift?String.valueOf(symbols.charAt(n)):String.valueOf(ch);key(r,s,1,()->emit(KeyEvent.KEYCODE_0+n,s));}letters(row(),"qwertyuiop");letters(row(),"asdfghjklñ");letters(row(),"zxcvbnm");r=row();key(r,",",1,()->emit(KeyEvent.KEYCODE_COMMA,","));key(r,".",1,()->emit(KeyEvent.KEYCODE_PERIOD,"."));key(r,"-",1,()->emit(KeyEvent.KEYCODE_MINUS,"-"));key(r,"/",1,()->emit(KeyEvent.KEYCODE_SLASH,"/"));key(r,"Espacio",3,()->emit(KeyEvent.KEYCODE_SPACE," "));special(r,"↵",KeyEvent.KEYCODE_ENTER,1);}
 r=row();TextView s=key(r,"Shift",1.4f,()->{shift=!shift;rebuild();});TextView c=key(r,"Ctrl",1,()->{ctrl=!ctrl;rebuild();});TextView a=key(r,"Alt",1,()->{alt=!alt;rebuild();});if(shift)s.setBackground(Ui.shape(getContext(),0xffa65b31,9));if(ctrl)c.setBackground(Ui.shape(getContext(),0xffa65b31,9));if(alt)a.setBackground(Ui.shape(getContext(),0xffa65b31,9));special(r,"←",KeyEvent.KEYCODE_DPAD_LEFT,1);special(r,"↑",KeyEvent.KEYCODE_DPAD_UP,1);special(r,"↓",KeyEvent.KEYCODE_DPAD_DOWN,1);special(r,"→",KeyEvent.KEYCODE_DPAD_RIGHT,1);
 }
}