package com.example.aplicationiot;


import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.Record;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class MainActivity extends AppCompatActivity {

    Button btnAuto, btnManual;
    Button[] chambres = new Button[4];

    boolean[] etats = new boolean[4];
    boolean modeAuto ;
    ProgressBar p1,p2;
    TextView textProgress1,textProgress2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnAuto = findViewById(R.id.btnAuto);
        btnManual = findViewById(R.id.btnManual);

        chambres[0] = findViewById(R.id.led1);
        chambres[1] = findViewById(R.id.led2);
        chambres[2] = findViewById(R.id.led3);
        chambres[3] = findViewById(R.id.led4);

        p1 = findViewById(R.id.progressBar1);
        p2=findViewById(R.id.progressBar3);
        textProgress1 = findViewById(R.id.progressbartext);
        textProgress2=findViewById(R.id.progresstext);
        btnAuto.setOnClickListener(v -> {
            modeAuto = true;
            setMode s = new setMode();
            s.execute(modeAuto);
            Toast.makeText(this,
                    "Mode automatique activé",
                    Toast.LENGTH_SHORT).show();
        });

        btnManual.setOnClickListener(v -> {
            modeAuto = false;
            setMode s = new setMode();
            s.execute(modeAuto);
            Toast.makeText(this,
                    "Mode manuel activé",
                    Toast.LENGTH_SHORT).show();
        });



        for (int i = 0; i < 4; i++) {
            final int index = i;
            chambres[i].setOnClickListener(v -> {

                if (modeAuto) {
                    Toast.makeText(this,
                            "Activez le mode manuel",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                etats[index] = !etats[index];

                String etat = etats[index]
                        ? "ON" : "OFF";

                chambres[index].setText(
                        "Chambre " + (index + 1)
                                + " - " + etat
                );
                setEclairage e=new setEclairage();
                e.execute(index);
            });
        }
    }
    public class setEclairage extends AsyncTask<Integer,Integer,Boolean>{
        @Override
        protected void onPreExecute() {
            p2.setVisibility(View.VISIBLE);
            textProgress2.setVisibility(View.VISIBLE);
            p2.setProgress(0);
            textProgress2.setText("Loading...");
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            p2.setProgress(values[0]);
            textProgress2.setText(values[0].toString()+"%");
        }

        @Override
        protected void onPostExecute(Boolean aBoolean) {
            p2.setProgress(100);
            textProgress2.setText("Completed");
            p2.setVisibility(View.INVISIBLE);
            textProgress2.setVisibility(View.INVISIBLE);
            if(aBoolean){
                Toast.makeText(MainActivity.this,"Task completed",Toast.LENGTH_SHORT).show();
            }
            else{
                Toast.makeText(MainActivity.this,"Task is not completed",Toast.LENGTH_SHORT).show();
            }

        }

        @Override
        protected Boolean doInBackground(Integer... integers) {
            for(int i=0;i<10;i++){
                Log.i("hello","do");
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                Log.i("hello","done");
                publishProgress(i*10);
            }
            try {
                Log.i("hello",integers[0].toString());
                int id=integers[0]+1;
                Log.i("hello","http://192.168.100.160:2026/manip_chambre/"+String.valueOf(id)+"/get_recent_manip");
                URL lien=new URL("http://192.168.100.160:2026/manip_chambre/"+String.valueOf(id)+"/get_recent_manip");
                HttpURLConnection connect=(HttpURLConnection) lien.openConnection();
                InputStream inputStream=connect.getInputStream();
                BufferedReader reader=new BufferedReader(new InputStreamReader(inputStream));
                StringBuilder result=new StringBuilder();
                String Line =reader.readLine();
                result.append(Line);
                Log.i("hello",result.toString());
                JSONObject manip=new JSONObject(result.toString());
                manip.put("allumee",etats[integers[0]]);
                URL l=new URL("http://192.168.100.160:2026/manip_chambre/update_manip");
                connect=(HttpURLConnection) l.openConnection();
                connect.setRequestMethod("PUT");
                connect.setRequestProperty("Content-Type","application/json");
                connect.setDoOutput(true);
                OutputStream envoi=connect.getOutputStream();
                byte[] message=manip.toString().getBytes(StandardCharsets.UTF_8);
                envoi.write(message,0,message.length);
                int response=connect.getResponseCode();
                if(response!=200){
                    //Toast.makeText(MainActivity.this,"chambre_"+integers[0].toString()+" n'est pas allumée",Toast.LENGTH_SHORT).show();
                    return false;
                }
                else{
                    //Toast.makeText(MainActivity.this,"chambre_"+integers[0].toString()+" est allumée",Toast.LENGTH_SHORT).show();
                    return true;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return false;
        }
    }
    public class setMode extends AsyncTask<Boolean,Integer,Boolean>{
        @Override
        protected void onPreExecute() {
            p1.setVisibility(View.VISIBLE);
            textProgress1.setVisibility(View.VISIBLE);
            p1.setProgress(0);
            textProgress1.setText("Loading...");
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            p1.setProgress(values[0]);
            textProgress1.setText(values[0].toString()+"%");
        }

        @Override
        protected void onPostExecute(Boolean aBoolean) {
            p1.setProgress(100);
            textProgress1.setText("Completed");
            p1.setVisibility(View.INVISIBLE);
            textProgress1.setVisibility(View.INVISIBLE);
            if(aBoolean){
                Toast.makeText(MainActivity.this,"Mode is successfully settled",Toast.LENGTH_SHORT).show();
            }
            else{
                Toast.makeText(MainActivity.this,"Mode is not settled",Toast.LENGTH_SHORT).show();
            }
        }

        @Override
        protected Boolean doInBackground(Boolean... booleans) {
            for (int i = 0; i < 10; i++) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                publishProgress(i * 10);
            }

            try {
                URL lien = new URL("http://192.168.100.160:2026/chambre/get_chambers");
                HttpURLConnection connection = (HttpURLConnection) lien.openConnection();
                InputStream inputStream = connection.getInputStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
                StringBuilder result = new StringBuilder();
                String line = reader.readLine();
                while (line != null) {
                    result.append(line);
                    line = reader.readLine();
                }
                JSONArray jsonArray = new JSONArray(result.toString());
                boolean ok=false;
                for (int j = 0; j < jsonArray.length(); j++) {
                    JSONObject chambre = jsonArray.getJSONObject(j);
                    Log.i("hello",chambre.getString("nom_chambre"));
                    JSONObject objet = new JSONObject();
                    objet.put("chambre", chambre);
                    objet.put("ec_Auto", booleans[0]);
                    objet.put("allumee", false);
                    String chaine = objet.toString();
                    URL l = new URL("http://192.168.100.160:2026/manip_chambre/add_manip_chamber");
                    HttpURLConnection c = (HttpURLConnection) l.openConnection();
                    c.setRequestMethod("POST");
                    c.setRequestProperty("Content-Type", "application/json");
                    c.setDoOutput(true);
                    OutputStream envoi = c.getOutputStream();
                    byte[] input = chaine.getBytes(StandardCharsets.UTF_8);
                    envoi.write(input, 0, input.length);
                    int reponse = c.getResponseCode();
                    if (reponse == 400) {
                        //Toast.makeText(MainActivity.this, "Erreur d'initiaition d'une opération avec la chambre " + chambre.get("nom_chambre"), Toast.LENGTH_SHORT).show();
                        ok= false;
                    }
                    //Toast.makeText(MainActivity.this, "Erreur d'initiaition d'une opération avec la chambre " + chambre.get("nom_chambre"), Toast.LENGTH_SHORT).show();
                    ok= true;
                }
                return ok;
            } catch (Exception e) {
                e.printStackTrace();
            }
            return false;
        }
    }

}
