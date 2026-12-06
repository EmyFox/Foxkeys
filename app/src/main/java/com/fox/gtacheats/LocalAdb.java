package com.fox.gtacheats;
import android.content.Context;
import android.os.*;
import io.github.muntashirakon.adb.AbsAdbConnectionManager;
import io.github.muntashirakon.adb.AdbStream;
import java.io.*;
import java.security.*;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.*;
import java.util.concurrent.*;
import java.math.BigInteger;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
final class LocalAdb{
 private static final ExecutorService worker=Executors.newSingleThreadExecutor();
 private static final Handler main=new Handler(Looper.getMainLooper());
 private static volatile Manager manager;
 private static volatile boolean connected,busy;
 interface Reply{void result(String s);}
 interface Task{String run()throws Exception;}
 static boolean ready(){return connected;}
 static void run(Task task,Reply reply){
  if(busy){reply.result("Ya hay una operación en curso");return;}busy=true;
  worker.execute(()->{String msg;try{msg=task.run();}catch(Throwable e){connected=false;msg=e.getClass().getSimpleName()+": "+String.valueOf(e.getMessage());}finally{busy=false;}String r=msg;main.post(()->reply.result(r));});
 }
 static Manager get(Context c)throws Exception{if(manager==null)manager=new Manager(c.getApplicationContext());return manager;}
 static int port(String raw){int p=Integer.parseInt(raw.trim());if(p<1||p>65535)throw new IllegalArgumentException("Puerto inválido");return p;}
 static void pair(Context c,String p,String code,Reply r){if(!code.matches("[0-9]{6}")){r.result("Escribe el código de seis cifras");return;}run(()->{Manager m=get(c);if(m.isConnected())m.disconnect();connected=false;return m.pair("127.0.0.1",port(p),code)?"Vinculado. Introduce ahora el puerto de conexión (distinto del de vinculación).":"No se pudo vincular";},r);}
 static void connect(Context c,String p,Reply r){run(()->{Manager m=get(c);if(m.isConnected())m.disconnect();connected=m.connect("127.0.0.1",port(p));if(!connected)return "No conectado";String out=shell(m,"id");if(!out.contains("uid=2000")&&!out.contains("uid=0")){m.disconnect();connected=false;return "No se confirmó el permiso shell";}return "ADB conectado · "+out.trim();},r);}
 static void disconnect(Reply r){run(()->{if(manager!=null)manager.disconnect();connected=false;return "Desconectado. Puedes apagar depuración inalámbrica.";},r);}
 static String shell(Manager m,String cmd)throws Exception{
  try(AdbStream stream=m.openStream("shell:"+cmd);InputStream in=stream.openInputStream()){
   ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[1024];int n;while((n=in.read(b))!=-1){out.write(b,0,n);if(out.size()>16384)throw new IOException("Respuesta demasiado grande");}return out.toString("UTF-8");
  }
 }
 static void send(String raw,boolean text,boolean slow,Reply r){
  String code=raw.toUpperCase(Locale.ROOT);if(!code.matches("[A-Z]{1,64}")){r.result("Código inválido");return;}
  run(()->{Manager m=manager;if(m==null||!m.isConnected()){connected=false;return "Conecta ADB desde FoxKeys primero";}
   StringBuilder cmd=new StringBuilder("input keyboard ");
   if(text)cmd.append("text ").append(code.toLowerCase(Locale.ROOT));else{cmd.append("keyevent");for(char ch:code.toCharArray())cmd.append(" ").append(29+ch-'A');}
   if(slow&&!text){cmd.setLength(0);for(char ch:code.toCharArray())cmd.append("input keyboard keyevent ").append(29+ch-'A').append(" && sleep 0.12 && ");cmd.append("true");}
   cmd.append(" && echo FOX_OK");
   String out=shell(m,cmd.toString());return out.contains("FOX_OK")?"ADB ejecutado: "+code+" · verifica GTA":"ADB respondió: "+out.trim();
  },r);
 }
 static final class Manager extends AbsAdbConnectionManager{
  private final PrivateKey key;private final Certificate cert;
  Manager(Context c)throws Exception{
   setApi(Build.VERSION.SDK_INT);setTimeout(12,TimeUnit.SECONDS);
   File k=new File(c.getNoBackupFilesDir(),"adb-private.pk8"),x=new File(c.getNoBackupFilesDir(),"adb-cert.der");
   if(k.exists()&&x.exists()){key=KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(java.nio.file.Files.readAllBytes(k.toPath())));try(InputStream in=new FileInputStream(x)){cert=CertificateFactory.getInstance("X.509").generateCertificate(in);}}
   else{KeyPairGenerator gen=KeyPairGenerator.getInstance("RSA");gen.initialize(2048);KeyPair pair=gen.generateKeyPair();key=pair.getPrivate();X500Name subject=new X500Name("CN=FoxKeys III ADB");long now=System.currentTimeMillis();cert=new JcaX509CertificateConverter().getCertificate(new JcaX509v3CertificateBuilder(subject,new BigInteger(120,new SecureRandom()).add(BigInteger.ONE),new Date(now-86400000L),new Date(now+315360000000L),subject,pair.getPublic()).build(new JcaContentSignerBuilder("SHA256withRSA").build(key)));java.nio.file.Files.write(k.toPath(),key.getEncoded());java.nio.file.Files.write(x.toPath(),cert.getEncoded());}
  }
  @Override protected PrivateKey getPrivateKey(){return key;}
  @Override protected Certificate getCertificate(){return cert;}
  @Override protected String getDeviceName(){return "FoxKeys III";}
 }
}