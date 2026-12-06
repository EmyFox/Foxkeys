package com.fox.gtacheats;
import android.Manifest;import android.app.Activity;import android.content.*;import android.content.pm.PackageManager;import android.net.Uri;import android.os.*;import android.provider.Settings;import android.view.*;import android.view.inputmethod.*;import android.widget.*;
public final class MainActivity extends Activity{
 private LinearLayout body;private TextView status;
 public void onCreate(Bundle b){super.onCreate(b);ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(Ui.BG);body=Ui.column(this);body.setPadding(Ui.d(this,20),Ui.d(this,16),Ui.d(this,20),Ui.d(this,20));scroll.addView(body);setContentView(scroll);if(Build.VERSION.SDK_INT>=30)scroll.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets in=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(in.left,in.top,in.right,in.bottom);return i;});
 Ui.add(body,Ui.text(this,"FOXKEYS / III",15,Ui.ACCENT),-2);Ui.add(body,Ui.text(this,"Trucos en un toque.",29,Ui.TEXT),-2);Ui.add(body,Ui.text(this,"Para GTA III clásico. Sin Shizuku, sin root y sin teclado externo.",15,Ui.MUTED),-2);status=Ui.text(this,"",14,Ui.TEXT);Ui.add(body,status,-2);
 button("1 · Habilitar teclado FoxKeys III",()->startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)));
 button("2 · Elegir FoxKeys III",()->((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker());
 button("3 · Permitir ventana flotante",()->startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()))));
 button("4 · Activar burbuja III",()->{if(!Settings.canDrawOverlays(this)){toast("Primero concede permiso de superposición");return;}startForegroundService(new Intent(this,FloatService.class));if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},7);update();});
 button("5 · Abrir GTA III",()->{Intent game=getPackageManager().getLaunchIntentForPackage("com.rockstar.gta3");if(game!=null)startActivity(game);else toast("Abre tu GTA III manualmente");});
 button("Cerrar burbuja",()->{stopService(new Intent(this,FloatService.class));update();});
 Ui.add(body,Ui.text(this,"Prueba de escritura (toca aquí y usa un truco)",13,Ui.MUTED),-2);EditText edit=new EditText(this);edit.setSingleLine(false);edit.setHint("Prueba");body.addView(edit,new LinearLayout.LayoutParams(-1,Ui.d(this,64)));
 Ui.add(body,Ui.text(this,"Dentro del juego: abre III y pulsa Dinero. Si no hay conexión, pulsa IME para mostrar el teclado del sistema. Prueba el método texto si las teclas no funcionan. Guarda una partida aparte. Cambia a tu teclado habitual cuando termines.",13,Ui.MUTED),-2);
 }
 private void button(String s,Runnable a){Ui.add(body,Ui.button(this,s,a),48);}
 private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 private void update(){if(status==null)return;String id=Settings.Secure.getString(getContentResolver(),Settings.Secure.DEFAULT_INPUT_METHOD);status.setText("Teclado seleccionado: "+(id!=null&&id.startsWith(getPackageName()+"/")?"sí":"no")+"\nSuperposición: "+(Settings.canDrawOverlays(this)?"sí":"no"));}
 @Override protected void onResume(){super.onResume();update();}
}