package com.magdi.auto;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.robolectric.RuntimeEnvironment;
import org.json.*;
import java.io.*;
import java.util.zip.*;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) @Config(sdk=32)
public class ReleaseAbiTest {
 private JSONObject asset(String name) throws Exception {return new JSONObject().put("name",name).put("state","uploaded").put("size",60_000_000).put("digest","sha256:"+"a".repeat(64)).put("browser_download_url","https://github.com/moustafamagdi/MagdiIPTV/releases/download/v0.1.67/"+name);}
 private JSONObject release(String... names) throws Exception {JSONArray a=new JSONArray();for(String n:names)a.put(asset(n));return new JSONObject().put("tag_name","v0.1.67").put("body","<!-- mm-version-code: 76 -->").put("assets",a);}
 private Releases.Release parse(JSONObject r,String... abis)throws Exception{return Releases.parse(Releases.App.IPTV,r,abis);}
 @Test public void choosesOsPreferenceIndependentlyOfAssetOrder()throws Exception{
  JSONObject r=release("MM-IPTV.apk","MM-IPTV-armeabi-v7a.apk","MM-IPTV-arm64-v8a.apk","MM-IPTV-x86.apk","MM-IPTV-x86_64.apk");
  assertEquals("arm64-v8a",parse(r,"arm64-v8a","armeabi-v7a").abi);
  assertEquals("armeabi-v7a",parse(r,"armeabi-v7a").abi);
  assertEquals("x86_64",parse(r,"x86_64","x86").abi);
  assertEquals("x86",parse(r,"x86").abi);
  assertEquals("armeabi-v7a",parse(r,"armeabi-v7a","arm64-v8a").abi);
 }
 @Test public void universalFallbackAndUnsupportedOnly()throws Exception{
  assertEquals("",parse(release("MM-IPTV-arm64-v8a.apk","MM-IPTV.apk"),"x86").abi);
  assertNull(parse(release("MM-IPTV-arm64-v8a.apk"),"armeabi-v7a"));
  assertEquals("",parse(release("MM-IPTV.apk"),new String[0]).abi);
 }
 @Test public void oversizedUniversalRemainsBoundedAndDoesNotPreventSmallChoice()throws Exception{
  JSONObject r=release("MM-IPTV.apk","MM-IPTV-arm64-v8a.apk");r.getJSONArray("assets").getJSONObject(0).put("size",215_000_000);
  assertEquals(60_000_000,parse(r,"arm64-v8a").size);assertEquals(215_000_000,parse(r,"x86").size);
  r.getJSONArray("assets").getJSONObject(0).put("size",300_000_000);assertThrows(IOException.class,()->parse(r,"x86"));
 }
 @Test public void rejectsDuplicateTamperedMetadataAndUnsafeHost()throws Exception{
  assertThrows(IOException.class,()->parse(release("MM-IPTV-arm64-v8a.apk","MM-IPTV-arm64-v8a.apk"),"arm64-v8a"));
  JSONObject bad=release("MM-IPTV-arm64-v8a.apk");bad.put("body","");assertThrows(IOException.class,()->parse(bad,"arm64-v8a"));
  bad.put("body","<!-- mm-version-code: 76 -->");bad.getJSONArray("assets").getJSONObject(0).put("browser_download_url","https://example.com/MM-IPTV-arm64-v8a.apk");assertThrows(IOException.class,()->parse(bad,"arm64-v8a"));
 }
 @Test public void ABINameIsNotMistakenForVersionOrDifferentApp()throws Exception{
  assertEquals("",Releases.assetAbi(Releases.App.TUBE,"MM-IPTV-arm64-v8a.apk"));
  assertNull(parse(release("MM-IPTV-arm.apk","MM-IPTV-unknown.apk"),"arm64-v8a"));
  Releases.Release r=parse(release("MM-IPTV-arm64-v8a.apk"),"arm64-v8a");assertEquals("0.1.67",r.version);assertEquals(76,r.versionCode);
 }
 @Test public void cacheRoundTripRetainsSelectedArchitecture()throws Exception{
  String abi=android.os.Build.SUPPORTED_ABIS[0];if(!java.util.Set.of("arm64-v8a","armeabi-v7a","x86","x86_64").contains(abi))return;
  android.content.Context c=RuntimeEnvironment.getApplication();ReleaseChannel.set(c,false);
  Releases.Release r=Releases.parse(Releases.App.IPTV,release("MM-IPTV-"+abi+".apk","MM-IPTV.apk"));
  ReleaseCache.check(c,Releases.App.IPTV,()->r);Releases.Release restored=ReleaseCache.read(c,Releases.App.IPTV).release;
  assertEquals(abi,restored.abi);assertEquals(r.url,restored.url);assertEquals(r.digest,restored.digest);
 }
 @Test public void archiveCannotMasqueradeAsAnotherAbi()throws Exception{
  File f=File.createTempFile("abi-test", ".apk");try{try(ZipOutputStream z=new ZipOutputStream(new FileOutputStream(f))){z.putNextEntry(new ZipEntry("lib/arm64-v8a/libvlc.so"));z.write(1);z.closeEntry();}
   Releases.validateAbi(f,"arm64-v8a",new String[]{"arm64-v8a"});
   assertThrows(IOException.class,()->Releases.validateAbi(f,"x86",new String[]{"x86"}));
   assertThrows(IOException.class,()->Releases.validateAbi(f,"arm64-v8a",new String[]{"armeabi-v7a"}));
  }finally{f.delete();}
 }
}
