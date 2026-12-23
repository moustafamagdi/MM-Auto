package com.magdi.auto;

import android.app.*;
import android.content.*;
import android.provider.Settings;
import android.widget.*;

final class PlayerControls {
 static SharedPreferences prefs(Context c){return c.getSharedPreferences("car_controls",0);}
 static boolean granted(Context c){
  return c.getSystemService(NotificationManager.class).isNotificationListenerAccessGranted(new ComponentName(c,MapsListener.class));
 }
 static void show(Activity a){
  SharedPreferences p=prefs(a);
  LinearLayout box=new LinearLayout(a);
  box.setOrientation(LinearLayout.VERTICAL);
  int pad=(int)(20*a.getResources().getDisplayMetrics().density);
  box.setPadding(pad,pad/2,pad,pad);
  remote(a,box,"com.magdi.tube",R.string.tube_remote);
  remote(a,box,"com.magdi.iptv",R.string.iptv_remote);
  TextView title=new TextView(a);title.setText(R.string.seek_step);box.addView(title);
  RadioGroup group=new RadioGroup(a);group.setOrientation(LinearLayout.HORIZONTAL);
  for(int n:new int[]{5,10,15,30}){
   RadioButton b=new RadioButton(a);b.setText(String.valueOf(n));b.setChecked(n==p.getInt("step",10));
   b.setOnClickListener(v->{p.edit().putInt("step",n).apply();CarFeed.changed(a);});
   group.addView(b,new RadioGroup.LayoutParams(0,-2,1));
  }
  box.addView(group);
  Switch gesture=new Switch(a);gesture.setText(R.string.double_seek);gesture.setChecked(p.getBoolean("gesture",false));
  gesture.setMinHeight(pad*3);
  gesture.setOnClickListener(v->{p.edit().putBoolean("gesture",gesture.isChecked()).apply();CarFeed.changed(a);});
  box.addView(gesture);
  Switch directions=new Switch(a);directions.setText(R.string.maps_directions);directions.setMinHeight(pad*3);
  directions.setChecked(p.getBoolean("maps",false));
  box.addView(directions);
  TextView note=new TextView(a);note.setText(R.string.maps_disclosure);box.addView(note);
  Button access=new Button(a);access.setAllCaps(false);
  access.setOnClickListener(v->{
   try{a.startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));}
   catch(ActivityNotFoundException e){a.startActivity(new Intent(Settings.ACTION_SETTINGS));}
  });
  access.getViewTreeObserver().addOnWindowFocusChangeListener(focused->{if(focused)access.setText(a.getString(R.string.maps_access)+" · "+a.getString(granted(a)?R.string.maps_ready:R.string.maps_missing));});
  box.addView(access);
  directions.setOnClickListener(v->{
   p.edit().putBoolean("maps",directions.isChecked()).apply();
   MapsListener.refresh(a);
   if(directions.isChecked()&&!granted(a))access.performClick();
  });
  ScrollView scroll=new ScrollView(a);scroll.addView(box);
  new AlertDialog.Builder(a).setTitle(R.string.player_controls).setView(scroll).setPositiveButton(android.R.string.ok,null).show();
 }
 private static void remote(Activity a,LinearLayout box,String pkg,int label){
  Button button=new Button(a);button.setText(label);button.setAllCaps(false);
  button.setOnClickListener(v->{
   Intent launch=a.getPackageManager().getLaunchIntentForPackage(pkg);
   if(launch!=null&&SharedSupportIdentity.trusted(a.getPackageManager(),pkg)){
    try{a.startActivity(launch);return;}catch(ActivityNotFoundException ignored){}
   }
   Toast.makeText(a,R.string.remote_missing,Toast.LENGTH_SHORT).show();
  });
  box.addView(button);
 }
}
