package dev.aicheatclient.render;
import java.awt.Color;
import dev.aicheatclient.module.Module;
import dev.aicheatclient.module.ModuleManager;
public final class Palette {
 private Palette(){}
 public static int color(String mode){return switch(mode==null?"Ice":mode){
 case "Ocean"->0xFF38C9D9;case "Violet"->0xFFB18CFF;case "Emerald"->0xFF62D99A;
 case "Crimson"->0xFFFF7185;case "Gold"->0xFFFFC86B;
 case "Rainbow"->Color.HSBtoRGB((System.currentTimeMillis()%6000L)/6000.0F,.78F,1.0F)|0xFF000000;
 default->0xFF70C7FF;};}
 public static int forModule(Module module){
  Module ui=ModuleManager.get("interface");
  String theme=ui==null?"Per-module":ui.getMode("theme","Per-module");
  if(!"Per-module".equals(theme)) return color(theme);
  return color(module==null?"Ice":module.getMode("palette","Ice"));
 }
 public static float red(int c){return((c>>16)&255)/255.0F;}
 public static float green(int c){return((c>>8)&255)/255.0F;}
 public static float blue(int c){return(c&255)/255.0F;}
}