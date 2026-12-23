package com.magdi.auto;

import android.app.Notification;
import android.content.Context;
import android.service.notification.*;
import java.util.LinkedHashMap;

public final class MapsListener extends NotificationListenerService {
 private static MapsListener instance;
 static volatile String instruction="";
 private final LinkedHashMap<String,String> routes=new LinkedHashMap<>();
 static String format(String pkg,String category,CharSequence title,CharSequence text){
  if(!"com.google.android.apps.maps".equals(pkg)||!Notification.CATEGORY_NAVIGATION.equals(category))return "";
  String a=clean(title),b=clean(text);
  return a.isEmpty()?b:b.isEmpty()||a.equals(b)?a:a+" · "+b;
 }
 private static String clean(CharSequence s){
  if(s==null)return "";
  return s.subSequence(0,Math.min(s.length(),120)).toString().replaceAll("[\\p{Cntrl}]+"," ").trim();
 }
 static void refresh(Context c){
  if(instance!=null)instance.reload();
  else {instruction="";CarFeed.changed(c);}
 }
 private void publish(){
  String current="";
  for(String s:routes.values())current=s;
  instruction=current;CarFeed.changed(this);
 }
 private void reload(){
  routes.clear();
  if(PlayerControls.prefs(this).getBoolean("maps",false)&&PlayerControls.granted(this)){
   try{
    StatusBarNotification[] list=getActiveNotifications();
    if(list!=null)for(StatusBarNotification s:list)read(s);
   }catch(SecurityException ignored){routes.clear();}
  }
  publish();
 }
 private void read(StatusBarNotification s){
  if(s==null||!"com.google.android.apps.maps".equals(s.getPackageName()))return;
  routes.remove(s.getKey());
  Notification n=s.getNotification();
  if(!Notification.CATEGORY_NAVIGATION.equals(n.category)||n.extras==null)return;
  String line=format(s.getPackageName(),n.category,n.extras.getCharSequence(Notification.EXTRA_TITLE),n.extras.getCharSequence(Notification.EXTRA_TEXT));
  if(!line.isEmpty())routes.put(s.getKey(),line);
 }
 @Override public void onListenerConnected(){instance=this;reload();}
 @Override public void onNotificationPosted(StatusBarNotification s){
  if(instance!=this||s==null||!"com.google.android.apps.maps".equals(s.getPackageName())||!PlayerControls.prefs(this).getBoolean("maps",false))return;
  read(s);publish();
 }
 @Override public void onNotificationRemoved(StatusBarNotification s){
  if(s!=null&&routes.remove(s.getKey())!=null)publish();
 }
 @Override public void onListenerDisconnected(){if(instance==this){instance=null;routes.clear();publish();}}
 @Override public void onDestroy(){onListenerDisconnected();super.onDestroy();}
}
