package com.nexus.shield;
import android.app.*;import android.os.*;import android.content.*;import android.net.VpnService;import android.graphics.Color;import android.webkit.*;import android.widget.*;
public class MainActivity extends Activity {
 TextView status; EditText domains; Handler handler=new Handler(); WebView web;
 final Runnable refresh=new Runnable(){public void run(){status.setText(ShieldService.state+" | Blocked: "+ShieldService.blocked.get()+" | Forwarded: "+ShieldService.forwarded.get());handler.postDelayed(this,1000);}};
 @Override public void onCreate(Bundle b){super.onCreate(b);LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(16,16,16,8);root.setBackgroundColor(Color.rgb(5,8,16));setContentView(root);
 root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(16,16+i.getSystemWindowInsetTop(),16,8+i.getSystemWindowInsetBottom());return i;});
 TextView title=new TextView(this);title.setText("N  /  SHIELD PRO");title.setTextColor(0xff00eaff);title.setTextSize(24);root.addView(title);status=new TextView(this);status.setTextColor(0xff00ff9d);root.addView(status);
 domains=new EditText(this);domains.setHint("Extra domains, one per line");domains.setText(getSharedPreferences("shield",0).getString("domains",""));domains.setMaxLines(3);root.addView(domains);
 LinearLayout buttons=new LinearLayout(this);root.addView(buttons);Button start=new Button(this);start.setText("START / APPLY");buttons.addView(start,new LinearLayout.LayoutParams(0,-2,1));Button stop=new Button(this);stop.setText("STOP");buttons.addView(stop,new LinearLayout.LayoutParams(0,-2,1));start.setOnClickListener(v->{getSharedPreferences("shield",0).edit().putString("domains",domains.getText().toString()).apply();Intent consent=VpnService.prepare(this);if(consent!=null)startActivityForResult(consent,7);else launch();});stop.setOnClickListener(v->stopService(new Intent(this,ShieldService.class)));
 TextView note=new TextView(this);note.setText("DNS-only filtering • no IP masking • DNS sent to 1.1.1.1 without encryption");root.addView(note);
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
 });web.loadUrl("https://appassets.androidplatform.net/index.html");handler.post(refresh);}
 ValueCallback<android.net.Uri[]> picker;
 String pending;
 public class Exporter {
 @JavascriptInterface public void save(String data,boolean sample){
 if(data==null||data.length()>1000000)return;
 runOnUiThread(()->{if(pending!=null)return;pending=data;
 try{startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json").putExtra(Intent.EXTRA_TITLE,sample?"nexus-update.json":"nexus-report.json"),9);}
 catch(Exception e){pending=null;Toast.makeText(MainActivity.this,"No save dialog available",0).show();}});
 }}
 void launch(){startForegroundService(new Intent(this,ShieldService.class));}
 @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==7&&c==RESULT_OK)launch();
 if(r==8&&picker!=null){picker.onReceiveValue(c==RESULT_OK&&d!=null&&d.getData()!=null?new android.net.Uri[]{d.getData()}:null);picker=null;}
 if(r==9){String data=pending;pending=null;if(data!=null&&c==RESULT_OK&&d!=null&&d.getData()!=null){
 try(java.io.OutputStream stream=getContentResolver().openOutputStream(d.getData(),"wt")){stream.write(data.getBytes("UTF-8"));}
 catch(Exception e){Toast.makeText(this,"Save failed",0).show();}}}}
 @Override protected void onDestroy(){handler.removeCallbacks(refresh);if(web!=null)web.destroy();super.onDestroy();}
}
