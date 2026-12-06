package com.fox.gtacheats;
import android.inputmethodservice.InputMethodService;import android.view.*;import android.view.inputmethod.*;import android.os.*;import android.widget.*;
public final class CheatIme extends InputMethodService{
 static CheatIme active;private final Handler h=new Handler(Looper.getMainLooper());private int generation;private boolean busy;
 interface Status{void show(String s);}
 public void onCreate(){super.onCreate();active=this;}
 public void onDestroy(){generation++;h.removeCallbacksAndMessages(null);if(active==this)active=null;super.onDestroy();}
 @Override public boolean onEvaluateInputViewShown(){return true;}
 @Override public boolean onEvaluateFullscreenMode(){return false;}
 @Override public boolean onShowInputRequested(int flags,boolean configChange){return true;}
 @Override public View onCreateInputView(){return new CheatPanel(this,()->requestHideSelf(0),false);}
 @Override public void onFinishInput(){generation++;busy=false;super.onFinishInput();}
 static String target(){CheatIme i=active;if(i==null)return "Selecciona FoxKeys III";EditorInfo e=i.getCurrentInputEditorInfo();return e==null||e.packageName==null?"Sin editor activo":e.packageName;}
 static InputConnection connection(CheatIme i){if(i==null)return null;InputConnection c=i.getCurrentInputConnection();if(c!=null)return c;InputBinding b=i.getCurrentInputBinding();return b==null?null:b.getConnection();}
 static boolean available(){return connection(active)!=null;}
 static void openKeyboard(){if(active!=null)active.requestShowSelf(0);}
 static void hideKeyboard(){if(active!=null)active.requestHideSelf(0);}
 static void send(String raw,int delay,boolean textMode,Status status){CheatIme i=active;if(i==null){status.show("Selecciona FoxKeys III en ajustes.");return;}i.start(raw,delay,textMode,status);}
 private void start(String raw,int delay,boolean textMode,Status status){
 if(busy){status.show("Ya hay un código enviándose.");return;}
 String code=raw.toUpperCase(java.util.Locale.ROOT).replaceAll("[^A-Z]","");if(code.length()==0||code.length()>64){status.show("Código inválido.");return;}
 InputConnection c=connection(this);if(c==null){status.show("Sin conexión. Abre el teclado IME y prueba de nuevo.");openKeyboard();return;}
 EditorInfo e=getCurrentInputEditorInfo();if(e!=null&&e.packageName!=null&&!e.packageName.equals(getPackageName())&&!e.packageName.equals("com.rockstar.gta3")&&!e.packageName.toLowerCase(java.util.Locale.ROOT).contains("gta3")){status.show("Abre GTA III antes de enviar. Actual: "+e.packageName);return;}
 int token=++generation;busy=true;step(c,code,0,Math.max(35,delay),textMode,token,status);
 }
 private void step(InputConnection c,String code,int index,int delay,boolean textMode,int token,Status status){
 if(token!=generation)return;
 if(index>=code.length()){busy=false;status.show("Código enviado: "+code+" · verifica el juego");return;}
 if(connection(this)!=c){busy=false;status.show("La conexión cambió; vuelve al juego.");return;}
 boolean ok;try{char ch=code.charAt(index);if(textMode){ok=c.commitText(String.valueOf(ch).toLowerCase(java.util.Locale.ROOT),1);}else{int k=KeyEvent.KEYCODE_A+ch-'A';long now=SystemClock.uptimeMillis();int flags=KeyEvent.FLAG_SOFT_KEYBOARD|KeyEvent.FLAG_KEEP_TOUCH_MODE;boolean down=c.sendKeyEvent(new KeyEvent(now,now,KeyEvent.ACTION_DOWN,k,0,0,KeyCharacterMap.VIRTUAL_KEYBOARD,0,flags,android.view.InputDevice.SOURCE_KEYBOARD));boolean up=c.sendKeyEvent(new KeyEvent(now,SystemClock.uptimeMillis(),KeyEvent.ACTION_UP,k,0,0,KeyCharacterMap.VIRTUAL_KEYBOARD,0,flags,android.view.InputDevice.SOURCE_KEYBOARD));ok=down&&up;}}catch(Exception ex){ok=false;}
 if(!ok){busy=false;status.show("Android rechazó la entrada. Prueba el otro modo.");return;}status.show("Enviando "+(index+1)+"/"+code.length()+" · "+code);h.postDelayed(()->step(c,code,index+1,delay,textMode,token,status),delay);
 }
}