package com.metamorphose.studio

import android.os.Bundle
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.metamorphose.studio.ai.AiEngineRegistry
import com.metamorphose.studio.ai.EngineState
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Blue=Color(0xFF087BDE)
private val Navy=Color(0xFF102A43)
private val Silver=Color(0xFFF1F5F9)

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState);setContent{StudioApp()}}
}

@Composable
private fun StudioApp(){
 var tab by remember{mutableStateOf("Accueil")}
 val context = LocalContext.current
 val aiRegistry = remember(context) { AiEngineRegistry(context) }
 var engineStates by remember { mutableStateOf<List<EngineState>>(emptyList()) }
 LaunchedEffect(aiRegistry) { engineStates = withContext(Dispatchers.IO) { aiRegistry.initialize() } }
 DisposableEffect(aiRegistry) { onDispose { aiRegistry.close() } }
 MaterialTheme(colorScheme=lightColorScheme(primary=Blue,background=Silver,surface=Color.White)){
  Scaffold(containerColor=Silver,bottomBar={
   NavigationBar(containerColor=Color.White){
    listOf("Accueil","Caméra","Visages","Montage","Voix").forEach{label->
     NavigationBarItem(selected=tab==label,onClick={tab=label},icon={
      Icon(when(label){"Caméra"->Icons.Default.CameraAlt;"Visages"->Icons.Default.Face;"Montage"->Icons.Default.Movie;"Voix"->Icons.Default.GraphicEq;else->Icons.Default.Home},null)
     },label={Text(label)})
    }
   }
  }){padding->
   Column(Modifier.fillMaxSize().padding(padding).padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
    Row(verticalAlignment=Alignment.CenterVertically){
     Column(Modifier.weight(1f)){Text("MÉTAMORPHOSE",fontSize=22.sp,fontWeight=FontWeight.Black,color=Navy);Text("STUDIO • FACE & VOICE",fontSize=10.sp,color=Blue,letterSpacing=2.sp)}
     Surface(color=Color.White,shape=RoundedCornerShape(12.dp)){Text("4K",Modifier.padding(14.dp),color=Blue,fontWeight=FontWeight.Bold)}
    }
    when(tab){
     "Accueil"->HomePanel(onTab={tab=it})
     "Caméra"->InfoPanel("Caméra en direct","Le module CameraX et le suivi ML Kit sont prévus dans cette base. Les effets IA temps réel restent à intégrer.")
     "Visages"->ModelPanel()
     "Montage"->InfoPanel("Video Studio","Le pipeline Media3 est déclaré dans le projet. Le découpage, les effets et l'export doivent encore être reliés à l'interface.")
     "Voix"->VoicePanel()
    }
    AiStatusPanel(engineStates)
   }
  }
 }
}

@Composable private fun HomePanel(onTab:(String)->Unit){
 Column(verticalArrangement=Arrangement.spacedBy(12.dp)){
  Surface(color=Color(0xFFEAF5FF),shape=RoundedCornerShape(24.dp)){
   Column(Modifier.fillMaxWidth().padding(22.dp)){
    Text("Votre image. Votre création.",fontSize=22.sp,fontWeight=FontWeight.Bold,color=Navy)
    Text("Caméra, visages, voix et montage réunis.",color=Color(0xFF587087))
    Spacer(Modifier.height(14.dp))
    Button(onClick={onTab("Caméra")},modifier=Modifier.fillMaxWidth()){Icon(Icons.Default.CameraAlt,null);Spacer(Modifier.width(8.dp));Text("Ouvrir la caméra")}
   }
  }
  listOf("Visages","Montage","Voix").forEach{item->
   Card(onClick={onTab(item)},colors=CardDefaults.cardColors(containerColor=Color.White)){
    Row(Modifier.fillMaxWidth().padding(18.dp),verticalAlignment=Alignment.CenterVertically){
     Icon(when(item){"Visages"->Icons.Default.Face;"Montage"->Icons.Default.Movie;else->Icons.Default.GraphicEq},null,tint=Blue)
     Spacer(Modifier.width(14.dp));Text(item,Modifier.weight(1f),fontWeight=FontWeight.Bold,color=Navy);Icon(Icons.Default.ChevronRight,null,tint=Blue)
    }
   }
  }
  Text("Traitement local prioritaire • aucun téléversement automatique",fontSize=11.sp,color=Color.Gray)
 }
}
@Composable private fun InfoPanel(title:String,detail:String){
 Surface(color=Color.White,shape=RoundedCornerShape(22.dp)){
  Column(Modifier.fillMaxWidth().padding(22.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
   Text(title,fontSize=20.sp,fontWeight=FontWeight.Bold,color=Navy)
   Text(detail,color=Color(0xFF526579))
   Text("État : développement en cours",color=Blue,fontWeight=FontWeight.SemiBold)
  }
 }
}
@Composable private fun ModelPanel(){
 val models=listOf("Chrome","Bleu cristal","Masque géométrique","Visage fantaisie","Cyber","Portrait importé")
 var selected by remember{mutableStateOf("Chrome")}
 Column(verticalArrangement=Arrangement.spacedBy(10.dp)){
  Text("FACE MODELS",fontWeight=FontWeight.Bold,color=Navy)
  Text("Catalogue de styles. Le rendu facial IA temps réel doit encore être branché.",fontSize=12.sp,color=Color.Gray)
  LazyVerticalGrid(columns=GridCells.Fixed(2),verticalArrangement=Arrangement.spacedBy(10.dp),horizontalArrangement=Arrangement.spacedBy(10.dp)){
   items(models){model->Card(onClick={selected=model},colors=CardDefaults.cardColors(containerColor=if(selected==model)Color(0xFFD9EDFF) else Color.White)){
    Column(Modifier.fillMaxWidth().padding(18.dp),horizontalAlignment=Alignment.CenterHorizontally){Icon(Icons.Default.Face,null,tint=Blue);Text(model,color=Navy,fontWeight=FontWeight.SemiBold);if(selected==model)Text("Sélectionné",color=Blue,fontSize=11.sp)}
   }}
  }
 }
}
@Composable private fun VoicePanel(){
 val voices=listOf("Naturelle","Grave","Aiguë","Robot","Radio","Cinématique")
 var selected by remember{mutableStateOf("Naturelle")}
 Column(verticalArrangement=Arrangement.spacedBy(10.dp)){
  Text("VOICE LAB",fontWeight=FontWeight.Bold,color=Navy)
  Text("Profils de démonstration. Le moteur de conversion vocale IA et les modèles restent à intégrer.",fontSize=12.sp,color=Color.Gray)
  voices.forEach{voice->Card(onClick={selected=voice},colors=CardDefaults.cardColors(containerColor=if(selected==voice)Color(0xFFD9EDFF)else Color.White)){
   Row(Modifier.fillMaxWidth().padding(15.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.GraphicEq,null,tint=Blue);Spacer(Modifier.width(12.dp));Text(voice,Modifier.weight(1f),color=Navy);if(selected==voice)Icon(Icons.Default.CheckCircle,null,tint=Blue)}
  }}
 }
}
@Composable
private fun AiStatusPanel(states: List<EngineState>) {
 Surface(color=Color.White,shape=RoundedCornerShape(18.dp)) {
  Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
   Text("MOTEURS IA LOCAUX",fontWeight=FontWeight.Bold,color=Navy)
   if (states.isEmpty()) Text("Initialisation du runtime IA…",fontSize=12.sp,color=Color.Gray)
   states.forEach { state ->
    Row(verticalAlignment=Alignment.CenterVertically) {
     Icon(if(state.ready) Icons.Default.CheckCircle else Icons.Default.HourglassEmpty,null,
       tint=if(state.ready) Color(0xFF16834A) else Color(0xFFB7791F))
     Spacer(Modifier.width(8.dp))
     Column(Modifier.weight(1f)) {
      Text(state.engine.label,fontWeight=FontWeight.SemiBold,color=Navy,fontSize=13.sp)
      Text(state.detail,fontSize=10.sp,color=Color.Gray)
     }
    }
   }
  }
 }
}
