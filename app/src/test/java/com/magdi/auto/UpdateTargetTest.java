package com.magdi.auto;
import android.content.Intent;import org.junit.*;import org.junit.runner.RunWith;import org.robolectric.RobolectricTestRunner;import org.robolectric.annotation.Config;import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) @Config(sdk=32)
public class UpdateTargetTest {
 @Test public void onlyKnownAppsCanBeSelected(){assertEquals(Releases.App.TUBE,UpdateTarget.read(new Intent().putExtra("update_target","tube")));assertEquals(Releases.App.IPTV,UpdateTarget.read(new Intent().putExtra("update_target","iptv")));assertNull(UpdateTarget.read(new Intent().putExtra("update_target","AUTO")));assertNull(UpdateTarget.read(null));}
}
