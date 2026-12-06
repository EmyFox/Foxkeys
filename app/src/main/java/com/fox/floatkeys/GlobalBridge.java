package com.fox.floatkeys;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.*;
import java.util.concurrent.*;
import rikka.shizuku.Shizuku;
final class GlobalBridge {
 private static volatile IGlobalKeys remote;
 private static boolean binding;
 private static Shizuku.UserServiceArgs args;
 private static final ExecutorService worker=new ThreadPoolExecutor(1,1,0L,TimeUnit.MILLISECONDS,new ArrayBlockingQueue<>(12));
 private static final ServiceConnection connection=new ServiceConnection(){
 public void onServiceConnected(ComponentName n,IBinder b){remote=IGlobalKeys.Stub.asInterface(b);binding=false;}
 public void onServiceDisconnected(ComponentName n){remote=null;binding=false;}
 };
 static boolean permitted(){try{return Shizuku.pingBinder()&&!Shizuku.isPreV11()&&Shizuku.checkSelfPermission()==PackageManager.PERMISSION_GRANTED;}catch(Exception e){return false;}}
 static boolean ready(){IGlobalKeys r=remote;return permitted()&&r!=null&&r.asBinder().isBinderAlive();}
 static void connect(Context c){if(!permitted()||ready()||binding)return;try{args=new Shizuku.UserServiceArgs(new ComponentName(c,GlobalKeyService.class)).daemon(false).processNameSuffix("keys").version(1);binding=true;Shizuku.bindUserService(args,connection);new Handler(Looper.getMainLooper()).postDelayed(()->binding=false,5000);}catch(Exception e){binding=false;}}
 static void disconnect(){remote=null;binding=false;if(args!=null)try{Shizuku.unbindUserService(args,connection,true);}catch(Exception ignored){}finally{args=null;}}
 interface Result{void done(boolean ok);}
 static void tap(int[] keys,Result callback){Handler h=new Handler(Looper.getMainLooper());try{worker.execute(()->{boolean ok=false;try{IGlobalKeys r=remote;if(r!=null&&permitted())ok=r.tap(keys);}catch(Exception ignored){}boolean result=ok;h.post(()->callback.done(result));});}catch(RejectedExecutionException e){callback.done(false);}}
}