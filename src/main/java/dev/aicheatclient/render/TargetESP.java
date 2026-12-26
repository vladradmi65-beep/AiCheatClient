package dev.aicheatclient.render;
import dev.aicheatclient.module.Module;import dev.aicheatclient.module.ModuleManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;import net.minecraft.client.render.RenderLayer;import net.minecraft.client.render.VertexConsumer;import net.minecraft.client.render.VertexConsumerProvider;import net.minecraft.client.render.WorldRenderer;
import net.minecraft.entity.Entity;import net.minecraft.util.hit.EntityHitResult;import net.minecraft.util.math.Box;
public final class TargetESP{
 private TargetESP(){}public static void register(){WorldRenderEvents.AFTER_ENTITIES.register(TargetESP::render);}
 private static void render(WorldRenderContext context){
 Module module=ModuleManager.get("targetesp");if(module==null||!module.isImplemented()||!module.isEnabled())return;
 MinecraftClient client=MinecraftClient.getInstance();if(client.player==null||client.world==null||!(client.crosshairTarget instanceof EntityHitResult hit))return;
 Entity target=hit.getEntity();if(target==null||target==client.player||target.isRemoved()||!target.isAlive())return;
 VertexConsumerProvider consumers=context.consumers();if(consumers==null)return;
 int color=Palette.forModule(module);String style=module.getMode("style","Pulse");double time=System.currentTimeMillis()*.001D*module.getNumber("speed",1.0D);
 float pulse=.68F+.25F*(float)Math.sin(time*3.1D);double camX=context.camera().getPos().x,camY=context.camera().getPos().y,camZ=context.camera().getPos().z;
 Box box=target.getBoundingBox().expand(.035D).offset(-camX,-camY,-camZ);double cx=(box.minX+box.maxX)*.5D,cz=(box.minZ+box.maxZ)*.5D;
 double radius=Math.max(box.maxX-box.minX,box.maxZ-box.minZ)*.5D+.16D,midY=(box.minY+box.maxY)*.5D;VertexConsumer lines=consumers.getBuffer(RenderLayer.getLines());
 context.matrixStack().push();try{
 if("Ring".equals(style)){
 Render3D.circle(context.matrixStack(),lines,cx,box.minY+.06D,cz,radius,color,.95F,time*1.4D,48);Render3D.circle(context.matrixStack(),lines,cx,box.minY+.075D,cz,radius*.72D,color,.42F,-time*.8D,40);
 for(int i=0;i<8;i++){double a=time*1.4D+Math.PI*2*i/8;Render3D.line(context.matrixStack(),lines,cx+Math.cos(a)*radius*.72D,box.minY+.075D,cz+Math.sin(a)*radius*.72D,cx+Math.cos(a)*radius,box.minY+.06D,cz+Math.sin(a)*radius,color,.72F);}
 }else if("Crystals".equals(style)){
 for(int i=0;i<4;i++){double a=time*.55D+Math.PI*.5D*i,x=cx+Math.cos(a)*radius*1.25D,z=cz+Math.sin(a)*radius*1.25D,y=midY+Math.sin(time*1.7D+i)*.13D;Render3D.diamond(context.matrixStack(),lines,x,y,z,.19D,.34D,color,.88F,-a);}
 WorldRenderer.drawBox(context.matrixStack(),lines,box,Palette.red(color),Palette.green(color),Palette.blue(color),.30F);
 }else if("Orbits".equals(style)){
 for(int i=0;i<3;i++){double phase=time*(.8D+i*.18D)+i*2.094D,orbit=radius*(1.05D+i*.16D);for(int s=0;s<48;s++){double a1=phase+Math.PI*2*s/48,a2=phase+Math.PI*2*(s+1)/48,y1=midY+Math.sin(a1+i)*(box.maxY-box.minY)*.36D,y2=midY+Math.sin(a2+i)*(box.maxY-box.minY)*.36D;Render3D.line(context.matrixStack(),lines,cx+Math.cos(a1)*orbit,y1,cz+Math.sin(a1)*orbit,cx+Math.cos(a2)*orbit,y2,cz+Math.sin(a2)*orbit,color,.76F);}}
 }else if("Ghosts".equals(style)){
 for(int i=1;i<=3;i++){double off=Math.sin(time*1.8D+i*.8D)*.12D;Box ghost=box.expand(.025D*i).offset(0,off+i*.045D,0);WorldRenderer.drawBox(context.matrixStack(),lines,ghost,Palette.red(color),Palette.green(color),Palette.blue(color),.44F-i*.09F);}
 }else if("Spirits".equals(style)){
 for(int i=0;i<5;i++){double phase=time*(.75D+i*.07D)+i*1.256D,x=cx+Math.cos(phase)*radius*(.9D+(i%2)*.35D),z=cz+Math.sin(phase)*radius*(.9D+(i%2)*.35D),y=box.minY+.25D+i*.27D+Math.sin(time*2+i)*.16D;Render3D.diamond(context.matrixStack(),lines,x,y,z,.075D,.13D,color,.85F,phase);Render3D.line(context.matrixStack(),lines,x,y-.13D,z,x-Math.cos(phase)*.10D,y-.28D,z-Math.sin(phase)*.10D,color,.32F);}
 }else{
 if(module.getBoolean("softglow",true))WorldRenderer.drawBox(context.matrixStack(),lines,box.expand(.075D),Palette.red(color),Palette.green(color),Palette.blue(color),.18F*pulse);
 WorldRenderer.drawBox(context.matrixStack(),lines,box,Palette.red(color),Palette.green(color),Palette.blue(color),"Pulse".equals(style)?pulse:.95F);
 if("Double".equals(style))WorldRenderer.drawBox(context.matrixStack(),lines,box.expand(.045D),Palette.red(color),Palette.green(color),Palette.blue(color),.48F);
 }
 }finally{context.matrixStack().pop();}
 }
}