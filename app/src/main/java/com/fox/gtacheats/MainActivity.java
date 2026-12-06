package com.fox.gtacheats;
import android.Manifest;import android.app.Activity;import android.content.*;import android.content.pm.PackageManager;import android.net.Uri;import android.os.*;import android.provider.Settings;import android.view.*;import android.widget.*;
public final class MainActivity extends Activity{
 private LinearLayout body;private TextView status;private EditText pairingPort,code,connectPort;
 public void onCreate(Bundle b){super.onCreate(b);ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.setBackgroundColor(Ui.BG);body=Ui.column(this);body.setPadding(Ui.d(this,18),Ui.d(this,14),Ui.d(this,18),Ui.d(this,20));sc.addView(body);setContentView(sc);if(Build.VERSION.SDK_INT>=30)sc.setOnApplyWindowInsetsListener((v,i)->{android.graphics.Insets in=i.getInsets(WindowInsets.Type.systemBars());v.setPadding(in.left,in.top,in.right,in.bottom);return i;});
 label("FOX / III · UHID",24,Ui.ACCENT);label("Teclado físico virtual · sin Shizuku",17,Ui.TEXT);status=Ui.text(this,LocalAdb.ready()?"ADB conectado":"ADB no conectado",14,Ui.ACCENT);status.setMaxLines(5);Ui.add(body,status,-2);
 label("1. Activa depuración inalámbrica en opciones de desarrollador. Usa pantalla dividida con Ajustes y FoxKeys. Mantén abierto el diálogo de vinculación.",14,Ui.MUTED);
 button("Abrir opciones de desarrollador",()->startActivity(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)));
 pairingPort=field("Puerto del diálogo de vinculación");code=field("Código de seis cifras");button("Vincular",()->{status.setText("Vinculando…");LocalAdb.pair(this,pairingPort.getText().toString(),code.getText().toString().trim(),s->{status.setText(s);code.setText("");});});
 label("2. En la pantalla principal de depuración inalámbrica aparece otro puerto. Escribe ese puerto aquí.",14,Ui.MUTED);
 connectPort=field("Puerto de conexión (no el de vinculación)");connectPort.setText(getPreferences(0).getString("port",""));
 button("Conectar ADB",()->{String p=connectPort.getText().toString();getPreferences(0).edit().putString("port",p).apply();status.setText("Conectando…");LocalAdb.connect(this,p,status::setText);});
 label("3. Activa el teclado físico virtual antes de abrir el juego. Android debe reconocerlo.",14,Ui.MUTED);
 button("Activar teclado UHID",()->{status.setText("Registrando teclado…");LocalAdb.activate(status::setText);});
 button("Permitir ventana flotante",()->startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()))));
 button("Activar burbuja III",()->{if(!Settings.canDrawOverlays(this)){status.setText("Concede permiso de superposición");return;}if(!LocalAdb.keyboardReady()){status.setText("Activa teclado UHID primero");return;}startForegroundService(new Intent(this,FloatService.class));if(Build.VERSION.SDK_INT>=33&&checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},7);});
 button("Abrir GTA III",()->{if(!LocalAdb.keyboardReady()){status.setText("Activa el teclado UHID primero");return;}Intent game=getPackageManager().getLaunchIntentForPackage("com.rockstar.gta3");if(game!=null)startActivity(game);else status.setText("Abre GTA manualmente");});
 button("Cerrar burbuja y desconectar",()->{stopService(new Intent(this,FloatService.class));LocalAdb.disconnect(status::setText);});
 label("Usa una red de confianza. Desactiva depuración inalámbrica al terminar. El permiso ADB es elevado; esta app solo se conecta al teléfono local y registra un teclado virtual. No registra teclas. Guarda una partida aparte.",13,Ui.MUTED);
 }
 private void label(String s,int size,int color){Ui.add(body,Ui.text(this,s,size,color),-2);}
 private void button(String s,Runnable a){Ui.add(body,Ui.button(this,s,a),48);}
 private EditText field(String hint){EditText e=new EditText(this);e.setSingleLine(true);e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);e.setHint(hint);body.addView(e,new LinearLayout.LayoutParams(-1,Ui.d(this,49)));return e;}
}