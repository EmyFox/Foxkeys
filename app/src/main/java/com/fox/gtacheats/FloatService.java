package com.fox.gtacheats;
import android.app.*;import android.content.*;import android.graphics.PixelFormat;import android.os.*;import android.provider.Settings;import android.view.*;import android.widget.*;
public final class FloatService extends Service{
 private WindowManager wm;private WindowManager.LayoutParams p;private View view;private boolean expanded;
 private int d(int n){return Ui.d(this,n);}
 public IBinder onBind(Intent i){return null;}
 public void onCreate(){super.onCreate();wm=(WindowManager)getSystemService(WINDOW_SERVICE);getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel("iii","FoxKeys III",NotificationManager.IMPORTANCE_LOW));}
 public int onStartCommand(Intent i,int flags,int id){if(i!=null&&"stop".equals(i.getAction())){stopSelf();return START_NOT_STICKY;}PendingIntent stop=PendingIntent.getService(this,1,new Intent(this,FloatService.class).setAction("stop"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
 PendingIntent open=PendingIntent.getActivity(this,2,new Intent(this,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
 startForeground(32,new Notification.Builder(this,"iii").setSmallIcon(R.drawable.ic_keys).setContentTitle("FoxKeys III activo").setContentText("Pulsa la burbuja en GTA III").setOngoing(true).setContentIntent(open).addAction(new Notification.Action.Builder(android.graphics.drawable.Icon.createWithResource(this,R.drawable.ic_keys),"Cerrar",stop).build()).build());
 if(!Settings.canDrawOverlays(this)){stopSelf();return START_NOT_STICKY;}if(p==null){p=new WindowManager.LayoutParams(d(48),d(48),WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,PixelFormat.TRANSLUCENT);p.gravity=Gravity.TOP|Gravity.LEFT;p.x=d(16);p.y=d(95);}render();return START_NOT_STICKY;}
 private int w(){return Build.VERSION.SDK_INT>=30?wm.getCurrentWindowMetrics().getBounds().width():getResources().getDisplayMetrics().widthPixels;}
 private int height(){return Build.VERSION.SDK_INT>=30?wm.getCurrentWindowMetrics().getBounds().height():getResources().getDisplayMetrics().heightPixels;}
 private void clamp(){p.x=Math.max(0,Math.min(p.x,w()-p.width));p.y=Math.max(0,Math.min(p.y,height()-Math.max(d(48),view==null?0:view.getHeight())-d(24)));}
 private void render(){if(view!=null)try{wm.removeView(view);}catch(Exception ignored){}view=null;
 if(expanded){p.width=Math.min(d(340),w()-d(16));p.height=-2;view=new CheatPanel(this,()->{expanded=false;render();},true);}
 else{p.width=d(48);p.height=d(48);TextView b=Ui.button(this,"III",()->{});b.setTextSize(20);b.setTextColor(Ui.BG);b.setBackground(Ui.shape(this,Ui.ACCENT,22));view=b;b.setOnTouchListener(new View.OnTouchListener(){float x,y;int sx,sy;boolean moved;public boolean onTouch(View v,MotionEvent e){switch(e.getActionMasked()){case MotionEvent.ACTION_DOWN:x=e.getRawX();y=e.getRawY();sx=p.x;sy=p.y;moved=false;return true;case MotionEvent.ACTION_MOVE:float dx=e.getRawX()-x,dy=e.getRawY()-y;if(Math.abs(dx)+Math.abs(dy)>d(6))moved=true;if(moved){p.x=sx+(int)dx;p.y=sy+(int)dy;clamp();try{wm.updateViewLayout(view,p);}catch(Exception ignored){}}return true;case MotionEvent.ACTION_UP:if(!moved){v.performClick();expanded=true;render();}return true;default:return true;}}});}
 clamp();try{wm.addView(view,p);View current=view;current.post(()->{if(view==current){clamp();try{wm.updateViewLayout(current,p);}catch(Exception ignored){}}});}catch(Exception ex){stopSelf();}}
 @Override public void onConfigurationChanged(android.content.res.Configuration c){super.onConfigurationChanged(c);if(p!=null)render();}
 public void onDestroy(){if(view!=null)try{wm.removeView(view);}catch(Exception ignored){}view=null;stopForeground(STOP_FOREGROUND_REMOVE);super.onDestroy();}
}