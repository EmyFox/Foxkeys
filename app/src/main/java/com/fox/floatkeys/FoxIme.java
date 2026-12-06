package com.fox.floatkeys;
import android.inputmethodservice.InputMethodService;
import android.view.*;
import android.view.inputmethod.*;
import android.os.SystemClock;
public final class FoxIme extends InputMethodService {
 static FoxIme active;
 public void onCreate(){super.onCreate();active=this;}
 public void onDestroy(){if(active==this)active=null;super.onDestroy();}
 public View onCreateInputView(){return new KeyPanel(this,FoxIme::send);}
 static boolean available(){return active!=null&&active.getCurrentInputConnection()!=null;}
 static boolean send(int code,String text,int mods){FoxIme ime=active;if(ime==null)return false;InputConnection ic=ime.getCurrentInputConnection();if(ic==null)return false;try{
 if(text!=null&&(mods&(KeyEvent.META_CTRL_ON|KeyEvent.META_ALT_ON))==0)return ic.commitText(text,1);
 if(code==KeyEvent.KEYCODE_DEL&&mods==0)return ic.deleteSurroundingTextInCodePoints(1,0)||ic.deleteSurroundingText(1,0);
 long now=SystemClock.uptimeMillis();boolean down=ic.sendKeyEvent(new KeyEvent(now,now,KeyEvent.ACTION_DOWN,code,0,mods));boolean up=ic.sendKeyEvent(new KeyEvent(now,SystemClock.uptimeMillis(),KeyEvent.ACTION_UP,code,0,mods));return down&&up;
 }catch(Exception e){return false;}}
}