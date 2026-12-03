package com.nexus.core;
import android.app.*;import android.os.*;import android.content.*;import android.graphics.Color;import android.webkit.*;import android.widget.*;
public class MainActivity extends Activity {
 WebView web;
 @Override public void onCreate(Bundle b){super.onCreate(b);LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(16,16,16,8);root.setBackgroundColor(Color.rgb(5,8,16));setContentView(root);
 root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(16,16+i.getSystemWindowInsetTop(),16,8+i.getSystemWindowInsetBottom());return i;});
 Button vpn=new Button(this);vpn.setText("Android VPN settings  ↗");vpn.setTextColor(0xff75f5ea);vpn.setBackgroundColor(0xff102330);root.addView(vpn);
 vpn.setOnClickListener(v->{try{startActivity(new Intent(android.provider.Settings.ACTION_VPN_SETTINGS));}catch(Exception e){Toast.makeText(this,"Search for VPN in Android Settings",0).show();}});
 web=new WebView(this);root.addView(web,new LinearLayout.LayoutParams(-1,0,1));web.getSettings().setJavaScriptEnabled(true);web.getSettings().setDomStorageEnabled(true);web.getSettings().setAllowFileAccess(false);web.getSettings().setAllowContentAccess(false);web.setWebChromeClient(new WebChromeClient(){
 @Override public boolean onShowFileChooser(WebView w,ValueCallback<android.net.Uri[]> cb,FileChooserParams params){
 if(picker!=null)picker.onReceiveValue(null);
 picker=cb;
 try{startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"),8);}
 catch(Exception e){picker=null;cb.onReceiveValue(null);}return true;}
 });
 web.addJavascriptInterface(new Exporter(),"NexusFiles");
 web.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest r){if(r.hasGesture()&&"chatgpt.com".equals(r.getUrl().getHost())&&"https".equals(r.getUrl().getScheme()))try{startActivity(new Intent(Intent.ACTION_VIEW,r.getUrl()));}catch(Exception ignored){}return true;}
 @Override public WebResourceResponse shouldInterceptRequest(WebView w,WebResourceRequest r){
 if("https://appassets.androidplatform.net/index.html".equals(r.getUrl().toString()))try{return new WebResourceResponse("text/html","UTF-8",getAssets().open("index.html"));}catch(Exception ignored){}
 return null;}
 });web.loadUrl("https://appassets.androidplatform.net/index.html");}
 ValueCallback<android.net.Uri[]> picker;
 String pending;
 public class Exporter {
 @JavascriptInterface public void save(String data,boolean sample){
 if(data==null||data.length()>1000000)return;
 runOnUiThread(()->{if(pending!=null)return;pending=data;
 try{startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json").putExtra(Intent.EXTRA_TITLE,sample?"nexus-update.json":"nexus-report.json"),9);}
 catch(Exception e){pending=null;Toast.makeText(MainActivity.this,"No save dialog available",0).show();}});
 }}

 @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);
 if(r==8&&picker!=null){picker.onReceiveValue(c==RESULT_OK&&d!=null&&d.getData()!=null?new android.net.Uri[]{d.getData()}:null);picker=null;}
 if(r==9){String data=pending;pending=null;if(data!=null&&c==RESULT_OK&&d!=null&&d.getData()!=null){
 try(java.io.OutputStream stream=getContentResolver().openOutputStream(d.getData(),"wt")){stream.write(data.getBytes("UTF-8"));}
 catch(Exception e){Toast.makeText(this,"Save failed",0).show();}}}}
 @Override protected void onDestroy(){if(web!=null)web.destroy();super.onDestroy();}
}
