package ru.mirea.kt.ribo.domainsearch;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.util.ArrayList;

public class SearchActivity extends AppCompatActivity {

    private EditText domainInput;
    private Button searchButton;
    private Button shareButton;
    private RecyclerView recyclerView;

    private ArrayList<String> domains;
    private WebView webView;
    protected final String apiKey = "2c653478-76c7-4213-a890-f708990ca7ef";
    private DomainAdapter adapter;
    private static final String BASE_URL =
            "https://api.domainsdb.info/v1/domains/search";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        domainInput = findViewById(R.id.domain_input);
        searchButton = findViewById(R.id.search_button);
        shareButton = findViewById(R.id.share_button);
        recyclerView = findViewById(R.id.domain_recycler);
        Button closeButton = findViewById(R.id.closeWebViewButton);

        webView = findViewById(R.id.webBrowser);

        webView.setWebViewClient(new WebViewClient());
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setLoadsImagesAutomatically(true);
        webView.getSettings().setMixedContentMode(
                android.webkit.WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
        );

        domains = new ArrayList<>();
        adapter = new DomainAdapter(this, domains, webView, closeButton);


        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        searchButton.setOnClickListener(v -> searchDomains());

        shareButton.setOnClickListener(v -> shareDomains());

        closeButton.setOnClickListener(v -> {
            webView.setVisibility(View.GONE);
            closeButton.setVisibility(View.GONE);
        });
    }

    private void searchDomains() {
        try {
            String query = domainInput.getText().toString().trim();

            if (query.isEmpty()) {
                Toast.makeText(this, "Введите часть домена", Toast.LENGTH_SHORT).show();
                return;
            }

            String encodedQuery = URLEncoder.encode(query, "UTF-8");

            String address = BASE_URL
                    + "?domain=" + encodedQuery
                    + "&limit=10";


            HTTPRunnable httpRunnable = new HTTPRunnable(address, apiKey);

            Thread thread = new Thread(httpRunnable);
            thread.start();
            thread.join();

            String response = httpRunnable.getResponseBody();


            if (response == null || response.isEmpty()) {
                Toast.makeText(this, "Пустой ответ от сервера", Toast.LENGTH_LONG).show();
                return;
            }
            Log.i("DOMAINS_RESPONSE", response);

            JSONObject jsonObject = new JSONObject(response);

            if (!jsonObject.has("domains")) {
                Toast.makeText(this, "API не вернул список доменов", Toast.LENGTH_LONG).show();
                return;
            }

            JSONArray jsonArray = jsonObject.getJSONArray("domains");

            domains.clear();

            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject domainObject = jsonArray.getJSONObject(i);

                String domain = domainObject.getString("domain");

                Log.i("FOUND_DOMAIN", domain);

                domains.add(domain);
            }


            adapter.notifyDataSetChanged();

            if (domains.size() == 0) {
                Toast.makeText(this, "Домены не найдены", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Найдено доменов: " + domains.size(), Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e("SEARCH_ERROR", "Ошибка поиска", e);
            Toast.makeText(this, "Ошибка поиска: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void shareDomains() {
        if (domains.isEmpty()) {
            Toast.makeText(this, "Список пуст", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder text = new StringBuilder();
        text.append("Найденные домены:\n\n");

        for (String domain : domains) {
            text.append(domain).append("\n");
        }

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, text.toString());

        startActivity(Intent.createChooser(intent, "Поделиться через"));
    }
}