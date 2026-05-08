package ru.mirea.kt.ribo.domainsearch;

import android.util.Log;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLEncoder;
import java.util.Map;

public class HTTPRunnable implements Runnable {

    private String address;
    private Map<String, String> requestBody;
    private String responseBody;
    private String method;
    private String apiKey;

    public HTTPRunnable(String address, Map<String, String> requestBody) {
        this.address = address;
        this.requestBody = requestBody;
        this.method = "POST";
    }
    public HTTPRunnable(String address, String apiKey) {
        this.address = address;
        this.method = "GET";
        this.apiKey = apiKey;
    }

    public String getResponseBody() {
        return responseBody;
    }

    private String generateStringBody() {
        StringBuilder sbParams = new StringBuilder();

        if (this.requestBody != null && !requestBody.isEmpty()) {
            int i = 0;

            for (String key : this.requestBody.keySet()) {
                try {
                    if (i != 0) {
                        sbParams.append("&");
                    }

                    sbParams.append(key)
                            .append("=")
                            .append(URLEncoder.encode(this.requestBody.get(key), "UTF-8"));

                } catch (UnsupportedEncodingException e) {
                    throw new RuntimeException(e);
                }

                i++;
            }
        }

        return sbParams.toString();
    }

    @Override
    public void run() {
        if (this.address != null && !this.address.isEmpty()) {
            try {
                URL url = new URL(this.address);
                URLConnection connection = url.openConnection();
                HttpURLConnection httpURLConnection = (HttpURLConnection) connection;

                httpURLConnection.setRequestMethod(method);

                if (apiKey != null && !apiKey.isEmpty()) {
                    httpURLConnection.setRequestProperty("X-Api-Key", apiKey);
                }

                if (method.equals("POST")) {
                    httpURLConnection.setDoOutput(true);

                    OutputStreamWriter osw = new OutputStreamWriter(httpURLConnection.getOutputStream());
                    osw.write(generateStringBody());
                    osw.flush();
                    osw.close();
                }

                int responseCode = httpURLConnection.getResponseCode();

                if (responseCode == 200) {
                    BufferedReader br = new BufferedReader(
                            new InputStreamReader(httpURLConnection.getInputStream())
                    );

                    String currentLine;
                    StringBuilder sbResponse = new StringBuilder();

                    while ((currentLine = br.readLine()) != null) {
                        sbResponse.append(currentLine);
                    }

                    responseBody = sbResponse.toString();
                    br.close();

                } else {
                    Log.i("responseCode", "Error, code: " + responseCode);
                }

            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }
}