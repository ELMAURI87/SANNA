package com.mauridev.sanna;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {
    LinearLayout root;
    TextView status;
    int threshold=180;
    @Override public void onCreate(Bundle b){super.onCreate(b);threshold=getSharedPreferences("settings",0).getInt("threshold",180);build();}
    TextView label(String s,int size){TextView v=new TextView(this);v.setText(s);v.setTextColor(Color.rgb(244,245,250));v.setTextSize(size);v.setPadding(0,10,0,10);return v;}
    Button action(String text){Button b=new Button(this);b.setText(text);b.setTextColor(Color.WHITE);b.setBackgroundColor(Color.rgb(54,45,88));b.setAllCaps(false);return b;}
    void build(){
        root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(28,24,28,20);root.setBackgroundColor(Color.rgb(11,14,20));
        ScrollView scroll=new ScrollView(this);scroll.addView(root);setContentView(scroll);
        root.addView(label("MauriAsist",30));root.addView(label("Tu bandeja de voz, local y bajo tu control",16));
        status=label("Lectura local activa cuando concedas acceso a notificaciones",14);status.setTextColor(Color.rgb(97,230,192));root.addView(status);
        root.addView(label("PANEL PRINCIPAL",12));
        Button access=action("Configurar acceso a notificaciones");access.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));root.addView(access);
        Button speak=action("Leer una prueba en español");speak.setOnClickListener(v->SpeechQueue.get(this).speak("Hola. Esta es una prueba de lectura de MauriAsist."));root.addView(speak);
        LinearLayout controls=new LinearLayout(this);controls.setOrientation(LinearLayout.HORIZONTAL);
        Button pause=action("Pausar"),resume=action("Reanudar"),stop=action("Detener");
        pause.setOnClickListener(v->SpeechQueue.get(this).pause());resume.setOnClickListener(v->SpeechQueue.get(this).resume());stop.setOnClickListener(v->SpeechQueue.get(this).stop());
        controls.addView(pause,new LinearLayout.LayoutParams(0,-2,1));controls.addView(resume,new LinearLayout.LayoutParams(0,-2,1));controls.addView(stop,new LinearLayout.LayoutParams(0,-2,1));root.addView(controls);
        root.addView(label("CONFIGURACIÓN",12));
        Button settings=action("Umbral largo: "+threshold+" caracteres");settings.setOnClickListener(v->editThreshold(settings));root.addView(settings);
        Button gemini=action("Configurar Gemini (opcional)");gemini.setOnClickListener(v->geminiDialog());root.addView(gemini);
        Button history=action("Historial local y privacidad");history.setOnClickListener(v->privacyDialog());root.addView(history);
        Button hands=action("Iniciar servicio manual en primer plano");hands.setOnClickListener(v->{if(Build.VERSION.SDK_INT>=26)startForegroundService(new Intent(this,HandsFreeService.class));else startService(new Intent(this,HandsFreeService.class));status.setText("Servicio manual activo; sin wake word continuo.");});root.addView(hands);
        root.addView(label("Solo se procesa la vista previa que Android expone. No se leen chats completos, mensajes eliminados ni archivos multimedia. Gemini no se invoca automáticamente en esta versión.",14));
    }
    void editThreshold(Button b){
        EditText input=new EditText(this);input.setInputType(2);input.setText(String.valueOf(threshold));
        new AlertDialog.Builder(this).setTitle("Umbral de mensaje largo").setMessage("Los mensajes que superen este número de caracteres reciben un aviso/resumen local de la vista previa.").setView(input)
            .setPositiveButton("Guardar",(d,w)->{try{threshold=Math.max(20,Integer.parseInt(input.getText().toString()));getSharedPreferences("settings",0).edit().putInt("threshold",threshold).apply();b.setText("Umbral largo: "+threshold+" caracteres");}catch(Exception ignored){}})
            .setNegativeButton("Cancelar",null).show();
    }
    void geminiDialog(){
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(30,0,30,0);
        EditText key=new EditText(this);key.setHint("API key de Gemini (guardada cifrada)");key.setInputType(129);box.addView(key);
        box.addView(label("La API key se cifra con Android Keystore. Esta versión guarda la clave, pero aún no conecta Gemini al procesamiento automático ni clasifica tarifas gratuitas.",14));
        new AlertDialog.Builder(this).setTitle("Gemini opcional").setView(box)
            .setPositiveButton("Guardar clave",(d,w)->{try{String value=key.getText().toString().trim();if(value.isEmpty())throw new IllegalArgumentException();SecretStore.save(this,value);status.setText("Clave guardada cifrada; integración Gemini pendiente.");}catch(Exception e){status.setText("No se pudo guardar la clave.");}})
            .setNegativeButton("Desactivar",(d,w)->{SecretStore.clear(this);status.setText("Gemini desactivado.");}).show();
    }
    void privacyDialog(){
        String h=getSharedPreferences("history",0).getAll().isEmpty()?"No hay historial local.":"Hay entradas de vistas previas procesadas localmente.";
        new AlertDialog.Builder(this).setTitle("Privacidad e historial").setMessage(h+"\n\nPuedes borrar el historial local en cualquier momento.")
            .setPositiveButton("Borrar historial",(d,w)->getSharedPreferences("history",0).edit().clear().apply()).setNegativeButton("Cerrar",null).show();
    }
}
