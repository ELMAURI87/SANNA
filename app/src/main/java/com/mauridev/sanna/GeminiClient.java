package com.mauridev.sanna;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public final class GeminiClient {
    private GeminiClient() {}
    public static String listModels(String apiKey) throws IOException {
        return request("https://generativelanguage.googleapis.com/v1beta/models?key="+URLEncoder.encode(apiKey,"UTF-8"));
    }
    public static String summarize(String apiKey, String modelName, String preview) throws IOException {
        String prompt="Resume en español esta vista previa de notificación. Distingue hechos de inferencias, indica si faltan datos y no inventes.\nVista previa: "+preview;
        String body="{\"contents\":[{\"parts\":[{\"text\":"+json(prompt)+"}]}]}";
        String safeName=modelName.startsWith("models/")?modelName:"models/"+modelName;
        return post("https://generativelanguage.googleapis.com/v1beta/"+safeName+":generateContent?key="+URLEncoder.encode(apiKey,"UTF-8"),body);
    }
    private static String json(String s){
        StringBuilder b=new StringBuilder("\"");
        for(char c:s.toCharArray()){switch(c){case '\\':b.append("\\\\");break;case '\"':b.append("\\\"");break;case '\n':b.append("\\n");break;case '\r':b.append("\\r");break;case '\t':b.append("\\t");break;default:if(c<32)b.append(String.format("\\u%04x",(int)c));else b.append(c);}}
        return b.append('\"').toString();
    }
    private static String request(String url) throws IOException {HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();c.setConnectTimeout(8000);c.setReadTimeout(12000);return read(c);}
    private static String post(String url,String body) throws IOException {HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();c.setConnectTimeout(8000);c.setReadTimeout(20000);c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json");try(OutputStream o=c.getOutputStream()){o.write(body.getBytes(StandardCharsets.UTF_8));}return read(c);}
    private static String read(HttpURLConnection c)throws IOException{int code=c.getResponseCode();InputStream in=code>=400?c.getErrorStream():c.getInputStream();if(in==null)throw new IOException("Gemini HTTP "+code);String out;try(InputStream stream=in;ByteArrayOutputStream b=new ByteArrayOutputStream()){stream.transferTo(b);out=b.toString(StandardCharsets.UTF_8);}if(code>=400)throw new IOException("Gemini HTTP "+code+": "+out);return out;}
}
