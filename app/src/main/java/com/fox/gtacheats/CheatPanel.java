package com.fox.gtacheats;
import android.content.Context;import android.widget.*;import android.view.*;
final class CheatPanel extends LinearLayout{
 private TextView status,buffer;private final StringBuilder typed=new StringBuilder();private boolean manual, textMode,slow;private final Runnable close;private final boolean floating;
 CheatPanel(Context c,Runnable close,boolean floating){super(c);this.close=close;this.floating=floating;setOrientation(VERTICAL);setPadding(Ui.d(c,7),Ui.d(c,5),Ui.d(c,7),Ui.d(c,6));setBackground(Ui.shape(c,Ui.BG,12));draw();}
 private int d(int n){return Ui.d(getContext(),n);}
 private LinearLayout row(){LinearLayout r=new LinearLayout(getContext());addView(r,new LayoutParams(-1,-2));return r;}
 private void btn(LinearLayout r,String s,Runnable action){TextView t=Ui.button(getContext(),s,action);LayoutParams p=new LayoutParams(0,d(36),1);p.setMargins(d(2),d(2),d(2),d(2));r.addView(t,p);}
 private void status(String s){if(status!=null)status.setText(s);}
 private void send(String s){CheatIme.send(s,slow?150:65,textMode,this::status);}
 private void draw(){removeAllViews();Context c=getContext();LinearLayout top=row();TextView title=Ui.text(c,"FOX / III",17,Ui.ACCENT);top.addView(title,new LayoutParams(0,d(36),1));btn(top,manual?"Trucos":"ABC",()->{manual=!manual;draw();});if(floating)btn(top,"IME",()->{close.run();CheatIme.openKeyboard();});btn(top,"Cerrar",close);
 status=Ui.text(c,CheatIme.available()?"Conexión activa · "+CheatIme.target():CheatIme.target()+" · toca IME si falta conexión",11,Ui.MUTED);addView(status);
 LinearLayout opts=row();btn(opts,textMode?"Método: texto":"Método: teclas",()->{textMode=!textMode;draw();});btn(opts,slow?"150 ms":"65 ms",()->{slow=!slow;draw();});
 if(!manual){ScrollView sc=new ScrollView(c);sc.setFillViewport(false);LinearLayout list=new LinearLayout(c);list.setOrientation(VERTICAL);sc.addView(list);int cols=2;for(int i=0;i<Codes.ALL.length;i+=cols){LinearLayout r=new LinearLayout(c);list.addView(r);for(int k=i;k<Math.min(i+cols,Codes.ALL.length);k++){String[] item=Codes.ALL[k];btn(r,item[0],()->send(item[1]));}}int height=Math.min(d(175),Math.max(d(88),getResources().getDisplayMetrics().heightPixels/2-d(84)));addView(sc,new LayoutParams(-1,height));}
 else{buffer=Ui.text(c,typed.length()==0?"Escribe un código":typed.toString(),14,Ui.ACCENT);addView(buffer);for(String line:new String[]{"QWERTYUIOP","ASDFGHJKL","ZXCVBNM"}){LinearLayout r=row();for(char ch:line.toCharArray())btn(r,String.valueOf(ch),()->{if(typed.length()<64)typed.append(ch);buffer.setText(typed.toString());});}LinearLayout r=row();btn(r,"Borrar",()->{if(typed.length()>0)typed.deleteCharAt(typed.length()-1);buffer.setText(typed.toString());});btn(r,"Enviar",()->send(typed.toString()));btn(r,"Limpiar",()->{typed.setLength(0);buffer.setText("");});}
 }
}