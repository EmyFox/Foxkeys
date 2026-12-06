package com.fox.floatkeys;
import android.view.KeyEvent;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;
public final class GlobalKeyService extends IGlobalKeys.Stub {
 public GlobalKeyService(){}
 public boolean tap(int[] codes){
 if(codes==null||codes.length<1||codes.length>4)return false;
 ArrayList<String> cmd=new ArrayList<>();
 cmd.add("/system/bin/input");cmd.add(codes.length==1?"keyevent":"keycombination");
 for(int c:codes){if(!allowed(c))return false;cmd.add(Integer.toString(c));}
 Process p=null;try{p=new ProcessBuilder(cmd).redirectErrorStream(true).start();if(!p.waitFor(2,TimeUnit.SECONDS)){p.destroyForcibly();return false;}return p.exitValue()==0;}catch(Exception e){if(p!=null)p.destroy();return false;}
 }
 static boolean allowed(int c){return(c>=KeyEvent.KEYCODE_A&&c<=KeyEvent.KEYCODE_Z)||(c>=KeyEvent.KEYCODE_0&&c<=KeyEvent.KEYCODE_9)||(c>=KeyEvent.KEYCODE_F1&&c<=KeyEvent.KEYCODE_F12)||(c>=KeyEvent.KEYCODE_DPAD_UP&&c<=KeyEvent.KEYCODE_DPAD_RIGHT)||c==KeyEvent.KEYCODE_SPACE||c==KeyEvent.KEYCODE_ENTER||c==KeyEvent.KEYCODE_DEL||c==KeyEvent.KEYCODE_FORWARD_DEL||c==KeyEvent.KEYCODE_TAB||c==KeyEvent.KEYCODE_ESCAPE||c==KeyEvent.KEYCODE_SHIFT_LEFT||c==KeyEvent.KEYCODE_CTRL_LEFT||c==KeyEvent.KEYCODE_ALT_LEFT||c==KeyEvent.KEYCODE_COMMA||c==KeyEvent.KEYCODE_PERIOD||c==KeyEvent.KEYCODE_MINUS||c==KeyEvent.KEYCODE_SLASH;}
 public void destroy(){System.exit(0);}
}