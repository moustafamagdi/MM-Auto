package com.magdi.auto;

import org.junit.Test;
import static org.junit.Assert.*;

public class MapsListenerTest {
 private static final String MAPS="com.google.android.apps.maps";
 @Test public void ignoresOtherAppsAndCategories(){
  assertEquals("",MapsListener.format("other","navigation","secret","private"));
  assertEquals("",MapsListener.format(MAPS,"msg","secret","private"));
  assertEquals("",MapsListener.format(MAPS,null,null,null));
 }
 @Test public void rendersArabicAndHandlesMissingText(){
  assertEquals("٣٠٠ م · اتجه يمينًا",MapsListener.format(MAPS,"navigation"," ٣٠٠ م ","اتجه يمينًا"));
  assertEquals("Turn left",MapsListener.format(MAPS,"navigation",null,"Turn left"));
  assertEquals("Turn left",MapsListener.format(MAPS,"navigation","Turn left","Turn left"));
  assertEquals("",MapsListener.format(MAPS,"navigation",null,null));
 }
}
