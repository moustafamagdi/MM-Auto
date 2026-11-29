package com.magdi.auto;
import android.content.Intent;
/** Only navigates to known rows; external extras can never trigger an installation. */
final class UpdateTarget {
 static Releases.App read(Intent intent){
  if(intent==null)return null;String target=intent.getStringExtra("update_target");
  if("tube".equals(target))return Releases.App.TUBE;
  if("iptv".equals(target))return Releases.App.IPTV;
  return null;
 }
 private UpdateTarget(){}
}
