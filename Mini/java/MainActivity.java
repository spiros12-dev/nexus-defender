package com.nexus.mini;
import android.app.Activity;
import android.content.Intent;
import android.net.VpnService;
import android.os.*;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
public class MainActivity extends Activity {
 LinearLayout box; TextView status,counts; EditText list; Button start;
 Handler h=new Handler(Looper.getMainLooper());
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 TextView label(String s,int size,int color){
 TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(0,dp(10),0,dp(8));box.addView(t);return t;}
 void style(TextView t,int color){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(16));t.setBackground(g);t.setPadding(dp(16),dp(14),dp(16),dp(14));}
 Button button(String s,int bg,int fg){Button b=new Button(this);b.setText(s);b.setTextColor(fg);style(b,bg);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(10);box.addView(b,p);return b;}
 Runnable tick=new Runnable(){public void run(){
 status.setText(ShieldService.state);
 counts.setText(ShieldService.blocked.get()+" blocked     /     "+ShieldService.forwarded.get()+" forwarded");
 start.setText(ShieldService.state.equals("DNS filter active")?"Apply changes":"Start filter");h.postDelayed(this,1000);}};
 public void onCreate(Bundle b){super.onCreate(b);
 ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(0xff08121c);scroll.setFitsSystemWindows(true);
 box=new LinearLayout(this);box.setOrientation(1);box.setPadding(dp(24),dp(32),dp(24),dp(32));scroll.addView(box);setContentView(scroll);
 int mint=0xff67f6cf,white=0xffeffaff,muted=0xffaabed1;
 label("N E X U S    /    MINI",17,mint);
 status=label("Stopped",32,white);
 counts=label("",17,mint);style(counts,0xff142839);
 label("Local DNS filter",20,white);
 label("Blocks six built-in ad domains and your list. Allowed DNS queries go to Cloudflare (1.1.1.1) without encryption. Your IP stays visible. Starting replaces any active VPN.",14,muted);
 label("Extra domains",16,white);
 list=new EditText(this);list.setHint("ads.example.com");list.setHintTextColor(muted);list.setTextColor(white);list.setTextSize(16);list.setMinLines(2);list.setMaxLines(5);style(list,0xff142839);box.addView(list);
 list.setText(getSharedPreferences("shield",0).getString("domains",""));
 label("One domain per line. Subdomains are included.",13,muted);
 start=button("Start filter",mint,0xff08121c);
 start.setOnClickListener(v->{
 String data=list.getText().toString().trim().toLowerCase(java.util.Locale.ROOT);
 for(String x:data.split("\\s+"))if(!x.isEmpty()&&(x.length()>253||!x.matches("[a-z0-9-]+(\\.[a-z0-9-]+)+"))){list.setError("Enter a domain without https:// or a path");return;}
 getSharedPreferences("shield",0).edit().putString("domains",data).apply();
 Intent i=VpnService.prepare(this);if(i!=null)startActivityForResult(i,7);else launch();});
 button("Stop filter",0xff203446,white).setOnClickListener(v->stopService(new Intent(this,ShieldService.class)));
 }
 void launch(){startForegroundService(new Intent(this,ShieldService.class));}
 protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==7&&c==RESULT_OK)launch();}
 protected void onResume(){super.onResume();h.post(tick);}
 protected void onPause(){h.removeCallbacks(tick);super.onPause();}
}
