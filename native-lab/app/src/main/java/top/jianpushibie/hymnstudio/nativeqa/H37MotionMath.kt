package top.jianpushibie.hymnstudio.nativeqa

import kotlin.math.*
import kotlin.random.Random

/** Native, pure-math port of the active H37 R15/R16 geometry. No system access. */
internal object H37MotionMath {
    val families = listOf("horizontal-flow","vertical-flow","diagonal-weave","radial-unfold","radial-infold","zigzag","fan-left","fan-right","elastic-width","elastic-height","checker-weave","orbit","layered-ripple","soft-scatter","side-fold","staircase","split-iris","wave-roll")
    data class Rect(val x:Double,val y:Double,val w:Double,val h:Double) {
        val cx get()=x+w*.5
        val cy get()=y+h*.5
    }
    data class Pose(val dx:Double,val dy:Double,val sx:Double,val sy:Double,val delay:Int)
    class FamilyBag(private val random:Random=Random.Default) {
        private val bag=mutableListOf<Int>()
        private var last=-1
        fun next():Int {
            if(bag.isEmpty()) {
                bag.addAll(families.indices.shuffled(random))
                if(bag.last()==last){val a=bag[0];bag[0]=bag.last();bag[bag.lastIndex]=a}
            }
            last=bag.removeAt(bag.lastIndex)
            return last
        }
    }
    private fun noise(n:Double):Double {val z=sin(n*127.1+311.7)*43758.5453123;return z-floor(z)}
    fun geometry(family:Int,r:Rect,root:Rect,index:Int,seed:Int,group:Boolean=false,exit:Boolean=false,anchor:Rect?=null,density:Double=1.0):Pose {
        require(family in families.indices && density>0 && root.w>0 && root.h>0)
        val u=((r.cx-root.x)/max(1.0,root.w)).coerceIn(0.0,1.0)
        val v=((r.cy-root.y)/max(1.0,root.h)).coerceIn(0.0,1.0)
        val rx=2*u-1;val ry=2*v-1;val s=if(index%2!=0)1 else -1;val dir=if(seed%2!=0)1 else -1
        val a=noise(seed+index*13.9);val b=noise(seed*1.3+index*17.7);val c=noise(seed*.7+index*23.1)
        var dx:Double;var dy:Double;var sx:Double;var sy:Double
        when(family){
            0->{dx=dir*(16+24*v);dy=ry*12;sx=.74;sy=.9}
            1->{dx=rx*14;dy=dir*(15+30*u);sx=.91;sy=.68}
            2->{dx=s*(15+22*v);dy=dir*(12+17*u);sx=.77;sy=.73}
            3->{dx=-rx*35;dy=-ry*36;sx=.69;sy=.69}
            4->{dx=rx*31;dy=ry*32;sx=.76;sy=.78}
            5->{dx=s*(19+u*13);dy=((index%3-1)*22).toDouble();sx=.78;sy=.84}
            6->{dx=-(12+25*v);dy=(u-.5)*43;sx=.71;sy=.84}
            7->{dx=12+25*v;dy=(.5-u)*43;sx=.71;sy=.84}
            8->{dx=dir*(14+19*u);dy=ry*11;sx=.57;sy=1.10}
            9->{dx=rx*11;dy=dir*(14+21*v);sx=1.08;sy=.57}
            10->{dx=s*(13+15*u);dy=(if(index/2%2!=0)1 else -1)*(13+15*v);sx=.72;sy=.78}
            11->{dx=-ry*33*dir;dy=rx*33*dir;sx=.83;sy=.73}
            12->{dx=cos((u+v)*PI*2)*24;dy=sin((u+v)*PI*2)*26;sx=.76;sy=.76}
            13->{dx=(a-.5)*65;dy=(b-.5)*65;sx=.66+c*.20;sy=.66+a*.23}
            14->{dx=(if(rx<0)-1 else 1)*(25+10*v);dy=ry*17;sx=.59;sy=.91}
            15->{dx=(if(floor(v*5).toInt()%2!=0)1 else -1)*(12+22*u);dy=dir*(10+23*v);sx=.78;sy=.65}
            16->{dx=-rx*33;dy=(if(ry<0)-25 else 25).toDouble();sx=.70;sy=1.06}
            else->{dx=sin(v*PI*2)*32*dir;dy=cos(u*PI*2)*22;sx=.85;sy=.68}
        }
        dx+=(a-.5)*19;dy+=(b-.5)*17;sx+=(c-.5)*.18;sy+=(a-.5)*.18
        if(anchor!=null){dx=dx*.70+((anchor.cx-r.cx)/max(1.0,density)*.10).coerceIn(-23.0,23.0);dy=dy*.70+((anchor.cy-r.cy)/max(1.0,density)*.10).coerceIn(-27.0,27.0)}
        if(group){dx*=.72;dy*=.72;sx=1+(sx-1)*.74;sy=1+(sy-1)*.74}
        if(exit){dx*=-.77;dy*=-.77;sx=1+(sx-1)*.73;sy=1+(sy-1)*.73}
        val maxX=max(density*12,min(density*42,root.w*.17));val maxY=max(density*12,min(density*46,root.h*.12))
        dx=(dx*density*.82).coerceIn(-maxX,maxX);dy=(dy*density*.82).coerceIn(-maxY,maxY)
        if(abs(dx)<density*3 && abs(dy)<density*3)dx=density*s*6
        return Pose(dx,dy,sx.coerceIn(.52,1.14),sy.coerceIn(.52,1.14),floor((a*.55+v*.45)*28+.5).toInt())
    }
    fun subtle(p:Pose)=p.copy(dx=p.dx*.48,dy=p.dy*.48,sx=1+(p.sx-1)*.48,sy=1+(p.sy-1)*.48)
    fun relative(p:Pose,r:Rect,parent:Pose,parentRect:Rect)=p.copy(
        dx=(r.cx+p.dx-parentRect.cx-parent.dx)/parent.sx+parentRect.cx-r.cx,
        dy=(r.cy+p.dy-parentRect.cy-parent.dy)/parent.sy+parentRect.cy-r.cy,
        sx=p.sx/parent.sx,sy=p.sy/parent.sy
    )
}
