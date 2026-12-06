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
 private static volatile boolean connected,busy,hidReady;
 private static Context appContext;
 private static AdbStream hidStream;
 private static OutputStream hidOut;
 private static BlockingQueue<String> hidReplies;
 interface Reply{void result(String s);}
 interface Task{String run()throws Exception;}
 static boolean ready(){return connected;}
 static boolean keyboardReady(){return connected&&hidReady&&deviceVisible();}
 private static boolean deviceVisible(){for(int id:android.view.InputDevice.getDeviceIds()){android.view.InputDevice d=android.view.InputDevice.getDevice(id);if(d!=null&&"FoxKeys III UHID".equals(d.getName())&&d.getKeyboardType()==android.view.InputDevice.KEYBOARD_TYPE_ALPHABETIC)return true;}return false;}
 static void run(Task task,Reply reply){
  if(busy){reply.result("Ya hay una operación en curso");return;}busy=true;
  worker.execute(()->{String msg;try{msg=task.run();}catch(Throwable e){msg=shortError(e.getClass().getSimpleName()+": "+String.valueOf(e.getMessage()));}finally{busy=false;}String r=msg;main.post(()->reply.result(r));});
 }
 static Manager get(Context c)throws Exception{appContext=c.getApplicationContext();if(manager==null)manager=new Manager(appContext);return manager;}
 static int port(String raw){int p=Integer.parseInt(raw.trim());if(p<1||p>65535)throw new IllegalArgumentException("Puerto inválido");return p;}
 static void pair(Context c,String p,String code,Reply r){if(!code.matches("[0-9]{6}")){r.result("Escribe el código de seis cifras");return;}run(()->{Manager m=get(c);closeKeyboard();if(m.isConnected())m.disconnect();connected=false;return m.pair("127.0.0.1",port(p),code)?"Vinculado. Introduce ahora el puerto de conexión (distinto del de vinculación).":"No se pudo vincular";},r);}
 static void connect(Context c,String p,Reply r){run(()->{Manager m=get(c);closeKeyboard();if(m.isConnected())m.disconnect();connected=m.connect("127.0.0.1",port(p));if(!connected)return "No conectado";String out=shell(m,"id");if(!out.contains("uid=2000")&&!out.contains("uid=0")){m.disconnect();connected=false;return "No se confirmó el permiso shell";}return "ADB conectado · pulsa Activar teclado UHID";},r);}
 static void disconnect(Reply r){run(()->{closeKeyboard();if(manager!=null)manager.disconnect();connected=false;return "Desconectado. Puedes apagar depuración inalámbrica.";},r);}
 static String shell(Manager m,String cmd)throws Exception{
  try(AdbStream stream=m.openStream("shell:"+cmd);InputStream in=stream.openInputStream()){
   ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[1024];int n;while((n=in.read(b))!=-1){out.write(b,0,n);if(out.size()>16384)throw new IOException("Respuesta demasiado grande");}return out.toString("UTF-8");
  }
 }
 static String shortError(String s){if(s==null)return "Error desconocido";String t=s.trim().replaceAll("\\s+"," ");return t.length()>170?t.substring(0,170)+"…":t;}
 static void closeKeyboard(){hidReady=false;AdbStream old=hidStream;OutputStream o=hidOut;hidOut=null;hidStream=null;hidReplies=null;if(o!=null)try{o.write("QUIT\n".getBytes(java.nio.charset.StandardCharsets.US_ASCII));o.flush();}catch(Exception ignored){}if(old!=null)try{old.close();}catch(Exception ignored){}}
 static String awaitReply(BlockingQueue<String> q,String prefix,int seconds)throws Exception{
  long end=SystemClock.elapsedRealtime()+seconds*1000L;
  while(SystemClock.elapsedRealtime()<end){String line=q.poll(Math.max(1,end-SystemClock.elapsedRealtime()),TimeUnit.MILLISECONDS);if(line==null)break;if(line.startsWith(prefix))return line;if(line.startsWith("FOX_ERR")||line.equals("FOX_CLOSED"))throw new IOException(line);}
  throw new IOException("Sin respuesta del teclado UHID");
 }
 static String deploy(Manager m)throws Exception{
  String temp=shell(m,"mktemp -d /data/local/tmp/foxkeys.XXXXXXXX").trim();
  if(!temp.matches("/data/local/tmp/foxkeys\\.[A-Za-z0-9]+"))throw new IOException("No se pudo crear directorio temporal: "+shortError(temp));
  String bin=temp+"/foxhid";
  try{
   byte[] bytes;try(InputStream in=appContext.getAssets().open("foxhid");ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);bytes=out.toByteArray();}
   String data=android.util.Base64.encodeToString(bytes,android.util.Base64.NO_WRAP);
   for(int i=0;i<data.length();i+=1800){
    String part=data.substring(i,Math.min(i+1800,data.length()));
    String result=shell(m,"printf '%s' '"+part+"' "+(i==0?">":">>")+" "+temp+"/payload && echo FOX_CHUNK");
    if(!result.contains("FOX_CHUNK"))throw new IOException("No se pudo copiar el teclado");
   }
   String done=shell(m,"base64 -d "+temp+"/payload > "+bin+" && chmod 700 "+bin+" && rm "+temp+"/payload && echo FOX_BINARY");
   if(!done.contains("FOX_BINARY"))throw new IOException("No se pudo preparar el teclado");
   return bin;
  }catch(Exception e){try{shell(m,"rm -f "+bin+" "+temp+"/payload; rmdir "+temp);}catch(Exception ignored){}throw e;}
 }
 static void activate(Reply r){run(()->{
  Manager m=manager;if(m==null||!m.isConnected()){connected=false;return "Conecta ADB primero";}
  if(keyboardReady())return "Teclado físico virtual ya reconocido por Android";
  closeKeyboard();String bin=deploy(m);String dir=bin.substring(0,bin.lastIndexOf('/'));
  try{
   AdbStream stream=m.openStream("exec:"+bin+" 2>&1");hidStream=stream;hidOut=stream.openOutputStream();BlockingQueue<String> q=new LinkedBlockingQueue<>(128);hidReplies=q;
   Thread reader=new Thread(()->{try(BufferedReader br=new BufferedReader(new InputStreamReader(stream.openInputStream(),java.nio.charset.StandardCharsets.UTF_8))){String line;while((line=br.readLine())!=null){if(line.startsWith("FOX_"))q.offer(line);}}catch(Exception ignored){}finally{q.offer("FOX_CLOSED");}},"fox-hid-reader");reader.setDaemon(true);reader.start();
   awaitReply(q,"FOX_READY",15);
   long until=SystemClock.elapsedRealtime()+5000;while(!deviceVisible()&&SystemClock.elapsedRealtime()<until)Thread.sleep(150);
   if(!deviceVisible())throw new IOException("El kernel inició UHID, pero Android no mostró un teclado alfabético");
   hidReady=true;return "Teclado físico virtual reconocido por Android. Abre GTA III.";
  }catch(Exception e){closeKeyboard();return shortError(e.getMessage());}
  finally{try{shell(m,"rm -f "+bin+"; rmdir "+dir);}catch(Exception ignored){}}
 },r);}
 static void send(String raw,boolean ignored,boolean slow,Reply r){
  String code=raw.toUpperCase(Locale.ROOT);if(!code.matches("[A-Z]{1,64}")){r.result("Código inválido");return;}
  run(()->{if(!keyboardReady()||hidOut==null||hidReplies==null)return "Activa el teclado UHID desde FoxKeys primero";
   try{hidOut.write(((slow?150:80)+" "+code+"\n").getBytes(java.nio.charset.StandardCharsets.US_ASCII));hidOut.flush();awaitReply(hidReplies,"FOX_SENT "+code,Math.max(10,code.length()+4));return "UHID: "+code+" · verifica GTA";}
   catch(Exception e){closeKeyboard();return shortError(e.getMessage());}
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