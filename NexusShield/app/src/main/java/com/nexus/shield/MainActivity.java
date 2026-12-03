package com.nexus.shield;
import android.app.*;import android.os.*;import android.content.*;import android.net.VpnService;import android.graphics.Color;import android.widget.*;
public class MainActivity extends Activity {
 TextView status; EditText domains; Handler handler=new Handler();
 final Runnable refresh=new Runnable(){public void run(){status.setText(ShieldService.state+" | Blocked: "+ShieldService.blocked.get()+" | Forwarded: "+ShieldService.forwarded.get());handler.postDelayed(this,1000);}};
 @Override public void onCreate(Bundle b){super.onCreate(b);LinearLayout root=new LinearLayout(this);root.setOrientation(1);root.setPadding(24,60,24,24);root.setBackgroundColor(0xff050810);setContentView(root);
 TextView title=new TextView(this);title.setText("⬡ N\nN E X U S");title.setTextColor(0xff00eaff);title.setTextSize(32);root.addView(title);status=new TextView(this);status.setTextColor(0xff00ff9d);root.addView(status);
 domains=new EditText(this);domains.setHint("Extra domains, one per line");domains.setText(getSharedPreferences("shield",0).getString("domains",""));domains.setMaxLines(3);root.addView(domains);
 Button start=new Button(this);start.setText("START / APPLY");root.addView(start);Button stop=new Button(this);stop.setText("STOP");root.addView(stop);start.setOnClickListener(v->{getSharedPreferences("shield",0).edit().putString("domains",domains.getText().toString()).apply();Intent consent=VpnService.prepare(this);if(consent!=null)startActivityForResult(consent,7);else launch();});stop.setOnClickListener(v->stopService(new Intent(this,ShieldService.class)));
 TextView note=new TextView(this);note.setText("SHIELD PRO // Experimental DNS-only filter. No IP masking. Allowed DNS requests sent unencrypted to Cloudflare. Stop if connectivity fails.");note.setTextColor(0xffe5faff);root.addView(note);handler.post(refresh);}
 void launch(){startForegroundService(new Intent(this,ShieldService.class));}
 @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==7&&c==RESULT_OK)launch();}
 @Override protected void onDestroy(){handler.removeCallbacks(refresh);super.onDestroy();}
}