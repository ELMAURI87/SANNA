package com.mauridev.sanna;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import java.util.*;

public final class SpeechQueue {
    private static SpeechQueue instance;
    private TextToSpeech tts;
    private final Queue<String> queue=new ArrayDeque<>();
    private boolean ready;
    private SpeechQueue(Context c){
        tts=new TextToSpeech(c.getApplicationContext(), status->{
            TextToSpeech engine=tts;
            if(status==TextToSpeech.SUCCESS && engine!=null){
                engine.setLanguage(new Locale("es","ES"));
                ready=true;
                drain();
            }
        });
    }
    public static synchronized SpeechQueue get(Context c){if(instance==null)instance=new SpeechQueue(c);return instance;}
    public synchronized void speak(String text){if(text==null||text.trim().isEmpty())return;queue.offer(text.trim());drain();}
    private synchronized void drain(){if(ready&&tts!=null&&!queue.isEmpty()&&!tts.isSpeaking())tts.speak(queue.poll(),TextToSpeech.QUEUE_ADD,null,"mauriasist-"+System.currentTimeMillis());}
    public synchronized void pause(){if(tts!=null)tts.stop();}
    public synchronized void resume(){drain();}
    public synchronized void stop(){queue.clear();if(tts!=null)tts.stop();}
    public synchronized void shutdown(){stop();if(tts!=null)tts.shutdown();tts=null;ready=false;instance=null;}
}
