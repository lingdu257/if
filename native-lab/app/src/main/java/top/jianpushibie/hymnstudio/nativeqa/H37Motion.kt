package top.jianpushibie.hymnstudio.nativeqa

import android.graphics.Rect
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.view.animation.*
import android.widget.ScrollView
import kotlin.random.Random

/** Same draw-time matrix ownership as the H37 Activity path; no page alpha animation. */
internal class H37Motion {
    private val bag=H37MotionMath.FamilyBag()
    private val owned=mutableMapOf<View,Animation>()
    private var generation=0
    private data class Item(val view:View,val rect:H37MotionMath.Rect,val parent:Item?,val group:Boolean,var world:H37MotionMath.Pose?=null)
    fun cancel(){
        generation++
        owned.forEach { (v,a) -> if(v.animation===a)v.clearAnimation() }
        owned.clear()
    }
    fun enter(page:View,companions:List<View>,duration:Long=255L,localScene:Boolean=false){
        cancel()
        val token=generation
        val family=bag.next();val seed=Random.nextInt(1,1000001)
        page.viewTreeObserver.addOnPreDrawListener(object:ViewTreeObserver.OnPreDrawListener{
            override fun onPreDraw():Boolean{
                if(page.viewTreeObserver.isAlive)page.viewTreeObserver.removeOnPreDrawListener(this)
                if(token!=generation || !page.isShown) return true
                animate(page,family,seed,false,duration,localScene)
                companions.forEachIndexed { i,v -> if(v.isShown)animate(v,family,seed+i*31+29,true,duration,localScene) }
                LabJournal.event("p03.motion.family.${H37MotionMath.families[family]}")
                page.postDelayed({if(token==generation)cancel()},duration+40L)
                return true
            }
        })
        page.requestLayout()
    }
    private fun animate(root:View,family:Int,seed:Int,subtle:Boolean,durationMs:Long,localScene:Boolean){
        val pos=IntArray(2);if(!localScene)root.getLocationOnScreen(pos)
        if(root.width<=0||root.height<=0)return
        val rr=H37MotionMath.Rect(pos[0].toDouble(),pos[1].toDouble(),root.width.toDouble(),root.height.toDouble())
        val clip=Rect();if(localScene)clip.set(0,0,root.width,root.height)else if(!root.getGlobalVisibleRect(clip))return
        val items=ArrayList<Item>()
        fun walk(v:View,parent:Item?,limit:Rect,depth:Int){
            if(depth>28||v.visibility!=View.VISIBLE||v.width<=0||v.height<=0)return
            val pt=IntArray(2)
            if(localScene){var n=v;while(n!==root){pt[0]+=n.left;pt[1]+=n.top;n=n.parent as? View?:return}}else v.getLocationOnScreen(pt)
            val local=Rect(pt[0],pt[1],pt[0]+v.width,pt[1]+v.height)
            if(!Rect.intersects(local,limit))return
            val r=H37MotionMath.Rect(pt[0].toDouble(),pt[1].toDouble(),v.width.toDouble(),v.height.toDouble())
            val g=v as? ViewGroup;val scroll=v is ScrollView;val n=g?.childCount?:0
            var next=parent
            if(v!==root&&!scroll&&(n==0||v.background!=null||v.isClickable)){next=Item(v,r,parent,n>0);items.add(next)}
            val childrenClip=Rect(limit)
            if(scroll&&!childrenClip.intersect(local))return
            if(g!=null)for(i in 0 until n)walk(g.getChildAt(i),next,childrenClip,depth+1)
        }
        walk(root,null,clip,0)
        val density=root.resources.displayMetrics.density.toDouble()
        val curve=PathInterpolator(.22f,1f,.36f,1f)
        items.forEachIndexed{ i,it ->
            var world=H37MotionMath.geometry(family,it.rect,rr,i,seed,it.group,density=density)
            if(subtle)world=H37MotionMath.subtle(world)
            it.world=world
            val parent=it.parent
            val local=if(parent?.world!=null)H37MotionMath.relative(world,it.rect,parent.world!!,parent.rect) else world
            val a=AnimationSet(true).apply{
                addAnimation(ScaleAnimation(local.sx.toFloat(),1f,local.sy.toFloat(),1f,Animation.RELATIVE_TO_SELF,.5f,Animation.RELATIVE_TO_SELF,.5f))
                addAnimation(TranslateAnimation(local.dx.toFloat(),0f,local.dy.toFloat(),0f))
                duration=(durationMs-world.delay).coerceAtLeast(80L)
                startOffset=world.delay.toLong()
                interpolator=curve
            }
            owned[it.view]=a;it.view.startAnimation(a)
        }
    }
}
