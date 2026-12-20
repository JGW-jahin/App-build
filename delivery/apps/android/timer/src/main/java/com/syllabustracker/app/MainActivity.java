package com.syllabustracker.app;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.webkit.*;
import android.view.*;
import android.content.*;
import android.net.Uri;
import android.widget.*;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import org.json.JSONObject;
import java.net.*;
import java.io.*;
import java.util.concurrent.*;

public final class MainActivity extends Activity {
  private static final String HOME = "https://syllabusandtimetracker.vercel.app/";
  private static final String UPDATE_ORIGIN = "https://timer-app-update.vercel.app";
  private static final String APP_ID = "timer-android";
  private static final String PLATFORM = "android";
  private WebView web;
  private final ExecutorService worker = Executors.newSingleThreadExecutor();
  private Handler handler;
  private String latest = "Checking…";
  private long lastCheck = 0;
  @Override public void onCreate(Bundle state) {
    super.onCreate(state);
    getWindow().setStatusBarColor(Color.rgb(20, 90, 180)); getWindow().setNavigationBarColor(Color.BLACK);
    handler = new Handler(Looper.getMainLooper()); web = new WebView(this); web.setBackgroundColor(Color.WHITE);
    WebSettings s = web.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setDatabaseEnabled(true); s.setLoadWithOverviewMode(true); s.setUseWideViewPort(true); s.setSupportZoom(false); s.setJavaScriptCanOpenWindowsAutomatically(false); s.setSupportMultipleWindows(false); s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
    web.setWebViewClient(new WebViewClient() {
      @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) { Uri u=req.getUrl(); String host=u.getHost(); if ("https".equalsIgnoreCase(u.getScheme()) && "syllabusandtimetracker.vercel.app".equalsIgnoreCase(host)) return false; try { startActivity(new Intent(Intent.ACTION_VIEW,u)); } catch(Exception ignored) {} return true; }
      @Override public void onReceivedSslError(WebView v, SslErrorHandler h, android.net.http.SslError e) { h.cancel(); }
    });
    web.setWebChromeClient(new WebChromeClient()); FrameLayout root = new FrameLayout(this);
    root.addView(web, new FrameLayout.LayoutParams(-1, -1));
    Button updateButton = new Button(this);
    updateButton.setText("↻  Check for updates");
    updateButton.setTextColor(Color.WHITE);
    updateButton.setAllCaps(false);
    updateButton.setTextSize(13);
    GradientDrawable bg = new GradientDrawable();
    bg.setColor(Color.rgb(35, 115, 235)); bg.setCornerRadius(dp(28));
    updateButton.setBackground(bg);
    updateButton.setElevation(dp(8));
    FrameLayout.LayoutParams buttonParams = new FrameLayout.LayoutParams(-2, dp(48), Gravity.BOTTOM | Gravity.END);
    buttonParams.setMargins(dp(12), dp(12), dp(16), dp(22));
    root.addView(updateButton, buttonParams);
    updateButton.setOnClickListener(v -> {
      Toast.makeText(this, "Checking for updates…", Toast.LENGTH_SHORT).show();
      checkUpdate(true);
    });
    setContentView(root); if (state==null) web.loadUrl(HOME); else web.restoreState(state);
    handler.postDelayed(()->checkUpdate(false),4500); handler.postDelayed(new Runnable(){public void run(){checkUpdate(false);handler.postDelayed(this,30*60*1000L);}},30*60*1000L);
  }
  private int dp(int value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }
  private void checkUpdate(boolean manual) { if (UPDATE_ORIGIN.isEmpty()) { latest="Updater not configured"; if(manual)handler.post(()->new AlertDialog.Builder(this).setMessage(latest).setPositiveButton("OK",null).show()); return; } worker.execute(() -> { HttpURLConnection c=null; try { String q=UPDATE_ORIGIN+"/api/manifest/"+APP_ID+"/"+PLATFORM+"?current="+BuildConfig.VERSION_NAME+"&versionCode="+BuildConfig.VERSION_CODE; c=(HttpURLConnection)new URL(q).openConnection(); c.setConnectTimeout(8000); c.setReadTimeout(10000); c.setRequestMethod("GET"); if(c.getResponseCode()!=200){latest="Update check failed (HTTP "+c.getResponseCode()+")";if(manual)handler.post(()->new AlertDialog.Builder(this).setTitle("Update check").setMessage(latest).setPositiveButton("OK",null).show());return;} ByteArrayOutputStream b=new ByteArrayOutputStream(); try(InputStream in=c.getInputStream()){byte[] buf=new byte[4096];int n;while((n=in.read(buf))>0)b.write(buf,0,n);} JSONObject j=new JSONObject(b.toString("UTF-8")); if(!APP_ID.equals(j.optString("appId"))||!PLATFORM.equals(j.optString("platform"))||!j.optBoolean("available")){latest="No update available";if(manual)handler.post(()->new AlertDialog.Builder(this).setTitle("You’re up to date").setMessage("You are using the latest version: "+BuildConfig.VERSION_NAME).setPositiveButton("OK",null).show());return;} String v=j.optString("latestVersion"),asset=j.optString("downloadUrl");int vc=j.optInt("versionCode",0); if(!asset.startsWith("https://"))return; boolean newer=compareVersion(v,BuildConfig.VERSION_NAME)>0||vc>BuildConfig.VERSION_CODE;if(!newer){latest="Up to date";if(manual)handler.post(()->new AlertDialog.Builder(this).setTitle("You’re up to date").setMessage("You are using the latest version: "+BuildConfig.VERSION_NAME).setPositiveButton("OK",null).show());return;}lastCheck=System.currentTimeMillis();latest=v;handler.post(()->showUpdate(v,j.optString("releaseNotes"),asset,j.optBoolean("mandatory"))); } catch(Exception e){latest="Update check failed: "+e.getMessage();if(manual)handler.post(()->new AlertDialog.Builder(this).setTitle("Update check failed").setMessage(latest).setPositiveButton("OK",null).show());} finally{if(c!=null)c.disconnect();} }); }
  private int compareVersion(String a,String b){try{String[] x=a.replaceFirst("^[vV]","").split("\\."),y=b.replaceFirst("^[vV]","").split("\\.");for(int i=0;i<Math.max(x.length,y.length);i++){int m=i<x.length?Integer.parseInt(x[i].replaceAll("[^0-9].*$","")):0;int n=i<y.length?Integer.parseInt(y[i].replaceAll("[^0-9].*$","")):0;if(m!=n)return Integer.compare(m,n);}}catch(Exception ignored){}return 0;}
  private void showUpdate(String version,String notes,String url,boolean mandatory){AlertDialog.Builder d=new AlertDialog.Builder(this).setTitle("Update available — "+version).setMessage((mandatory?"This update is required.\n\n":"")+notes).setPositiveButton("Update now",(x,w)->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception ignored){}});if(!mandatory)d.setNegativeButton("Later",(x,w)->{});d.setCancelable(!mandatory);d.show();}
  @Override public boolean onCreateOptionsMenu(android.view.Menu menu){menu.add("About / Check for updates").setOnMenuItemClickListener(i->{checkUpdate(true);new AlertDialog.Builder(this).setTitle("About Syllabus Tracker").setMessage("Version: "+BuildConfig.VERSION_NAME+"\nUpdate status: "+latest).setPositiveButton("Check now",(d,w)->checkUpdate(true)).setNegativeButton("Close",null).show();return true;});return true;}
  @Override public void onBackPressed(){if(web!=null&&web.canGoBack())web.goBack();else super.onBackPressed();}
  @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);if(web!=null)web.saveState(out);}
  @Override protected void onDestroy(){if(handler!=null)handler.removeCallbacksAndMessages(null);worker.shutdownNow();if(web!=null)web.destroy();super.onDestroy();}
}
