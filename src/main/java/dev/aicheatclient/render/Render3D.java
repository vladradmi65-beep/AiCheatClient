package dev.aicheatclient.render;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Matrix4f;
public final class Render3D {
 private Render3D(){}
 public static void line(MatrixStack m,VertexConsumer v,double ax,double ay,double az,double bx,double by,double bz,int c,float alpha){
 Matrix4f mat=m.peek().getPositionMatrix();int a=Math.max(0,Math.min(255,Math.round(alpha*255)));float r=Palette.red(c),g=Palette.green(c),b=Palette.blue(c);
 v.vertex(mat,(float)ax,(float)ay,(float)az).color(r,g,b,a).normal(m.peek().getNormalMatrix(),0.0F,1.0F,0.0F).next();v.vertex(mat,(float)bx,(float)by,(float)bz).color(r,g,b,a).normal(m.peek().getNormalMatrix(),0.0F,1.0F,0.0F).next();}
 public static void box(MatrixStack m,VertexConsumer v,net.minecraft.util.math.Box box,int color,float alpha){
  double x1=box.minX,y1=box.minY,z1=box.minZ,x2=box.maxX,y2=box.maxY,z2=box.maxZ;
  line(m,v,x1,y1,z1,x2,y1,z1,color,alpha);line(m,v,x2,y1,z1,x2,y1,z2,color,alpha);
  line(m,v,x2,y1,z2,x1,y1,z2,color,alpha);line(m,v,x1,y1,z2,x1,y1,z1,color,alpha);
  line(m,v,x1,y2,z1,x2,y2,z1,color,alpha);line(m,v,x2,y2,z1,x2,y2,z2,color,alpha);
  line(m,v,x2,y2,z2,x1,y2,z2,color,alpha);line(m,v,x1,y2,z2,x1,y2,z1,color,alpha);
  line(m,v,x1,y1,z1,x1,y2,z1,color,alpha);line(m,v,x2,y1,z1,x2,y2,z1,color,alpha);
  line(m,v,x2,y1,z2,x2,y2,z2,color,alpha);line(m,v,x1,y1,z2,x1,y2,z2,color,alpha);
 }
 public static void circle(MatrixStack m,VertexConsumer v,double cx,double y,double cz,double radius,int c,float alpha,double phase,int segments){
 double px=cx+Math.cos(phase)*radius,pz=cz+Math.sin(phase)*radius;for(int i=1;i<=segments;i++){double a=phase+Math.PI*2*i/segments,nx=cx+Math.cos(a)*radius,nz=cz+Math.sin(a)*radius;line(m,v,px,y,pz,nx,y,nz,c,alpha);px=nx;pz=nz;}}
 public static void diamond(MatrixStack m,VertexConsumer v,double x,double y,double z,double radius,double height,int c,float alpha,double rotation){
 double[][] p=new double[6][3];p[0]=new double[]{x,y+height,z};p[1]=new double[]{x,y-height,z};for(int i=0;i<4;i++){double a=rotation+Math.PI*.5*i;p[i+2]=new double[]{x+Math.cos(a)*radius,y,z+Math.sin(a)*radius};}
 for(int i=0;i<4;i++){int n=(i+1)%4+2;edge(m,v,p[0],p[i+2],c,alpha);edge(m,v,p[1],p[i+2],c,alpha);edge(m,v,p[i+2],p[n],c,alpha);}}
 private static void edge(MatrixStack m,VertexConsumer v,double[] a,double[] b,int c,float alpha){line(m,v,a[0],a[1],a[2],b[0],b[1],b[2],c,alpha);}
}