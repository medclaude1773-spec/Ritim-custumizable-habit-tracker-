package app.ritim.open;
import android.content.*;
import android.content.pm.*;
import android.database.*;
import android.net.Uri;
import android.os.*;
import java.io.*;
import java.security.*;

public final class Updater extends ContentProvider {
 static File file(Context c){return new File(c.getCacheDir(),"release.apk");}
 static Uri address(Context c){return Uri.parse("content://"+c.getPackageName()+".updates/release.apk");}
 public boolean onCreate(){return true;}
 public String getType(Uri u){return "application/vnd.android.package-archive";}
 public Cursor query(Uri u,String[] p,String a,String[] b,String d){
  if(!address(getContext()).equals(u))return null;
  String[] cols=p==null?new String[]{"_display_name","_size"}:p;
  MatrixCursor m=new MatrixCursor(cols);
  MatrixCursor.RowBuilder row=m.newRow();
  for(String k:cols){if(k.equals("_size"))row.add(file(getContext()).length());else if(k.equals("_display_name"))row.add("Ritim.apk");else row.add(null);}
  return m;
 }
 public ParcelFileDescriptor openFile(Uri u,String mode)throws FileNotFoundException{
  if(!address(getContext()).equals(u)||!"r".equals(mode))throw new FileNotFoundException();
  return ParcelFileDescriptor.open(file(getContext()),ParcelFileDescriptor.MODE_READ_ONLY);
 }
 public Uri insert(Uri u,ContentValues v){throw new UnsupportedOperationException();}
 public int update(Uri u,ContentValues v,String a,String[] b){throw new UnsupportedOperationException();}
 public int delete(Uri u,String a,String[] b){throw new UnsupportedOperationException();}

 static void install(Main app,File tmp,int version,String hash)throws Exception{
  MessageDigest md=MessageDigest.getInstance("SHA-256");
  byte[] buf=new byte[65536];
  try(FileInputStream in=new FileInputStream(tmp)){int n;while((n=in.read(buf))>0)md.update(buf,0,n);}
  StringBuilder hex=new StringBuilder();
  for(byte n:md.digest())hex.append(String.format(java.util.Locale.ROOT,"%02x",n&255));
  if(!hex.toString().equals(hash))throw new IOException();
  PackageManager pm=app.getPackageManager();
  PackageInfo mine=pm.getPackageInfo(app.getPackageName(),PackageManager.GET_SIGNATURES);
  PackageInfo next=pm.getPackageArchiveInfo(tmp.getPath(),PackageManager.GET_SIGNATURES);
  if(next==null||!mine.packageName.equals(next.packageName)||next.versionCode<=mine.versionCode||
     next.versionCode!=version||next.signatures==null||next.signatures.length==0||
     !java.util.Arrays.equals(mine.signatures,next.signatures))throw new IOException();
  if(!tmp.renameTo(file(app)))throw new IOException();
  app.runOnUiThread(()->{
   app.installing=false;
   try{
    if(!pm.canRequestPackageInstalls()){
     app.msg("Ritim için yükleme izni verip tekrar Kur düğmesine dokun.");
     app.startActivity(new Intent("android.settings.MANAGE_UNKNOWN_APP_SOURCES",Uri.parse("package:"+app.getPackageName())));
     return;
    }
    app.startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(address(app),"application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
   }catch(Exception e){app.msg("Android yükleyicisi açılamadı.");}
  });
 }
 static final String UPDATES="https://github.com/medclaude1773-spec/Ritim-custumizable-habit-tracker-/releases/latest/download/";
 static java.io.InputStream download(String path)throws Exception{
  java.net.URL url=java.net.URI.create(UPDATES+path).toURL();
  for(int i=0;i<6;i++){
   javax.net.ssl.HttpsURLConnection c=(javax.net.ssl.HttpsURLConnection)url.openConnection();
   c.setInstanceFollowRedirects(false);c.setConnectTimeout(12000);c.setReadTimeout(20000);
   int status=c.getResponseCode();
   if(status==200)return c.getInputStream();
   if(status<300||status>=400)throw new IOException();
   url=url.toURI().resolve(c.getHeaderField("Location")).toURL();c.disconnect();
   if(!"https".equals(url.getProtocol())||!("github.com".equals(url.getHost())||url.getHost().endsWith(".githubusercontent.com")))throw new IOException();
  }
  throw new IOException();
 }
 static void check(Main app,boolean manual){
  if(app.installing)return;
  app.installing=true;
  new Thread(()->{
   File tmp=null;
   try{
    ByteArrayOutputStream buf=new ByteArrayOutputStream();
    try(InputStream in=download("release.json")){int b;while((b=in.read())!=-1){if(buf.size()>4096)throw new IOException();buf.write(b);}}
    org.json.JSONObject info=new org.json.JSONObject(buf.toString("UTF-8"));
    int code=info.getInt("code");
    if(code<=app.getPackageManager().getPackageInfo(app.getPackageName(),0).versionCode){
     app.runOnUiThread(()->{app.installing=false;if(manual)app.msg("Güncelsin.");});return;
    }
    tmp=File.createTempFile("update",".apk",app.getCacheDir());
    try(InputStream in=download("ritim.apk");FileOutputStream dest=new FileOutputStream(tmp)){
     byte[] part=new byte[32768];int n,total=0;
     while((n=in.read(part))!=-1){total+=n;if(total>25000000)throw new IOException();dest.write(part,0,n);}
    }
    install(app,tmp,code,info.getString("sha256"));
   }catch(Exception ex){
    if(tmp!=null)tmp.delete();
    app.runOnUiThread(()->{app.installing=false;if(manual)app.msg("Yayın bulunamadı veya doğrulanamadı.");});
   }
  }).start();
 }
}
