package com.fox.floatkeys;
import android.app.*;
import android.content.*;
import android.content.res.Configuration;
import android.graphics.PixelFormat;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.ArrayList;
public final class OverlayService extends Service {
 static boolean running;private WindowManager wm;private WindowManager.LayoutParams lp;private View root;private TextView state;private boolean global,expanded;private int preferredWidth=340;
 private final Handler handler=new Handler(Looper.getMainLooper());
 private final Runnable refresh=new Runnable(){public void run(){if(state!=null)state.setText(modeStatus());handler.postDelayed(this,1500);}};
 private int d(int n){return Ui.dp(this,n);}
 public IBinder onBind(Intent i){return null;}
 public void onCreate(){super.onCreate();wm=(WindowManager)getSystemService(WINDOW_SERVICE);getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel("keys","Teclado flotante",NotificationManager.IMPORTANCE_LOW));}
 public int onStartCommand(Intent i,int flags,int id){
 if(i!=null&&"stop".equals(i.getAction())){stopSelf();return START_NOT_STICKY;}
 PendingIntent close=PendingIntent.getService(this,2,new Intent(this,OverlayService.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
 PendingIntent open=PendingIntent.getActivity(this,1,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
 Notification n=new Notification.Builder(this,"keys").setSmallIcon(R.drawable.ic_keys).setContentTitle("FoxKeys activo").setContentText("Toca la burbuja para abrir el teclado").setContentIntent(open).setOngoing(true).addAction(new Notification.Action.Builder(android.graphics.drawable.Icon.createWithResource(this,R.drawable.ic_keys),"Cerrar",close).build()).build();
 startForeground(11,n);if(!Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY;}
 if(i!=null)global=i.getBooleanExtra("global",false);if(global)GlobalBridge.connect(this);else GlobalBridge.disconnect();
 if(lp==null){lp=new WindowManager.LayoutParams(-2,-2,WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);lp.gravity=Gravity.TOP|Gravity.LEFT;lp.x=d(12);lp.y=d(180);}
 running=true;render();handler.removeCallbacks(refresh);handler.post(refresh);return START_NOT_STICKY;
 }
 private int sw(){return Build.VERSION.SDK_INT>=30?wm.getCurrentWindowMetrics().getBounds().width():getResources().getDisplayMetrics().widthPixels;}
 private int sh(){return Build.VERSION.SDK_INT>=30?wm.getCurrentWindowMetrics().getBounds().height():getResources().getDisplayMetrics().heightPixels;}
 private int width(){return Math.min(d(preferredWidth),sw()-d(12));}
 private void clamp(){int rw=lp.width>0?lp.width:d(56);int rh=root==null?d(56):Math.max(d(56),root.getHeight());lp.x=Math.max(0,Math.min(lp.x,sw()-rw));lp.y=Math.max(0,Math.min(lp.y,sh()-rh-d(48)));}
 private void render(){if(root!=null){try{wm.removeView(root);}catch(Exception ignored){}root=null;}state=null;
 if(!expanded){TextView b=Ui.button(this,"⌨",Ui.ACCENT);b.setTextColor(Ui.BG);b.setTextSize(26);b.setContentDescription("Abrir teclado flotante");root=b;lp.width=d(54);lp.height=d(54);drag(b,()->{expanded=true;render();});}
 else{LinearLayout p=new LinearLayout(this);p.setOrientation(LinearLayout.VERTICAL);p.setBackground(Ui.shape(this,Ui.BG,14));p.setPadding(d(5),d(5),d(5),d(5));root=p;lp.width=width();lp.height=-2;
 LinearLayout bar=new LinearLayout(this);p.addView(bar,new LinearLayout.LayoutParams(-1,d(36)));TextView handle=Ui.button(this,"⋮⋮ FOXKEYS",Ui.PANEL);handle.setTextColor(Ui.ACCENT);bar.addView(handle,new LinearLayout.LayoutParams(0,-1,1));drag(handle,()->{});top(bar,"−",()->resize(-30));top(bar,"+",()->resize(30));top(bar,"▁",()->{expanded=false;render();});top(bar,"×",()->stopSelf());state=Ui.text(this,modeStatus(),11,Ui.MUTED);p.addView(state);p.addView(new KeyPanel(this,this::send));}
 clamp();try{wm.addView(root,lp);View v=root;v.post(()->{if(root==v){clamp();try{wm.updateViewLayout(v,lp);}catch(Exception ignored){}}});}catch(Exception e){stopSelf();}
 }
 private void top(LinearLayout bar,String s,Runnable action){TextView b=Ui.button(this,s,Ui.KEY);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(d(33),-1);p.leftMargin=d(3);bar.addView(b,p);b.setOnClickListener(v->action.run());}
 private void resize(int delta){preferredWidth=Math.max(240,Math.min(620,preferredWidth+delta));lp.width=width();clamp();try{wm.updateViewLayout(root,lp);}catch(Exception ignored){}}
 private void drag(View v,Runnable tap){v.setOnTouchListener(new View.OnTouchListener(){float x,y;int sx,sy;boolean moved;public boolean onTouch(View view,MotionEvent e){switch(e.getActionMasked()){case MotionEvent.ACTION_DOWN:x=e.getRawX();y=e.getRawY();sx=lp.x;sy=lp.y;moved=false;return true;case MotionEvent.ACTION_MOVE:float dx=e.getRawX()-x,dy=e.getRawY()-y;if(Math.abs(dx)+Math.abs(dy)>d(6))moved=true;if(moved){lp.x=sx+(int)dx;lp.y=sy+(int)dy;clamp();try{wm.updateViewLayout(root,lp);}catch(Exception ignored){}}return true;case MotionEvent.ACTION_UP:if(!moved){view.performClick();tap.run();}return true;case MotionEvent.ACTION_CANCEL:return true;default:return true;}}});}
 private String modeStatus(){return global?(GlobalBridge.ready()?"GLOBAL · Shizuku conectado":"GLOBAL · esperando Shizuku"):(FoxIme.available()?"NORMAL · entrada disponible":"NORMAL · selecciona FoxKeys y un campo de texto");}
 private void message(String s){if(state!=null)state.setText(s);}
 private boolean send(int code,String text,int mods){if(!global){boolean ok=FoxIme.send(code,text,mods);if(!ok)message("Sin entrada activa");return ok;}if(!GlobalBridge.ready()){GlobalBridge.connect(this);message("Conecta Shizuku");return false;}if(!GlobalKeyService.allowed(code)){message("Tecla no admitida");return false;}
 ArrayList<Integer> list=new ArrayList<>();if((mods&KeyEvent.META_CTRL_ON)!=0)list.add(KeyEvent.KEYCODE_CTRL_LEFT);if((mods&KeyEvent.META_ALT_ON)!=0)list.add(KeyEvent.KEYCODE_ALT_LEFT);if((mods&KeyEvent.META_SHIFT_ON)!=0)list.add(KeyEvent.KEYCODE_SHIFT_LEFT);list.add(code);int[] keys=new int[list.size()];for(int j=0;j<keys.length;j++)keys[j]=list.get(j);GlobalBridge.tap(keys,ok->{if(!ok)message("El sistema rechazó la tecla");});return true;}
 public void onConfigurationChanged(Configuration c){super.onConfigurationChanged(c);if(root!=null)render();}
 public void onDestroy(){handler.removeCallbacks(refresh);if(root!=null)try{wm.removeView(root);}catch(Exception ignored){}root=null;GlobalBridge.disconnect();running=false;stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
}