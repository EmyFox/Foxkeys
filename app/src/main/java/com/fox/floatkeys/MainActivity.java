package com.fox.floatkeys;
import android.Manifest;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import rikka.shizuku.Shizuku;
public final class MainActivity extends Activity {
 private TextView status;private LinearLayout content;
 private final Handler handler=new Handler(Looper.getMainLooper());
 private final Runnable refresh=new Runnable(){public void run(){update();handler.postDelayed(this,1000);}};
 private final Shizuku.OnRequestPermissionResultListener permission=(request,result)->{if(request==42&&result==PackageManager.PERMISSION_GRANTED)GlobalBridge.connect(this);update();};
 private int d(int n){return Ui.dp(this,n);}
 public void onCreate(Bundle b){super.onCreate(b);Shizuku.addRequestPermissionResultListener(permission);
 ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(Ui.BG);content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(d(20),d(20),d(20),d(24));scroll.addView(content);setContentView(scroll);
 if(Build.VERSION.SDK_INT>=30)scroll.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets bars=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return i;});
 label("FOX / KEYS",13,Ui.ACCENT);label("Tu teclado, donde quieras.",28,Ui.TEXT);label("Abre una burbuja sin perder el foco de la aplicación.",15,Ui.MUTED);status=label("",14,Ui.TEXT);
 label("01 · Permiso de ventana",17,Ui.TEXT);button("Permitir mostrar sobre otras apps",()->startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()))));
 label("02 · Modo de entrada",17,Ui.TEXT);
 RadioGroup modes=new RadioGroup(this);RadioButton normal=new RadioButton(this);normal.setId(101);normal.setText("Normal · campos de texto");RadioButton global=new RadioButton(this);global.setId(102);global.setText("Global · Shizuku");modes.addView(normal);modes.addView(global);content.addView(modes);modes.check(getPreferences(0).getBoolean("global",false)?102:101);modes.setOnCheckedChangeListener((g,id)->{getPreferences(0).edit().putBoolean("global",id==102).apply();update();});
 button("Habilitar FoxKeys como teclado",()->startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
 button("Seleccionar FoxKeys",()->((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker());
 button("Autorizar / conectar Shizuku",()->{try{if(!Shizuku.pingBinder()){toast("Instala e inicia Shizuku");return;}if(Shizuku.isPreV11()){toast("Actualiza Shizuku");return;}if(GlobalBridge.permitted())GlobalBridge.connect(this);else Shizuku.requestPermission(42);}catch(Exception e){toast("Shizuku no disponible");}});
 button("Obtener Shizuku",()->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://shizuku.rikka.app/download/"))));
 label("03 · Control flotante",17,Ui.TEXT);button("Activar / actualizar burbuja",()->{if(!Settings.canDrawOverlays(this)){toast("Concede permiso de ventana");return;}boolean g=getPreferences(0).getBoolean("global",false);if(g&&!GlobalBridge.permitted()){toast("Autoriza Shizuku primero");return;}if(g)GlobalBridge.connect(this);startForegroundService(new Intent(this,OverlayService.class).putExtra("global",g));if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},43);});
 button("Cerrar burbuja",()->stopService(new Intent(this,OverlayService.class)));EditText test=new EditText(this);test.setHint("Campo de prueba");content.addView(test,new LinearLayout.LayoutParams(-1,-2));label("Modo global: pulsaciones individuales. No garantiza compatibilidad con juegos. No registra teclas.",13,Ui.MUTED);
 }
 private TextView label(String s,int size,int color){TextView t=Ui.text(this,s,size,color);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=d(12);p.bottomMargin=d(5);content.addView(t,p);return t;}
 private void button(String s,Runnable r){TextView v=Ui.button(this,s,Ui.KEY);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,d(48));p.topMargin=d(7);content.addView(v,p);v.setOnClickListener(w->r.run());}
 private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
 private void update(){if(status==null)return;status.setText("Ventana: "+(Settings.canDrawOverlays(this)?"permitida":"pendiente")+"\nShizuku: "+(GlobalBridge.ready()?"conectado":GlobalBridge.permitted()?"autorizado":"no autorizado")+"\nBurbuja: "+(OverlayService.running?"activa":"apagada"));}
 protected void onResume(){super.onResume();handler.removeCallbacks(refresh);handler.post(refresh);}
 protected void onPause(){handler.removeCallbacks(refresh);super.onPause();}
 protected void onDestroy(){handler.removeCallbacks(refresh);Shizuku.removeRequestPermissionResultListener(permission);super.onDestroy();}
}