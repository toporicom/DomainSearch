package ru.mirea.kt.ribo.domainsearch;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;

public class DomainAdapter extends RecyclerView.Adapter<DomainAdapter.DomainViewHolder> {

    private Context context;
    private ArrayList<String> domains;
    private WebView webView;
    private Button closeButton;

    public DomainAdapter(Context context, ArrayList<String> domains, WebView webView, Button closeButton) {
        this.context = context;
        this.domains = domains;
        this.webView = webView;
        this.closeButton = closeButton;
    }

    @Override
    public DomainViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.domain_list_item, parent, false);
        return new DomainViewHolder(view);
    }

    @Override
    public void onBindViewHolder(DomainViewHolder holder, int position) {
        String domain = domains.get(position);

        String siteDomain = domain;

        if (!siteDomain.contains(".")) {
            siteDomain = siteDomain + ".com";
        }

        holder.domainName.setText(siteDomain);

        loadFavicon(siteDomain, holder.favicon);

        String finalSiteDomain = siteDomain;

        holder.itemView.setOnClickListener(v -> {
            webView.setVisibility(View.VISIBLE);
            closeButton.setVisibility(View.VISIBLE);

            webView.loadUrl("https://" + finalSiteDomain);
        });
    }

    @Override
    public int getItemCount() {
        return domains.size();
    }

    private void loadFavicon(String domain, ImageView imageView) {
        new Thread(() -> {
            try {
                String faviconUrl = "https://www.google.com/s2/favicons?sz=64&domain=" + domain;

                InputStream inputStream = new URL(faviconUrl).openStream();
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

                imageView.post(() -> imageView.setImageBitmap(bitmap));

            } catch (Exception e) {
                imageView.post(() -> imageView.setImageResource(android.R.drawable.ic_menu_search));
            }
        }).start();
    }

    public static class DomainViewHolder extends RecyclerView.ViewHolder {

        ImageView favicon;
        TextView domainName;

        public DomainViewHolder(View itemView) {
            super(itemView);

            favicon = itemView.findViewById(R.id.favicon);
            domainName = itemView.findViewById(R.id.domain_name);
            }
    }
}