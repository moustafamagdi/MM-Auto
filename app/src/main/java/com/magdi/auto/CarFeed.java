package com.magdi.auto;

import android.content.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.*;

public final class CarFeed extends ContentProvider {
 static void changed(Context c){
  c.getContentResolver().notifyChange(Uri.parse("content://"+c.getPackageName()+".carfeed/current"),null,false);
 }
 @Override public boolean onCreate(){return true;}
 @Override public Bundle call(String method,String arg,Bundle extras){
  Context c=getContext();
  String[] names=c.getPackageManager().getPackagesForUid(Binder.getCallingUid());
  if(!"current".equals(method)||names==null||names.length!=1||!SharedSupportIdentity.trusted(c.getPackageManager(),names[0]))throw new SecurityException();
  long identity=Binder.clearCallingIdentity();
  try{
   SharedPreferences p=PlayerControls.prefs(c);
   Bundle result=new Bundle();
   result.putInt("step",p.getInt("step",10));
   result.putBoolean("gesture",p.getBoolean("gesture",false));
   if(p.getBoolean("maps",false)&&PlayerControls.granted(c))result.putString("instruction",MapsListener.instruction);
   return result;
  }finally{Binder.restoreCallingIdentity(identity);}
 }
 public Cursor query(Uri u,String[] p,String s,String[] a,String o){return null;}
 public String getType(Uri u){return null;}
 public Uri insert(Uri u,ContentValues v){throw new SecurityException();}
 public int update(Uri u,ContentValues v,String s,String[] a){throw new SecurityException();}
 public int delete(Uri u,String s,String[] a){throw new SecurityException();}
}
