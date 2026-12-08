package com.archimede.drivelink

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

private val NightRed=Color(0xFFFF1633)
private val NightInk=Color(0xFFF1F1F4)
private val NightMuted=Color(0xFFB7B9BE)
@Composable internal fun GtTheme(dark:Boolean,content:@Composable ()->Unit) {
    val colors=if(dark) darkColorScheme(primary=NightRed,onPrimary=Color.White,background=Color(0xFF07080A),surface=Color(0xFF101215),onBackground=NightInk,onSurface=NightInk,onSurfaceVariant=NightMuted,secondaryContainer=Color(0xFF500D18),outline=Color(0xFF777981))
    else lightColorScheme(primary=Color(0xFFC5122B),onPrimary=Color.White,background=Color(0xFFE5E8ED),surface=Color(0xFFF9FAFB),onBackground=Color(0xFF202126),onSurface=Color(0xFF202126),onSurfaceVariant=Color(0xFF555961),secondaryContainer=Color(0xFFF8DDE1),outline=Color(0xFF777981))
    MaterialTheme(colorScheme=colors,content=content)
}
@Composable private fun isNight()=MaterialTheme.colorScheme.background.red<.5f
@Composable internal fun GtIcon(id:Int,size:Dp=26.dp,tint:Color=MaterialTheme.colorScheme.onSurfaceVariant) {
    Icon(painterResource(id),contentDescription=null,modifier=Modifier.size(size),tint=tint)
}
@Composable internal fun GtHeader(modifier:Modifier,dark:Boolean) {
    val red=MaterialTheme.colorScheme.primary
    val ink=MaterialTheme.colorScheme.onSurface
    Box(modifier.heightIn(min=68.dp).drawBehind {
        val w=size.width;val h=size.height
        val cell=8.dp.toPx()
        val metal=if(dark)Color(0xFF777981) else Color(0xFF90939A)
        for(row in 0..5) for(col in 0..10) {
            val x=w*.67f+col*cell*1.52f
            val y=cell*.8f+row*cell*1.73f+(if(col%2==0)0f else cell*.865f)
            if(x<w&&y<h&&x>w*.65f+(h-y)*.34f) {
                val p=Path()
                for(i in 0..5) { val a=i*Math.PI/3;val px=x+cell*cos(a).toFloat();val py=y+cell*sin(a).toFloat();if(i==0)p.moveTo(px,py)else p.lineTo(px,py) }
                p.close();drawPath(p,metal.copy(alpha=.17f*(1-(x-w*.67f)/(w*.5f)).coerceIn(.1f,1f)),style=Stroke(.7.dp.toPx()))
            }
        }
        val line=Path().apply {moveTo(0f,h-1.dp.toPx());lineTo(w*.59f,h-1.dp.toPx());cubicTo(w*.70f,h-1.dp.toPx(),w*.73f,h*.12f,w*.84f,h*.12f);lineTo(w,h*.12f)}
        drawPath(line,red.copy(alpha=.10f),style=Stroke(7.dp.toPx()))
        drawPath(line,Brush.horizontalGradient(listOf(metal.copy(alpha=.25f),red,red.copy(alpha=.03f))),style=Stroke(1.3.dp.toPx()))
    }.padding(horizontal=13.dp,vertical=10.dp),contentAlignment=Alignment.CenterStart) {
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(9.dp)) {
            Canvas(Modifier.size(34.dp,26.dp)) {
                val stride=size.width/3.3f
                for(i in 0..2) {val x=i*stride;val p=Path().apply{moveTo(x+stride*.7f,0f);lineTo(x+stride*1.28f,0f);lineTo(x+stride*.58f,size.height);lineTo(x,size.height);close()};drawPath(p,Brush.verticalGradient(listOf(red,red.copy(alpha=.85f))))}
            }
            Column {
                Row {
                    Text("Drive",color=ink,fontSize=31.sp,fontStyle=FontStyle.Italic,fontWeight=FontWeight.Black,letterSpacing=(-1).sp,lineHeight=35.sp)
                    Text("Link",color=red,fontSize=31.sp,fontStyle=FontStyle.Italic,fontWeight=FontWeight.Black,letterSpacing=(-1).sp,lineHeight=35.sp)
                }
                Text("BLUETOOTH & PHONE HUB",fontSize=8.sp,letterSpacing=1.7.sp,fontStyle=FontStyle.Italic,color=MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
@Composable internal fun GtPanel(accent:Boolean=false,content:@Composable ColumnScope.()->Unit) {
    val dark=isNight();val scheme=MaterialTheme.colorScheme;val shape=RoundedCornerShape(12.dp)
    val fill=if(dark) Brush.verticalGradient(listOf(Color(0xFF1A2026),Color(0xFF0C1116),Color(0xFF05080B))) else Brush.verticalGradient(listOf(Color.White,Color(0xFFF3F5F7),Color(0xFFDDE1E6)))
    val edge=if(accent&&dark) Brush.linearGradient(listOf(Color(0xFF777981),Color(0xFF4A4D52),scheme.primary.copy(alpha=.7f),Color(0xFF777981))) else Brush.verticalGradient(listOf(scheme.outline.copy(alpha=.85f),scheme.outline.copy(alpha=.4f),scheme.outline.copy(alpha=.7f)))
    Column(Modifier.fillMaxWidth().clip(shape).background(fill).drawBehind {
        if(accent&&dark) drawRect(Brush.radialGradient(listOf(scheme.primary.copy(alpha=.33f),scheme.primary.copy(alpha=.09f),Color.Transparent),center=Offset(0f,size.height),radius=size.width*.43f))
    }.border(1.dp,edge,shape).padding(13.dp),verticalArrangement=Arrangement.spacedBy(8.dp),content=content)
}
@Composable internal fun GtMedallion(id:Int,active:Boolean=false,size:Dp=52.dp,disabled:Boolean=false) {
    val s=MaterialTheme.colorScheme;val dark=isNight()
    val bg=if(dark) Brush.radialGradient(if(active)listOf(Color(0xFF4C1421),Color(0xFF19090E),Color(0xFF050608))else listOf(Color(0xFF303940),Color(0xFF11171C),Color(0xFF080B0E))) else Brush.verticalGradient(listOf(Color.White,if(active)s.secondaryContainer else Color(0xFFDDE1E6)))
    Box(Modifier.size(size).background(bg,CircleShape).border(1.dp,Brush.linearGradient(listOf(s.outline.copy(alpha=.85f),if(active)s.primary else s.outline.copy(alpha=.3f))),CircleShape),contentAlignment=Alignment.Center) {
        GtIcon(id,size*.55f,if(disabled)s.onSurfaceVariant.copy(alpha=.4f) else if(active)s.primary else s.onSurface)
    }
}
@Composable internal fun GtHeading(id:Int,title:String,subtitle:String,active:Boolean=false,status:String?=null) {
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(11.dp)) {
        GtMedallion(id,active)
        Column(Modifier.weight(1f)) {
            Text(title,fontSize=20.sp,fontWeight=FontWeight.Bold,lineHeight=24.sp)
            Text(subtitle,fontSize=12.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,lineHeight=16.sp)
        }
        if(status!=null) Box(Modifier.widthIn(max=104.dp).border(1.dp,MaterialTheme.colorScheme.outline.copy(alpha=.45f),RoundedCornerShape(18.dp)).padding(horizontal=9.dp,vertical=7.dp)) {
            Text(status,fontSize=11.sp,fontWeight=FontWeight.Medium,textAlign=TextAlign.Center,lineHeight=14.sp)
        }
    }
}
@Composable internal fun GtRule() { HorizontalDivider(color=MaterialTheme.colorScheme.outline.copy(alpha=.35f),thickness=.7.dp) }
@Composable internal fun GtLine(id:Int,label:String,value:String) {
    Row(Modifier.fillMaxWidth().heightIn(min=36.dp).padding(horizontal=2.dp,vertical=4.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(9.dp)) {
        GtIcon(id,20.dp)
        Text(label,Modifier.weight(1f),fontSize=13.sp,lineHeight=17.sp)
        Text(value,Modifier.weight(.88f),fontSize=12.sp,lineHeight=16.sp,color=MaterialTheme.colorScheme.onSurfaceVariant,textAlign=TextAlign.End)
    }
}
@Composable internal fun GtTile(icon:Int,title:String,subtitle:String) {
    val s=MaterialTheme.colorScheme;val shape=RoundedCornerShape(8.dp)
    Row(Modifier.fillMaxWidth().background(if(isNight())Brush.verticalGradient(listOf(Color(0xFF182027),Color(0xFF090D11)))else Brush.verticalGradient(listOf(Color.White,Color(0xFFE8EBEF))),shape).border(.7.dp,s.outline.copy(alpha=.55f),shape).padding(10.dp).heightIn(min=38.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)) {
        GtIcon(icon,27.dp,s.onSurface)
        Column(Modifier.weight(1f)) {
            Text(title,fontSize=15.sp,fontWeight=FontWeight.SemiBold)
            Text(subtitle,fontSize=12.sp,color=s.onSurfaceVariant)
        }
    }
}
@Composable internal fun GtEmpty(title:String,subtitle:String) {
    Column(Modifier.fillMaxWidth().padding(vertical=10.dp,horizontal=4.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Text(title,fontSize=15.sp,fontWeight=FontWeight.SemiBold)
        Text(subtitle,fontSize=13.sp,lineHeight=18.sp,color=MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
@Composable internal fun GtMenu(id:Int,title:String,subtitle:String,highlight:Boolean=false,onClick:()->Unit) {
    val s=MaterialTheme.colorScheme;val shape=RoundedCornerShape(9.dp)
    Row(Modifier.fillMaxWidth().then(if(highlight)Modifier.background(Brush.horizontalGradient(listOf(s.secondaryContainer,s.surface)),shape).border(.8.dp,s.primary.copy(alpha=.7f),shape)else Modifier).clip(shape).clickable(role=Role.Button,onClick=onClick).heightIn(min=48.dp).padding(horizontal=8.dp,vertical=5.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
        GtIcon(id,24.dp,if(highlight)s.primary else s.onSurface)
        Column(Modifier.weight(1f)){Text(title,fontSize=15.sp,fontWeight=FontWeight.SemiBold);Text(subtitle,fontSize=12.sp,color=s.onSurfaceVariant)}
        GtIcon(R.drawable.gt_chevron,17.dp,s.onSurfaceVariant)
    }
}
@Composable internal fun GtAction(label:String,id:Int,enabled:Boolean=true,onClick:()->Unit) {
    val s=MaterialTheme.colorScheme;val shape=RoundedCornerShape(9.dp)
    Row(Modifier.fillMaxWidth().clip(shape).background(Brush.horizontalGradient(listOf(s.secondaryContainer,s.surface))).border(1.dp,s.primary.copy(alpha=if(enabled).65f else .2f),shape).clickable(enabled=enabled,role=Role.Button,onClick=onClick).heightIn(min=48.dp).padding(9.dp),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(9.dp)) {
        GtIcon(id,21.dp,s.primary.copy(alpha=if(enabled)1f else .45f))
        Text(label,Modifier.weight(1f),fontWeight=FontWeight.SemiBold,fontSize=14.sp,color=s.onSurface.copy(alpha=if(enabled)1f else .5f))
        GtIcon(R.drawable.gt_chevron,17.dp)
    }
}
@Composable internal fun GtTab(label:String,id:Int,selected:Boolean,modifier:Modifier=Modifier,onClick:()->Unit) {
    val s=MaterialTheme.colorScheme;val shape=RoundedCornerShape(11.dp)
    val fill=if(isNight()) {if(selected)Brush.verticalGradient(listOf(Color(0xFF4D111E),Color(0xFF17090F),Color(0xFF0B0609)))else Brush.verticalGradient(listOf(Color(0xFF1B2229),Color(0xFF080B0E)))} else Brush.verticalGradient(listOf(if(selected)s.secondaryContainer else Color.White,s.surface))
    val ink=if(selected)s.primary else s.onSurface
    Column(modifier.clip(shape).background(fill).border(1.dp,if(selected)s.primary else s.outline.copy(alpha=.20f),shape).clickable(role=Role.Tab,onClick=onClick).heightIn(min=66.dp).padding(horizontal=1.dp,vertical=7.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(5.dp)) {
        GtIcon(id,24.dp,ink)
        Text(label,fontSize=10.sp,fontWeight=if(selected)FontWeight.Bold else FontWeight.Medium,color=ink,maxLines=2,textAlign=TextAlign.Center,lineHeight=12.sp)
        Box(Modifier.width(25.dp).height(2.dp).background(if(selected)s.primary else s.outline.copy(alpha=.6f),CircleShape))
    }
}
@Composable internal fun GtDock(items:List<Pair<String,Int>>,selected:Int,onSelect:(Int)->Unit) {
    val s=MaterialTheme.colorScheme;val dark=isNight();val shape=RoundedCornerShape(15.dp)
    Column(Modifier.fillMaxWidth().padding(bottom=4.dp)) {
        Canvas(Modifier.fillMaxWidth().height(9.dp)) {
            val w=size.width;val h=size.height
            val p=Path().apply{moveTo(0f,h);lineTo(w*.34f,h);cubicTo(w*.38f,h,w*.38f,1.dp.toPx(),w*.42f,1.dp.toPx());lineTo(w*.58f,1.dp.toPx());cubicTo(w*.62f,1.dp.toPx(),w*.62f,h,w*.66f,h);lineTo(w,h)}
            drawPath(p,s.primary.copy(alpha=.16f),style=Stroke(5.dp.toPx()))
            drawPath(p,Brush.horizontalGradient(listOf(s.primary.copy(alpha=.25f),s.primary,s.primary.copy(alpha=.25f))),style=Stroke(1.5.dp.toPx()))
        }
        Row(Modifier.fillMaxWidth().background(if(dark)Brush.verticalGradient(listOf(Color(0xFF17191D),Color.Black))else Brush.verticalGradient(listOf(Color.White,Color(0xFFE0E3E7))),shape).border(1.dp,s.outline.copy(alpha=.7f),shape).padding(3.dp),horizontalArrangement=Arrangement.spacedBy(3.dp)) {
            items.forEachIndexed{i,p->GtTab(p.first,p.second,i==selected,Modifier.weight(1f)){onSelect(i)}}
        }
    }
}
