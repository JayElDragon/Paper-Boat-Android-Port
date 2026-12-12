package dev.net64.paperboat

import android.app.Activity
import android.app.Dialog
import android.graphics.*
import android.graphics.drawable.ColorDrawable
import android.view.*
import android.widget.FrameLayout
import kotlin.math.*

object CampaignPicker {
    fun show(host: Activity, sounds: MenuSounds, entries: Map<String,String>, current: String, play: (String) -> Unit) {
        val dialog = Dialog(host, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        val stage = CampaignStage(host, sounds, entries.toList(), current, { dialog.cancel() }) { id ->
            dialog.dismiss()
            play(id)
        }
        dialog.setContentView(stage,FrameLayout.LayoutParams(-1,-1))
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.BLACK))
            setLayout(-1,-1)
        }
        dialog.show()
        dialog.window?.let {
            androidx.core.view.WindowInsetsControllerCompat(it, it.decorView).apply {
                systemBarsBehavior = androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
            }
        }
        stage.requestFocus()
    }
}

private class CampaignStage(host: Activity, val sounds: MenuSounds, val entries: List<Pair<String,String>>,
    val current: String, val back: () -> Unit, val launch: (String) -> Unit) : View(host) {
    private val art = BitmapFactory.decodeResource(resources,R.drawable.options_home_clean)
    private val hand = BitmapFactory.decodeResource(resources,R.drawable.menu_hand,
        BitmapFactory.Options().apply { inSampleSize=4 })
    private val footer = BitmapFactory.decodeResource(resources,R.drawable.settings_tabs_background)
    private val texture = BitmapFactory.decodeResource(resources,R.drawable.cheats_blank_panel)
    private val paper = BitmapShader(Bitmap.createBitmap(texture,170,120,930,700), Shader.TileMode.REPEAT,Shader.TileMode.REPEAT)
        .apply { setLocalMatrix(Matrix().apply { setScale(.49f,.49f) }) }
    private val pen = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { strokeJoin=Paint.Join.ROUND }
    private val ink = Color.rgb(22,15,30)
    private val face = Typeface.create("sans-serif-black",Typeface.NORMAL)
    private var selected = entries.indexOfFirst { it.first==current }.coerceAtLeast(0)
    private var first = (selected-4).coerceAtLeast(0)
    private var scale = 1f
    private var dx = 0f
    private var dy = 0f
    private var committed = false
    private var down = -1
    private var startY=0f
    private var scrolled=false
    private val help = listOf("Play the original adventure.", "Master Quest 1.5.1.1  •  Experimental",
        "Master Quest Jr. 1.5.1.2  •  Experimental", "Dark Star Edition 1.5.3h5  •  Experimental",
        "Pro Mode 0.1.6  •  Experimental")
    init {
        isFocusable=true
        isFocusableInTouchMode=true
        contentDescription="Select Campaign, "+entries[selected].second
    }

    private fun cut(x:Float,y:Float,w:Float,h:Float,seed:Int):Path {
        val p=Path()
        val r=java.util.Random(seed.toLong())
        p.moveTo(x+14,y)
        for (i in 1..16) p.lineTo(x+14+(w-28)*i/16f, y+r.nextFloat()*3-1.5f)
        p.lineTo(x+w-6,y+2); p.lineTo(x+w-7,y+6); p.lineTo(x+w-1,y+h*.35f)
        p.lineTo(x+w-3,y+h*.48f); p.lineTo(x+w,y+h*.61f); p.lineTo(x+w-7,y+h-6)
        p.lineTo(x+w-6,y+h-3); p.lineTo(x+w-14,y+h)
        for(i in 15 downTo 1) p.lineTo(x+14+(w-28)*i/16f,y+h+r.nextFloat()*3-1.5f)
        p.lineTo(x+10,y+h); p.lineTo(x+4,y+h-8);p.lineTo(x+6,y+h-10)
        p.lineTo(x,y+h*.51f);p.lineTo(x+5,y+h*.35f);p.lineTo(x+3,y+10);p.close()
        return p
    }
    private fun paintPath(c:Canvas,p:Path,color:Int,stroke:Float=0f) {
        pen.color=color;pen.style=if(stroke>0) Paint.Style.STROKE else Paint.Style.FILL
        pen.strokeWidth=stroke;c.drawPath(p,pen);pen.style=Paint.Style.FILL
    }
    private fun strip(c:Canvas,p:Path,active:Boolean=false) {
        c.save(); c.translate(1f,4f);paintPath(c,p,0x770b091b,4f);paintPath(c,p,0x770b091b);c.restore()
        if(active)paintPath(c,p,Color.WHITE,10f)
        pen.shader=paper;pen.color=Color.WHITE;c.drawPath(p,pen);pen.shader=null
        if(active)paintPath(c,p,0xeaffd617.toInt())
        paintPath(c,p,if(active)0xffdc301a.toInt() else ink,if(active)4f else 3.1f)
    }
    private fun word(c:Canvas,s:String,x:Float,y:Float,size:Float,maxWidth:Float,heading:Boolean=false) {
        pen.typeface=face;pen.textAlign=Paint.Align.CENTER;pen.textSize=size
        if(pen.measureText(s)>maxWidth)pen.textSize*=maxWidth/pen.measureText(s)
        val base=y-(pen.ascent()+pen.descent())*.5f
        pen.style=Paint.Style.STROKE;pen.strokeWidth=if(heading)12f else 6.5f
        pen.color=if(heading)ink else Color.WHITE
        if(heading)c.drawText(s,x+1,base+4,pen)
        c.drawText(s,x,base,pen)
        pen.style=Paint.Style.FILL;pen.color=if(heading)Color.WHITE else ink;c.drawText(s,x,base,pen)
    }
    private fun icon(c:Canvas,x:Float,y:Float,r:Float,index:Int) {
        val p=Path()
        val color=when(index){0->0xffea3427.toInt();2->0xff48dca3.toInt();3->0xff6647ab.toInt();4->0xffff9331.toInt();else->0xffffd32a.toInt()}
        c.save();c.translate(x,y)
        if(index==0){
            p.moveTo(-r*.85f,-r);p.lineTo(r*.96f,0f);p.lineTo(-r*.85f,r);p.close()
        }else{
            for(k in 0..9){
                val a=(k*36-90)*PI/180;val radius=if(k%2==0)r else r*.58f
                val xx=cos(a).toFloat()*radius;val yy=sin(a).toFloat()*radius
                if(k==0)p.moveTo(xx,yy) else p.lineTo(xx,yy)
            }
            p.close()
        }
        paintPath(c,p,Color.WHITE,10f);paintPath(c,p,ink,6f);paintPath(c,p,color,1.2f);paintPath(c,p,color)
        if(index!=0){
            pen.color=if(index==3)Color.WHITE else ink
            for(sign in listOf(-1,1))c.drawOval(sign*r*.18f-r*.065f,-r*.23f,sign*r*.18f+r*.065f,r*.15f,pen)
        }
        c.restore()
    }
    override fun onDraw(c:Canvas) {
        scale=min(width/833f,height/466f);dx=(width-833*scale)/2;dy=(height-466*scale)/2
        c.save();c.translate(dx,dy);c.scale(scale,scale)
        c.drawBitmap(art,null,RectF(0f,0f,833f,466f),pen)
        val banner=Path().apply {
            moveTo(215f,9f);lineTo(247f,10f);lineTo(268f,5f);lineTo(294f,10f)
            lineTo(314f,7f);lineTo(391f,10f);lineTo(458f,6f);lineTo(514f,9f)
            lineTo(550f,5f);lineTo(580f,9f);lineTo(612f,7f);lineTo(631f,19f)
            lineTo(626f,28f);lineTo(638f,43f);lineTo(627f,59f);lineTo(633f,74f)
            lineTo(624f,84f);lineTo(625f,97f);lineTo(598f,106f);lineTo(553f,102f)
            lineTo(478f,106f);lineTo(420f,103f);lineTo(367f,106f);lineTo(305f,104f)
            lineTo(253f,112f);lineTo(219f,108f);lineTo(214f,98f);lineTo(201f,94f)
            lineTo(207f,79f);lineTo(195f,63f);lineTo(203f,47f);lineTo(197f,31f)
            lineTo(210f,23f);close()
        }
        strip(c,banner)
        icon(c,251f,56f,32f,1);icon(c,583f,56f,32f,1)
        word(c,"Campaigns",417f,52f,54f,235f,true)
        val board=cut(331f,109f,399f,283f,98)
        paintPath(c,board,ink,6f);paintPath(c,board,0xff28253b.toInt())
        for(i in 0 until min(5,entries.size-first)){
            val idx=first+i
            val center=140f+i*55f
            val active=idx==selected
            val x=if(active)334f else 339f
            strip(c,cut(x,center-23.5f,if(active)392f else 382f,47f,49+i),active)
            icon(c,379f,center,17.5f,idx)
            word(c,if(idx==0)"Paper Mario 64" else entries[idx].second,539f,center-1,28.5f,254f)
            if(entries[idx].first==current){
                val mark=Path().apply { moveTo(681f,center);lineTo(688f,center+7);lineTo(702f,center-9) }
                pen.strokeCap=Paint.Cap.ROUND;paintPath(c,mark,ink,10f);paintPath(c,mark,0xff30d776.toInt(),5f)
            }
            if(active)c.drawBitmap(hand,null,RectF(279f,center-29,351f,center+34),pen)
        }
        c.drawBitmap(footer,Rect(349,824,1325,892),RectF(224f,410f,611f,443f),pen)
        pen.color=ink;pen.typeface=Typeface.DEFAULT_BOLD;pen.textSize=17f;pen.textAlign=Paint.Align.CENTER
        val info=help.getOrNull(selected)?:"Imported campaign"
        c.drawText(info,416f,431f,pen)
        if(entries.size>5){
            pen.color=ink;pen.textSize=15f
            c.drawText("${selected+1}/${entries.size}",624f,431f,pen)
        }
        c.restore()
    }
    private fun choose(i:Int){
        if(i==selected||i !in entries.indices)return
        selected=i;first=first.coerceIn(max(0,i-4),i)
        contentDescription="Select Campaign, "+entries[i].second
        sounds.move();invalidate()
    }
    private fun confirm(){
        if(committed)return
        committed=true;sounds.select();launch(entries[selected].first)
    }
    override fun onKeyDown(code:Int,e:KeyEvent):Boolean {
        when(code){
            KeyEvent.KEYCODE_DPAD_UP -> choose((selected+entries.size-1)%entries.size)
            KeyEvent.KEYCODE_DPAD_DOWN -> choose((selected+1)%entries.size)
            KeyEvent.KEYCODE_BUTTON_A,KeyEvent.KEYCODE_BUTTON_START,KeyEvent.KEYCODE_DPAD_CENTER,KeyEvent.KEYCODE_ENTER,KeyEvent.KEYCODE_BUTTON_B,KeyEvent.KEYCODE_BACK -> Unit
            else -> return super.onKeyDown(code,e)
        }
        return true
    }
    override fun onKeyUp(code:Int,e:KeyEvent):Boolean {
        when(code){
            KeyEvent.KEYCODE_BUTTON_B,KeyEvent.KEYCODE_BACK -> back()
            KeyEvent.KEYCODE_BUTTON_A,KeyEvent.KEYCODE_BUTTON_START,KeyEvent.KEYCODE_DPAD_CENTER,KeyEvent.KEYCODE_ENTER -> confirm()
            else -> return super.onKeyUp(code,e)
        }
        return true
    }
    override fun onTouchEvent(e:MotionEvent):Boolean {
        val x=(e.x-dx)/scale;val y=(e.y-dy)/scale
        val hit=when {
            y in 397f..466f && x in 0f..165f -> -2
            y in 397f..466f && x in 675f..833f -> -3
            x in 330f..730f && y>=113f && y<388f -> first+((y-113f)/55).toInt()
            else -> -1
        }
        when(e.actionMasked){
            MotionEvent.ACTION_DOWN->{down=hit;startY=y;scrolled=false;if(hit>=0)choose(hit)}
            MotionEvent.ACTION_MOVE->if(entries.size>5 && down>=0 && abs(y-startY)>38){
                val step=if(y<startY)1 else -1
                first=(first+step).coerceIn(0,entries.size-5)
                choose(selected.coerceIn(first,first+4));invalidate();startY=y;scrolled=true
            }
            MotionEvent.ACTION_UP->if(!scrolled && hit==down) {
                if(hit == -2)back() else if(hit == -3 || hit==selected)confirm()
            }
            MotionEvent.ACTION_CANCEL->down=-1
        }
        return true
    }
}
