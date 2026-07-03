package com.example.yangjing;

import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;
import java.util.Map;

public class BaiduBaike {
    public static  String Baike(String local) throws IOException, JSONException {
        String baike=null;
        String ur1l="https://api.wer.plus/api/dub?t="+local;
        URL url = new URL(ur1l);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        int responseCode = connection.getResponseCode();
        if (responseCode == HttpURLConnection.HTTP_OK) {
            BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String inputLine;
            StringBuilder content = new StringBuilder();
            while ((inputLine = in.readLine()) != null) {
                content.append(inputLine);
            }
            in.close();
            connection.disconnect();
            String res=content.toString();
            JSONObject jsonObject = new JSONObject(res);
            jsonObject= (JSONObject) jsonObject.get("data");
            if(jsonObject.has("text")){
                res= (String) jsonObject.get("text");

                Log.d("",res);
                return res ;
            }
            else{
                Log.d("","百科失败");
                return "nothing";

            }
        }
        Log.d("","百科失败");
        return null;
    }
}
