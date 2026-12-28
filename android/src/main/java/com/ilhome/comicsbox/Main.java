package com.ilhome.comicsbox;
import android.app.Activity;import android.content.Intent;import android.content.res.AssetManager;import android.net.Uri;import android.os.Bundle;import android.view.*;import android.webkit.*;import android.widget.Toast;
import java.io.*;import java.util.*;
/** علبة الكوميكس: كل الملفات جوه الأبليكيشن، بتشتغل من غير نت. */
public class Main extends Activity{
 static final String H="comicsbox.app";WebView w;long last;
 static final Map<String,String> M=new HashMap<String,String>();
 static{String[] a={"html","text/html","js","text/javascript","css","text/css","json","application/json","webp","image/webp","png","image/png","jpg","image/jpeg","mp3","audio/mpeg","woff2","font/woff2"};for(int i=0;i<a.length;i+=2)M.put(a[i],a[i+1]);}
 @Override protected void onCreate(Bundle b){super.onCreate(b);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  if(android.os.Build.VERSION.SDK_INT>=28)try{WindowManager.LayoutParams p=getWindow().getAttributes();WindowManager.LayoutParams.class.getField("layoutInDisplayCutoutMode").setInt(p,1);getWindow().setAttributes(p);}catch(Exception e){}
  w=new WebView(this);w.setBackgroundColor(0xffffcf3a);w.setOverScrollMode(View.OVER_SCROLL_NEVER);w.setVerticalScrollBarEnabled(false);w.setHorizontalScrollBarEnabled(false);w.setLongClickable(true);w.setOnLongClickListener(new View.OnLongClickListener(){public boolean onLongClick(View v){return true;}});w.setHapticFeedbackEnabled(false);
  WebSettings s=w.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setMediaPlaybackRequiresUserGesture(false);s.setAllowFileAccess(false);s.setAllowContentAccess(false);s.setTextZoom(100);s.setSupportZoom(false);s.setUseWideViewPort(true);
  final AssetManager A=getAssets();
  w.setWebViewClient(new WebViewClient(){
   @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){Uri u=r.getUrl();if(!H.equals(u.getHost()))return null;String p=u.getPath();if(p==null||p.length()<2)p="/index.html";p="www"+p;if(p.endsWith("/"))p+="index.html";
    Map<String,String> h=new HashMap<String,String>();h.put("Cache-Control","no-cache");String m=M.get(p.substring(p.lastIndexOf('.')+1));
    try{InputStream i=open(A,p);return new WebResourceResponse(m==null?"application/octet-stream":m,m!=null&&(m.startsWith("text")||m.endsWith("json"))?"utf-8":null,200,"OK",h,i);}catch(IOException e){return new WebResourceResponse("text/plain","utf-8",404,"Not Found",h,new ByteArrayInputStream(new byte[0]));}}
   public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){Uri u=r.getUrl();if(H.equals(u.getHost()))return false;try{startActivity(new Intent(Intent.ACTION_VIEW,u));}catch(Exception e){Toast.makeText(Main.this,"محتاج تليجرام أو متصفح",Toast.LENGTH_LONG).show();}return true;}
   @Override public void onReceivedError(WebView v,int c,String d,String u){}});
  w.setWebChromeClient(new WebChromeClient());setContentView(w);full();w.loadUrl("https://"+H+"/index.html");}
 /** الملفات الكبيرة متخزنة قطع: نص + صور خام (كل صورة مرة واحدة)، وبتتركب وقت الفتح. */
 static InputStream open(final AssetManager A,String p)throws IOException{
  BufferedReader r;try{r=new BufferedReader(new InputStreamReader(A.open(p+".t"),"US-ASCII"));}catch(IOException e){return A.open(p,AssetManager.ACCESS_STREAMING);}
  final ArrayList<String> L=new ArrayList<String>();for(String l;(l=r.readLine())!=null;)if(l.length()>0)L.add(l);r.close();
  final InputStream txt=new BufferedInputStream(A.open(p+".x",AssetManager.ACCESS_STREAMING),65536);
  return new InputStream(){int k=0,at=0;byte[] c=new byte[0];
   boolean next()throws IOException{while(at>=c.length){if(k>=L.size())return false;String l=L.get(k++);at=0;if(l.charAt(0)=='T'){int n=Integer.parseInt(l.substring(1));c=all(txt,n);}else{InputStream i=A.open("b/"+l,AssetManager.ACCESS_BUFFER);ByteArrayOutputStream o=new ByteArrayOutputStream(Math.max(1024,i.available()));byte[] q=new byte[65536];for(int n;(n=i.read(q))>0;)o.write(q,0,n);i.close();c=android.util.Base64.encode(o.toByteArray(),android.util.Base64.NO_WRAP);}}return true;}
   @Override public int read()throws IOException{return next()?c[at++]&255:-1;}
   @Override public int read(byte[] b,int o,int n)throws IOException{if(n==0)return 0;if(!next())return -1;int m=Math.min(n,c.length-at);System.arraycopy(c,at,b,o,m);at+=m;return m;}
   @Override public int available(){return c.length-at;}
   @Override public void close()throws IOException{txt.close();}};}
 static byte[] all(InputStream i,int n)throws IOException{byte[] b=new byte[n];int o=0;while(o<n){int m=i.read(b,o,n-o);if(m<0)throw new EOFException();o+=m;}return b;}
 void full(){getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);}
 @Override public void onWindowFocusChanged(boolean f){super.onWindowFocusChanged(f);if(f)full();}
 @Override protected void onPause(){super.onPause();if(w!=null)w.onPause();}
 @Override protected void onResume(){super.onResume();if(w!=null)w.onResume();full();}
 @Override protected void onDestroy(){if(w!=null){w.destroy();w=null;}super.onDestroy();}
 @Override public void onBackPressed(){w.evaluateJavascript("(function(){try{return document.querySelector('#app').contentWindow.BACK()}catch(e){return 0}})()",new ValueCallback<String>(){public void onReceiveValue(String v){if("1".equals(v))return;long n=System.currentTimeMillis();if(n-last<2500)finish();else{last=n;Toast.makeText(Main.this,"دوس رجوع تاني علشان تخرج",Toast.LENGTH_SHORT).show();}}});}
}
