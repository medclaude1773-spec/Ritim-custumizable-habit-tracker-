package app.ritim.open;
import android.app.Activity;
import android.graphics.*;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.*;
import android.widget.Toast;
import java.io.*;
import org.json.JSONArray;
public class Main extends Activity {
 boolean installing=false;
 void refreshTaskIcon(){
  if(!((HOST+"/index.html").equals(web.getUrl())))return;
  web.evaluateJavascript("localStorage.getItem('ritimLogoV17')",new ValueCallback<String>(){public void onReceiveValue(String value){
   try{
    Bitmap icon=null;
    if(!"null".equals(value)){
     String data=new JSONArray("["+value+"]").getString(0);
     if(!data.startsWith("data:image/png;base64,")||data.length()>350000)return;
     byte[] raw=android.util.Base64.decode(data.substring(data.indexOf(',')+1),0);
     BitmapFactory.Options opts=new BitmapFactory.Options();opts.inJustDecodeBounds=true;
     BitmapFactory.decodeByteArray(raw,0,raw.length,opts);
     if(opts.outWidth<=0||opts.outHeight<=0||opts.outWidth>512||opts.outHeight>512)return;
     icon=BitmapFactory.decodeByteArray(raw,0,raw.length);
    }
    setTaskDescription(new android.app.ActivityManager.TaskDescription("Ritim",icon,0xff101714));
   }catch(Exception ignored){}
  }});
 }
 android.widget.FrameLayout root;
 void schedule(){
  web.evaluateJavascript("JSON.stringify(alertPlan())",new ValueCallback<String>(){public void onReceiveValue(String value){
   try{
    JSONArray list=new JSONArray(new JSONArray("["+value+"]").getString(0));
    android.app.AlarmManager am=getSystemService(android.app.AlarmManager.class);
    for(int i=0;i<48;i++){
     Intent it=new Intent(Main.this,Reminder.class);
     if(i<list.length())it.putExtra("name",list.getJSONArray(i).getString(1));
     android.app.PendingIntent pi=android.app.PendingIntent.getBroadcast(Main.this,i,it,android.app.PendingIntent.FLAG_IMMUTABLE|android.app.PendingIntent.FLAG_UPDATE_CURRENT);
     am.cancel(pi);
     if(i<list.length())am.setAndAllowWhileIdle(android.app.AlarmManager.RTC_WAKEUP,list.getJSONArray(i).getLong(0),pi);
    }
   }catch(Exception e){msg("Hatırlatıcılar kurulamadı.");}
  }});
 }
 public static class Reminder extends android.content.BroadcastReceiver{
  public void onReceive(android.content.Context c,Intent i){
   android.app.NotificationManager nm=c.getSystemService(android.app.NotificationManager.class);
   nm.createNotificationChannel(new android.app.NotificationChannel("tasks","Ritim",3));
   android.app.PendingIntent open=android.app.PendingIntent.getActivity(c,0,new Intent(c,Main.class),android.app.PendingIntent.FLAG_IMMUTABLE);
   String name=i.getStringExtra("name");
   if(name!=null&&nm.areNotificationsEnabled())nm.notify(name.hashCode(),new android.app.Notification.Builder(c,"tasks").setSmallIcon(android.R.drawable.ic_popup_reminder).setContentTitle("Ritim").setContentText(name).setContentIntent(open).setAutoCancel(true).setVisibility(0).build());
  }
 }
 WebView web;
 ValueCallback<Uri[]> files;
 GeolocationPermissions.Callback geo;
 String origin;
 static final String HOST="https://appassets.androidplatform.net";
 String perm="android.permission.ACCESS_COARSE_LOCATION";
 void msg(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 public void onCreate(Bundle b){
  super.onCreate(b);web=new WebView(this);root=new android.widget.FrameLayout(this);root.addView(web);setContentView(root);
  WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setGeolocationEnabled(true);s.setAllowFileAccess(false);
  web.setWebViewClient(new WebViewClient(){
   public void onPageFinished(WebView view,String url){refreshTaskIcon();}
   public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){
    if(r.getUrl().toString().equals(HOST+"/index.html"))try{return new WebResourceResponse("text/html","UTF-8",getAssets().open("index.html"));}catch(Exception e){}
    return null;
   }
   public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){
    if(!r.isForMainFrame())return false;
    String u=r.getUrl().toString();
    try{
     if(!((HOST+"/index.html").equals(web.getUrl())))return true;
     if(u.equals("ritim://schedule")){
      if(android.os.Build.VERSION.SDK_INT>=33&&checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0){
       if(r.hasGesture())requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},4);
      }else schedule();
     }
     if(u.equals("https://namazvakitleri.diyanet.gov.tr/tr-TR"))startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(u)));
     if(u.equals("ritim://check")||u.equals("ritim://autocheck"))Updater.check(Main.this,u.equals("ritim://check"));
     if(u.equals("ritim://logo"))refreshTaskIcon();
     if(u.equals("ritim://backup"))startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json").putExtra(Intent.EXTRA_TITLE,"Ritim.json"),3);
    }catch(Exception e){msg("İşlem açılamadı.");}
    return true;
   }
  });
  web.setWebChromeClient(new WebChromeClient(){
   public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams params){
    if(files!=null)files.onReceiveValue(null);files=cb;
    String[] a=params.getAcceptTypes();
    String type=a.length>0&&a[0].startsWith("image/")?"image/*":"*/*";
    try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(type),1);}
    catch(Exception e){files=null;cb.onReceiveValue(null);msg("Dosya seçici açılamadı.");}return true;
   }
   public void onGeolocationPermissionsShowPrompt(String o,GeolocationPermissions.Callback cb){
    if(!HOST.equals(o)&&!(HOST+"/").equals(o)){cb.invoke(o,false,false);return;}
    if(checkSelfPermission(perm)==0)cb.invoke(o,true,false);
    else{geo=cb;origin=o;requestPermissions(new String[]{perm},2);}
   }
  });
  web.loadUrl(HOST+"/index.html");
 }
 public void onRequestPermissionsResult(int code,String[] p,int[] r){
  if(code==4){if(r.length>0&&r[0]==0)schedule();else web.evaluateJavascript("alertsOn(false)",null);}
  if(code==2&&geo!=null){geo.invoke(origin,r.length>0&&r[0]==0,false);geo=null;}
 }
 protected void onActivityResult(int code,int result,Intent intent){
  super.onActivityResult(code,result,intent);
  final Uri uri=result==RESULT_OK&&intent!=null?intent.getData():null;
  if(code==1&&files!=null){files.onReceiveValue(uri!=null&&"content".equals(uri.getScheme())?new Uri[]{uri}:null);files=null;}
  if(code==3&&uri!=null)web.evaluateJavascript("JSON.stringify(S)",new ValueCallback<String>(){public void onReceiveValue(String data){
   try(OutputStream out=getContentResolver().openOutputStream(uri)){out.write(new JSONArray("["+data+"]").getString(0).getBytes("UTF-8"));msg("Yedek kaydedildi.");}catch(Exception e){msg("Yedek kaydedilemedi.");}
  }});
 }
 public void onBackPressed(){web.evaluateJavascript("if(page!==0){go(0);true}else{false}",new ValueCallback<String>(){public void onReceiveValue(String val){if(!"true".equals(val))moveTaskToBack(true);}});}
}
