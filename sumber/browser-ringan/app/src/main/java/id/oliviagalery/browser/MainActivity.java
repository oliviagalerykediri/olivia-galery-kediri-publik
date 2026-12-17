package id.oliviagalery.browser;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.*;
import android.net.*;
import android.net.http.SslError;
import android.os.*;
import android.print.*;
import android.provider.*;
import android.speech.RecognizerIntent;
import android.text.*;
import android.util.Base64;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import java.io.*;
import java.net.URLEncoder;
import java.util.*;

/**
 * Browser Ringan Olivia v2.1 — sedetail Chrome, tetap ringan.
 * Android SDK + Chromium System WebView + AndroidX WebKit (Apache-2.0) untuk proxy Tor.
 */
public class MainActivity extends Activity {
    static final String DESKTOP_UA = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";
    static final String HOME = "file:///android_asset/home.html";
    static final int REQ_UPLOAD=41, REQ_HTML=42, REQ_FOLDER=43, REQ_VOICE=44, REQ_PERM=45, REQ_GEO=46;

    static class Tab {
        WebView w; boolean incognito=false, pinned=false, loading=false;
        String pendingUrl=null; Bitmap favicon=null, thumb=null;
        Tab(WebView w){ this.w=w; }
    }
    final List<Tab> tabs = new ArrayList<>();
    final List<String> recentlyClosed = new ArrayList<>();
    int active = 0;
    FrameLayout container; LinearLayout tabStrip, suggestBox, findBar;
    EditText omnibox, findInput; ProgressBar progress;
    TextView tabCount, lockIcon, starBtn, reloadBtn, backBtn, fwdBtn, findCount;
    SharedPreferences prefs;
    boolean desktop=true, suppressSuggest=false;
    int blockedCount=0, findActive=0, findTotal=0;
    volatile boolean torReady=false; // Tor via Orbot SOCKS5 127.0.0.1:9050
    ValueCallback<Uri[]> fileCallback;
    View customView; WebChromeClient.CustomViewCallback customCb;
    PermissionRequest pendingPerm; GeolocationPermissions.Callback pendingGeoCb; String pendingGeoOrigin;
    // DevTools ala Kiwi
    final List<String> consoleLogs = new ArrayList<>();
    TextView devOutput; boolean inspectOn=false; String devTabCurrent="";

    static final String[] AD_HOSTS = {
        "doubleclick.net","googlesyndication.com","googleadservices.com","adservice.google.",
        "amazon-adsystem.com","ads.yahoo.com","adnxs.com","criteo.com","criteo.net",
        "taboola.com","outbrain.com","mgid.com","popads.net","popcash.net","propellerads.com",
        "adsterra.com","exoclick.com","juicyads.com","trafficjunky.net","revcontent.com",
        "scorecardresearch.com","quantserve.com","hotjar.com","fullstory.com","mouseflow.com",
        "connect.facebook.net","analytics.twitter.com","ads.twitter.com","ads.linkedin.com",
        "bat.bing.com","mc.yandex.ru","adfox.ru","smartadserver.com","rubiconproject.com",
        "pubmatic.com","openx.net","casalemedia.com","sharethrough.com","teads.tv","bidswitch.net"
    };

    public class DevBridge {
        @JavascriptInterface public void log(String level, String msg){
            String line="["+level+"] "+msg;
            runOnUiThread(()->{
                consoleLogs.add(line);
                if(consoleLogs.size()>500) consoleLogs.remove(0);
                if(devOutput!=null && devTabCurrent.equals("console")) devOutput.append(line+"\n");
            });
        }
        @JavascriptInterface public void inspect(String json){ runOnUiThread(()->showInspectResult(json)); }
        @JavascriptInterface public void saveBlob(String name, String mime, String b64){
            new Thread(()->{
                try{
                    byte[] data=Base64.decode(b64, Base64.DEFAULT);
                    File f=saveToDownloads(name==null||name.length()==0?"unduhan":name, data, mime);
                    runOnUiThread(()->toast("Terunduh: "+f.getName()));
                }catch(Exception e){ runOnUiThread(()->toast("Unduhan blob gagal: "+e.getMessage())); }
            }).start();
        }
    }
    static final String CONSOLE_HOOK =
      "(function(){if(window.__oliviaDevHook)return;window.__oliviaDevHook=true;"
      +"function fmt(a){try{return Array.prototype.map.call(a,function(x){"
      +"if(x instanceof Error)return x.stack||String(x);"
      +"if(typeof x==='object'){try{return JSON.stringify(x)}catch(e){return String(x)}}"
      +"return String(x)}).join(' ')}catch(e){return ''}}"
      +"['log','info','warn','error','debug'].forEach(function(k){var o=console[k];"
      +"console[k]=function(){try{OliviaDev.log(k,fmt(arguments))}catch(e){} return o&&o.apply(console,arguments)}});"
      +"window.addEventListener('error',function(e){try{OliviaDev.log('error',(e.message||'error')+' @ '+(e.filename||'')+':'+(e.lineno||''))}catch(x){}});"
      +"window.addEventListener('unhandledrejection',function(e){try{OliviaDev.log('error','Promise: '+fmt([e.reason]))}catch(x){}});"
      +"try{OliviaDev.log('info','Console terhubung: '+location.href)}catch(e){}})()";

    int dp(int v){ return (int)(v*getResources().getDisplayMetrics().density); }
    TextView btn(String s, View.OnClickListener l){
        TextView t=new TextView(this); t.setText(s); t.setTextSize(18);
        t.setTextColor(Color.rgb(245,230,200)); t.setGravity(Gravity.CENTER);
        t.setPadding(dp(8),dp(8),dp(8),dp(8)); t.setOnClickListener(l); return t;
    }
    void toast(String s){ Toast.makeText(this,s,Toast.LENGTH_SHORT).show(); }
    Tab tab(){ return tabs.get(active); }
    WebView web(){ return tab().w; }
    boolean pref(String k, boolean d){ return prefs.getBoolean(k,d); }

    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        prefs=getSharedPreferences("browser",MODE_PRIVATE);
        desktop=pref("desktop",true);
        migrateUserscripts();
        if(pref("tor_on",false)) applyTor(false);
        LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(11,11,15));
        // Strip tab ala Chrome desktop
        HorizontalScrollView hsv=new HorizontalScrollView(this); hsv.setHorizontalScrollBarEnabled(false);
        tabStrip=new LinearLayout(this); tabStrip.setOrientation(LinearLayout.HORIZONTAL);
        hsv.addView(tabStrip); root.addView(hsv,new LinearLayout.LayoutParams(-1,dp(44)));
        // Toolbar + omnibox
        LinearLayout bar=new LinearLayout(this); bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL); bar.setPadding(dp(2),dp(2),dp(2),dp(2));
        backBtn=btn("←",v->{ if(web().canGoBack()) web().goBack(); });
        fwdBtn=btn("→",v->{ if(web().canGoForward()) web().goForward(); });
        reloadBtn=btn("↻",v->{ if(tab().loading) web().stopLoading(); else web().reload(); });
        bar.addView(backBtn); bar.addView(fwdBtn); bar.addView(reloadBtn);
        bar.addView(btn("⌂",v->web().loadUrl(homepage())));
        LinearLayout omniWrap=new LinearLayout(this); omniWrap.setOrientation(LinearLayout.HORIZONTAL);
        omniWrap.setGravity(Gravity.CENTER_VERTICAL); omniWrap.setBackgroundColor(Color.rgb(30,30,40));
        omniWrap.setPadding(dp(6),0,dp(2),0);
        lockIcon=btn("🔒",v->showSiteInfo()); lockIcon.setTextSize(13); lockIcon.setPadding(dp(4),dp(6),dp(2),dp(6));
        omniWrap.addView(lockIcon);
        omnibox=new EditText(this); omnibox.setSingleLine(true); omnibox.setTextSize(14);
        omnibox.setTextColor(Color.WHITE); omnibox.setHintTextColor(Color.GRAY);
        omnibox.setHint("Cari atau ketik alamat…"); omnibox.setBackgroundColor(Color.TRANSPARENT);
        omnibox.setPadding(dp(4),dp(8),dp(4),dp(8));
        omnibox.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_GO);
        omnibox.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);
        omnibox.setOnEditorActionListener((v,a,e)->{ navigate(omnibox.getText().toString()); return true; });
        omnibox.setOnFocusChangeListener((v,f)->{ if(f){ omnibox.selectAll(); updateSuggestions(omnibox.getText().toString()); } else hideSuggestions(); });
        omnibox.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){ if(omnibox.hasFocus()&&!suppressSuggest) updateSuggestions(s.toString()); }
            public void afterTextChanged(Editable s){}
        });
        omniWrap.addView(omnibox,new LinearLayout.LayoutParams(0,-2,1));
        TextView clearBtn=btn("✕",v->{ omnibox.setText(""); omnibox.requestFocus(); });
        clearBtn.setTextSize(13); omniWrap.addView(clearBtn);
        TextView micBtn=btn("🎤",v->voiceSearch()); micBtn.setTextSize(14); omniWrap.addView(micBtn);
        starBtn=btn("☆",v->toggleBookmark()); starBtn.setTextSize(16); omniWrap.addView(starBtn);
        bar.addView(omniWrap,new LinearLayout.LayoutParams(0,-2,1));
        tabCount=btn("1",v->showTabOverview()); tabCount.setBackgroundColor(Color.rgb(60,50,20));
        bar.addView(tabCount);
        bar.addView(btn("⋮",v->showMenu()));
        root.addView(bar);
        // Saran omnibox (riwayat + bookmark, offline)
        suggestBox=new LinearLayout(this); suggestBox.setOrientation(LinearLayout.VERTICAL);
        suggestBox.setBackgroundColor(Color.rgb(22,22,30)); suggestBox.setVisibility(View.GONE);
        root.addView(suggestBox);
        // Bar cari di halaman
        findBar=new LinearLayout(this); findBar.setOrientation(LinearLayout.HORIZONTAL);
        findBar.setGravity(Gravity.CENTER_VERTICAL); findBar.setBackgroundColor(Color.rgb(25,25,35));
        findBar.setVisibility(View.GONE);
        findInput=new EditText(this); findInput.setSingleLine(true); findInput.setHint("Cari di halaman…");
        findInput.setTextColor(Color.WHITE); findInput.setHintTextColor(Color.GRAY); findInput.setTextSize(14);
        findInput.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){ web().findAllAsync(s.toString()); }
            public void afterTextChanged(Editable s){}
        });
        findBar.addView(findInput,new LinearLayout.LayoutParams(0,-2,1));
        findCount=btn("0/0",null); findCount.setTextSize(12); findBar.addView(findCount);
        findBar.addView(btn("↑",v->web().findNext(false)));
        findBar.addView(btn("↓",v->web().findNext(true)));
        findBar.addView(btn("✕",v->{ findBar.setVisibility(View.GONE); web().clearMatches(); }));
        root.addView(findBar);
        progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100); progress.setVisibility(View.GONE);
        root.addView(progress,new LinearLayout.LayoutParams(-1,dp(3)));
        container=new FrameLayout(this);
        root.addView(container,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);

        Intent in=getIntent();
        String start=null;
        if(in!=null){
            if(in.getData()!=null) start=in.getData().toString();
            else if(Intent.ACTION_SEND.equals(in.getAction()) && in.getStringExtra(Intent.EXTRA_TEXT)!=null)
                start=searchUrl(in.getStringExtra(Intent.EXTRA_TEXT));
            else if(Intent.ACTION_WEB_SEARCH.equals(in.getAction()) && in.getStringExtra("query")!=null)
                start=searchUrl(in.getStringExtra("query"));
        }
        if(start!=null){ newTab(start,false,true); }
        else if(pref("restore_tabs",true) && restoreSession()){ /* sesi dipulihkan */ }
        else newTab(homepage(),false,true);
    }

    String homepage(){
        String h=prefs.getString("homepage","");
        return (h==null||h.trim().length()==0)?HOME:h.trim();
    }
    String searchUrl(String q){
        String e=prefs.getString("search_engine","google"); String enc;
        try{ enc=URLEncoder.encode(q,"UTF-8"); }catch(Exception ex){ enc=q; }
        if("bing".equals(e)) return "https://www.bing.com/search?q="+enc;
        if("duckduckgo".equals(e)) return "https://duckduckgo.com/?q="+enc;
        if("brave".equals(e)) return "https://search.brave.com/search?q="+enc;
        if("yandex".equals(e)) return "https://yandex.com/search/?text="+enc;
        if("ecosia".equals(e)) return "https://www.ecosia.org/search?q="+enc;
        return "https://www.google.com/search?q="+enc;
    }
    boolean restoreSession(){
        String s=prefs.getString("session_tabs","");
        if(s==null||s.trim().length()==0) return false;
        String[] urls=s.split("\n"); int act=prefs.getInt("session_active",0);
        int made=0;
        for(String u: urls){
            if(u.trim().length()==0) continue;
            boolean loadNow=(made==Math.min(act,urls.length-1));
            Tab t=newTab(u.trim(),false,loadNow);
            if(!loadNow) t.pendingUrl=u.trim();
            made++;
        }
        if(made==0) return false;
        switchTab(Math.min(Math.max(act,0),tabs.size()-1));
        return true;
    }
    void saveSession(){
        StringBuilder sb=new StringBuilder();
        for(Tab t: tabs){
            if(t.incognito) continue;
            String u=t.pendingUrl!=null?t.pendingUrl:t.w.getUrl();
            if(u!=null&&u.length()>0) sb.append(u).append("\n");
        }
        prefs.edit().putString("session_tabs",sb.toString()).putInt("session_active",active).apply();
    }
    @Override protected void onPause(){ super.onPause(); saveSession(); CookieManager.getInstance().flush(); }
    @Override public void onTrimMemory(int level){
        super.onTrimMemory(level);
        if(level>=TRIM_MEMORY_RUNNING_LOW){ for(Tab t:tabs) if(t!=tab()) t.w.clearCache(false); }
    }

    WebView makeWebView(final Tab holder){
        WebView w=new WebView(this);
        applySettings(w,holder.incognito);
        w.addJavascriptInterface(new DevBridge(),"OliviaDev");
        w.setFindListener((activeMatch,total,isDone)->runOnUiThread(()->{
            findActive=total==0?0:activeMatch+1; findTotal=total;
            if(findCount!=null) findCount.setText(findActive+"/"+findTotal);
        }));
        w.setWebViewClient(new WebViewClient(){
            @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){
                String u=r.getUrl().toString();
                if(u.startsWith("http")||u.startsWith("file:")||u.startsWith("content:")||u.startsWith("about:")||u.startsWith("data:")||u.startsWith("blob:")) return false;
                try{ startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(u))); }
                catch(Exception e){ toast("Tidak ada aplikasi untuk tautan ini"); }
                return true;
            }
            @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){
                String scheme=r.getUrl().getScheme();
                if(pref("tor_on",false) && !torReady && ("http".equals(scheme)||"https".equals(scheme)))
                    return new WebResourceResponse("text/html","UTF-8",new ByteArrayInputStream(
                      "<html><body style='background:#111;color:#f5e6c8;font-family:sans-serif;padding:30px'><h2>🧅 Tor belum siap</h2><p>Orbot belum berjalan, jadi halaman diblokir agar IP asli tidak bocor (fail-closed). Buka menu ⋮ → Tor &amp; VPN → Buka Orbot, nyalakan Tor, lalu muat ulang.</p></body></html>".getBytes()));
                if(pref("adblock",true) && !r.isForMainFrame()){
                    String host=r.getUrl().getHost();
                    if(host!=null){
                        String h=host.toLowerCase(Locale.US);
                        for(String ad: AD_HOSTS) if(h.contains(ad)){
                            blockedCount++;
                            return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));
                        }
                    }
                }
                return null;
            }
            @Override public void onPageStarted(WebView v,String u,Bitmap f){
                holder.loading=true; holder.pendingUrl=null;
                if(v==web()) syncBar(v);
                refreshStrip();
                if(pref("dev_mode",true)) v.evaluateJavascript(CONSOLE_HOOK,null);
            }
            @Override public void onPageFinished(WebView v,String u){
                holder.loading=false;
                if(v==web()){ syncBar(v); progress.setVisibility(View.GONE); reloadBtn.setText("↻"); }
                refreshStrip(); saveSession();
                if(pref("dev_mode",true)) v.evaluateJavascript(CONSOLE_HOOK,null);
                if(!holder.incognito && u!=null && u.startsWith("http")) addHistory(v.getTitle(),u);
                applyExtensions(v);
                runUserscripts(v,u);
            }
            @Override public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){
                if(r.isForMainFrame()){
                    String url=r.getUrl().toString();
                    if(url.startsWith("data:")) return;
                    String html="<html><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'>"
                      +"<style>body{background:#0b0b0f;color:#f5e6c8;font-family:sans-serif;padding:36px 22px;text-align:center}"
                      +"h1{font-size:52px;margin:0}p{color:#b8a888;line-height:1.6;word-break:break-all}"
                      +"a{display:inline-block;margin-top:16px;padding:13px 26px;background:#c9a227;color:#111;border-radius:24px;text-decoration:none;font-weight:700}</style></head>"
                      +"<body><h1>🦖</h1><h2>Tidak ada koneksi / halaman gagal dimuat</h2><p>"+escHtml(url)+"<br>"+escHtml(String.valueOf(e.getDescription()))+"</p>"
                      +"<a href='"+escHtml(url)+"'>Coba lagi</a></body></html>";
                    v.loadDataWithBaseURL(null,html,"text/html","UTF-8",null);
                }
            }
            @Override public void onReceivedSslError(WebView v,SslErrorHandler h,SslError err){
                new AlertDialog.Builder(MainActivity.this).setTitle("⚠️ Sertifikat bermasalah")
                    .setMessage("Sertifikat keamanan situs ini tidak valid ("+err.getPrimaryError()+"). Melanjutkan bisa berbahaya. Lanjut?")
                    .setPositiveButton("Tetap lanjut",(d,x)->h.proceed())
                    .setNegativeButton("Kembali aman",(d,x)->h.cancel()).show();
            }
            @Override public void onReceivedHttpAuthRequest(WebView v,HttpAuthHandler h,String host,String realm){
                LinearLayout ll=new LinearLayout(MainActivity.this); ll.setOrientation(LinearLayout.VERTICAL);
                EditText user=new EditText(MainActivity.this); user.setHint("Nama pengguna");
                EditText pass=new EditText(MainActivity.this); pass.setHint("Kata sandi");
                pass.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
                ll.addView(user); ll.addView(pass);
                new AlertDialog.Builder(MainActivity.this).setTitle("Masuk ke "+host).setView(ll)
                    .setPositiveButton("Masuk",(d,x)->h.proceed(user.getText().toString(),pass.getText().toString()))
                    .setNegativeButton("Batal",(d,x)->h.cancel()).show();
            }
            @Override public void onSafeBrowsingHit(WebView v,WebResourceRequest r,int threat,SafeBrowsingResponse cb){
                new AlertDialog.Builder(MainActivity.this).setTitle("🛡️ Situs berbahaya terdeteksi")
                    .setMessage("Google Safe Browsing menandai halaman ini berbahaya. Kembali ke halaman aman?")
                    .setPositiveButton("Kembali aman",(d,x)->cb.backToSafety(true))
                    .setNegativeButton("Tetap lanjut",(d,x)->cb.proceed(false)).show();
            }
            @Override public void doUpdateVisitedHistory(WebView v,String u,boolean reload){ if(v==web()) syncBar(v); }
        });
        w.setWebChromeClient(new WebChromeClient(){
            @Override public void onProgressChanged(WebView v,int p){
                if(v==web()){ progress.setProgress(p); progress.setVisibility(p>=100?View.GONE:View.VISIBLE);
                    reloadBtn.setText(p>=100?"↻":"✕"); }
            }
            @Override public void onReceivedTitle(WebView v,String t){ refreshStrip(); if(v==web()) updateStar(); }
            @Override public void onReceivedIcon(WebView v,Bitmap icon){ holder.favicon=icon; refreshStrip(); }
            @Override public boolean onCreateWindow(WebView v,boolean dialog,boolean userGesture,Message m){
                Tab nt=newTab("about:blank",holder.incognito,false);
                WebView.WebViewTransport tr=(WebView.WebViewTransport)m.obj; tr.setWebView(nt.w); m.sendToTarget();
                switchTab(tabs.size()-1); return true;
            }
            @Override public void onCloseWindow(WebView v){
                for(int i=0;i<tabs.size();i++) if(tabs.get(i).w==v){ closeTab(i); break; }
            }
            @Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){
                if(fileCallback!=null) fileCallback.onReceiveValue(null);
                fileCallback=cb;
                try{ startActivityForResult(p.createIntent(),REQ_UPLOAD); return true; }
                catch(Exception e){ fileCallback=null; return false; }
            }
            @Override public void onShowCustomView(View view,CustomViewCallback cb){
                customView=view; customCb=cb;
                FrameLayout decor=(FrameLayout)getWindow().getDecorView();
                decor.addView(view,new FrameLayout.LayoutParams(-1,-1));
                getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
                getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
            }
            @Override public void onHideCustomView(){
                if(customView!=null){ ((FrameLayout)getWindow().getDecorView()).removeView(customView); customView=null; }
                getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
                getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
                if(customCb!=null) customCb.onCustomViewHidden();
            }
            @Override public void onGeolocationPermissionsShowPrompt(String origin,GeolocationPermissions.Callback cb){
                if(!pref("location_on",true)){ cb.invoke(origin,false,false); return; }
                new AlertDialog.Builder(MainActivity.this).setTitle("Izin lokasi")
                    .setMessage(origin+" meminta lokasi. Izinkan?")
                    .setPositiveButton("Izinkan",(d,x)->{
                        if(checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED)
                            cb.invoke(origin,true,false);
                        else { pendingGeoCb=cb; pendingGeoOrigin=origin;
                            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION},REQ_GEO); }
                    })
                    .setNegativeButton("Tolak",(d,x)->cb.invoke(origin,false,false)).show();
            }
            @Override public void onPermissionRequest(PermissionRequest r){
                runOnUiThread(()->new AlertDialog.Builder(MainActivity.this).setTitle("Izin situs")
                    .setMessage(r.getOrigin()+" meminta: "+Arrays.toString(r.getResources()))
                    .setPositiveButton("Izinkan",(d,x)->grantWebPermission(r))
                    .setNegativeButton("Tolak",(d,x)->r.deny()).show());
            }
            @Override public boolean onJsAlert(WebView v,String url,String msg,JsResult res){
                new AlertDialog.Builder(MainActivity.this).setMessage(msg)
                    .setPositiveButton("OK",(d,x)->res.confirm())
                    .setOnCancelListener(d->res.cancel()).show();
                return true;
            }
            @Override public boolean onJsConfirm(WebView v,String url,String msg,JsResult res){
                new AlertDialog.Builder(MainActivity.this).setMessage(msg)
                    .setPositiveButton("OK",(d,x)->res.confirm())
                    .setNegativeButton("Batal",(d,x)->res.cancel()).show();
                return true;
            }
            @Override public boolean onJsPrompt(WebView v,String url,String msg,String def,JsPromptResult res){
                EditText et=new EditText(MainActivity.this); et.setText(def);
                new AlertDialog.Builder(MainActivity.this).setMessage(msg).setView(et)
                    .setPositiveButton("OK",(d,x)->res.confirm(et.getText().toString()))
                    .setNegativeButton("Batal",(d,x)->res.cancel()).show();
                return true;
            }
        });
        w.setDownloadListener((url,ua,cd,mime,len)->download(url,ua,cd,mime));
        w.setOnLongClickListener(v->{
            WebView.HitTestResult h=w.getHitTestResult();
            String extra=h.getExtra();
            if(extra!=null && (h.getType()==WebView.HitTestResult.SRC_ANCHOR_TYPE
                    ||h.getType()==WebView.HitTestResult.IMAGE_TYPE
                    ||h.getType()==WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE)){
                boolean image=h.getType()!=WebView.HitTestResult.SRC_ANCHOR_TYPE;
                List<String> items=new ArrayList<>(Arrays.asList(
                    "Buka di tab baru","Buka di tab samaran","Salin tautan","Bagikan","Unduh tautan"));
                if(image){ items.add("Buka gambar"); items.add("Cari gambar ini (Google Lens)"); }
                new AlertDialog.Builder(this).setTitle(extra)
                    .setItems(items.toArray(new String[0]),(d,i)->{
                        switch(i){
                            case 0: newTab(extra,holder.incognito,true); break;
                            case 1: newTab(extra,true,true); break;
                            case 2: copy(extra); break;
                            case 3: share(extra); break;
                            case 4: download(extra,DESKTOP_UA,null,null); break;
                            case 5: newTab(extra,holder.incognito,true); break;
                            case 6:
                                try{ newTab("https://lens.google.com/uploadbyurl?url="+URLEncoder.encode(extra,"UTF-8"),holder.incognito,true); }
                                catch(Exception e){ toast("Gagal membuka Lens"); }
                                break;
                        }
                    }).show();
                return true;
            }
            return false;
        });
        return w;
    }
    void applySettings(WebView w, boolean incognito){
        WebSettings s=w.getSettings();
        s.setJavaScriptEnabled(pref("js",true));
        s.setDomStorageEnabled(true); s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true); s.setAllowContentAccess(true);
        s.setAllowFileAccessFromFileURLs(true); s.setAllowUniversalAccessFromFileURLs(true);
        s.setLoadsImagesAutomatically(pref("images",true));
        s.setMediaPlaybackRequiresUserGesture(!pref("autoplay",true));
        s.setSupportZoom(true); s.setBuiltInZoomControls(true); s.setDisplayZoomControls(false);
        s.setUseWideViewPort(true); s.setLoadWithOverviewMode(true);
        s.setSupportMultipleWindows(pref("popups",true));
        s.setJavaScriptCanOpenWindowsAutomatically(pref("popups",true));
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        s.setCacheMode(incognito?WebSettings.LOAD_NO_CACHE:WebSettings.LOAD_DEFAULT);
        s.setUserAgentString(desktop?DESKTOP_UA:null);
        s.setTextZoom(prefs.getInt("text_zoom",100));
        s.setSafeBrowsingEnabled(pref("safe_browsing",true));
        s.setGeolocationEnabled(pref("location_on",true));
        if(Build.VERSION.SDK_INT>=29)
            s.setForceDark(pref("force_dark",false)?WebSettings.FORCE_DARK_ON:WebSettings.FORCE_DARK_OFF);
        WebView.setWebContentsDebuggingEnabled(pref("dev_mode",true));
        CookieManager cm=CookieManager.getInstance();
        cm.setAcceptCookie(pref("cookies",true)&&!incognito);
        cm.setAcceptThirdPartyCookies(w,pref("third_party_cookies",false)&&!incognito);
        w.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_YES);
    }
    void applySettingsAll(){ for(Tab t:tabs) applySettings(t.w,t.incognito); }
    void grantWebPermission(PermissionRequest r){
        List<String> need=new ArrayList<>();
        for(String res: r.getResources()){
            if(PermissionRequest.RESOURCE_VIDEO_CAPTURE.equals(res)
                && checkSelfPermission(Manifest.permission.CAMERA)!=PackageManager.PERMISSION_GRANTED)
                need.add(Manifest.permission.CAMERA);
            if(PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(res)
                && checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED)
                need.add(Manifest.permission.RECORD_AUDIO);
        }
        if(need.isEmpty()) r.grant(r.getResources());
        else { pendingPerm=r; requestPermissions(need.toArray(new String[0]),REQ_PERM); }
    }
    @Override public void onRequestPermissionsResult(int req,String[] perms,int[] grants){
        super.onRequestPermissionsResult(req,perms,grants);
        boolean ok=true; for(int g:grants) if(g!=PackageManager.PERMISSION_GRANTED) ok=false;
        if(req==REQ_PERM && pendingPerm!=null){
            if(ok) pendingPerm.grant(pendingPerm.getResources()); else pendingPerm.deny();
            pendingPerm=null;
        }
        if(req==REQ_GEO && pendingGeoCb!=null){
            pendingGeoCb.invoke(pendingGeoOrigin,ok,false); pendingGeoCb=null;
        }
    }
    String escHtml(String s){
        return s==null?"":s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("'","&#39;");
    }
    void download(String url,String ua,String cd,String mime){
        try{
            if(url.startsWith("blob:")||url.startsWith("data:")){
                String name=URLUtil.guessFileName(url,cd,mime);
                String js="(function(){fetch("+jsQuote(url)+").then(function(r){return r.blob()}).then(function(b){"
                  +"var fr=new FileReader();fr.onload=function(){var s=fr.result;"
                  +"OliviaDev.saveBlob("+jsQuote(name)+",b.type||'',s.substring(s.indexOf(',')+1))};"
                  +"fr.readAsDataURL(b)}).catch(function(e){OliviaDev.log('error','blob: '+e)})})()";
                web().evaluateJavascript(js,null);
                toast("Mengunduh "+name+"…"); return;
            }
            DownloadManager.Request rq=new DownloadManager.Request(Uri.parse(url));
            if(mime!=null) rq.setMimeType(mime);
            rq.addRequestHeader("User-Agent",ua!=null?ua:DESKTOP_UA);
            String cookie=CookieManager.getInstance().getCookie(url);
            if(cookie!=null) rq.addRequestHeader("Cookie",cookie);
            String name=URLUtil.guessFileName(url,cd,mime);
            rq.setTitle(name);
            rq.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            rq.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,name);
            ((DownloadManager)getSystemService(DOWNLOAD_SERVICE)).enqueue(rq);
            toast("Mengunduh "+name);
        }catch(Exception e){ toast("Unduhan gagal: "+e.getMessage()); }
    }
    File saveToDownloads(String name, byte[] data, String mime) throws Exception {
        String safe=name.replaceAll("[\\\\/:*?\"<>|]","_");
        File dir=Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if(!dir.exists()) dir.mkdirs();
        File f=new File(dir,safe); int n=1;
        while(f.exists()){ int dot=safe.lastIndexOf('.');
            f=new File(dir,dot>0?safe.substring(0,dot)+" ("+n+")"+safe.substring(dot):safe+" ("+n+")"); n++; }
        FileOutputStream out=new FileOutputStream(f); out.write(data); out.close();
        sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE,Uri.fromFile(f)));
        return f;
    }

    Tab newTab(String url, boolean incognito, boolean loadNow){
        Tab t=new Tab(null); t.incognito=incognito;
        t.w=makeWebView(t);
        tabs.add(t); container.addView(t.w);
        switchTab(tabs.size()-1);
        if(loadNow) t.w.loadUrl(url); else t.pendingUrl=url;
        return t;
    }
    void captureThumb(Tab t){
        try{
            WebView w=t.w;
            if(w.getWidth()<=0||w.getHeight()<=0) return;
            int tw=dp(160), th=dp(110);
            Bitmap bm=Bitmap.createBitmap(tw,th,Bitmap.Config.ARGB_8888);
            Canvas c=new Canvas(bm);
            float scale=(float)tw/w.getWidth();
            c.scale(scale,scale); w.draw(c);
            if(t.thumb!=null) t.thumb.recycle();
            t.thumb=bm;
        }catch(Exception ignored){}
    }
    void switchTab(int i){
        if(i<0||i>=tabs.size()) return;
        if(!tabs.isEmpty() && active<tabs.size() && active!=i){ captureThumb(tabs.get(active)); tabs.get(active).w.onPause(); }
        active=i;
        for(int k=0;k<tabs.size();k++) tabs.get(k).w.setVisibility(k==i?View.VISIBLE:View.GONE);
        tab().w.onResume();
        if(tab().pendingUrl!=null){ String u=tab().pendingUrl; tab().pendingUrl=null; web().loadUrl(u); }
        tabCount.setText(String.valueOf(tabs.size()));
        syncBar(web()); refreshStrip(); saveSession();
    }
    void closeTab(int i){
        Tab t=tabs.get(i);
        if(!t.incognito){
            String u=t.pendingUrl!=null?t.pendingUrl:t.w.getUrl();
            if(u!=null&&!u.equals(HOME)){ recentlyClosed.add(0,u); if(recentlyClosed.size()>20) recentlyClosed.remove(20); }
        }
        if(tabs.size()<=1){ t.w.loadUrl(homepage()); refreshStrip(); return; }
        tabs.remove(i); container.removeView(t.w); t.w.destroy();
        if(t.incognito) CookieManager.getInstance().removeSessionCookies(null);
        switchTab(Math.min(i,tabs.size()-1));
    }
    void syncBar(WebView v){
        if(v!=web()) return;
        if(!omnibox.hasFocus()){
            String u=v.getUrl();
            suppressSuggest=true;
            omnibox.setText(u==null||u.equals(HOME)?"":u);
            suppressSuggest=false;
        }
        String u=v.getUrl();
        lockIcon.setText(u!=null&&u.startsWith("https://")?"🔒":(u!=null&&u.startsWith("http://")?"⚠️":"🏠"));
        backBtn.setAlpha(v.canGoBack()?1f:0.35f);
        fwdBtn.setAlpha(v.canGoForward()?1f:0.35f);
        updateStar();
    }
    void updateStar(){
        String u=web().getUrl();
        boolean marked=u!=null && prefs.getString("bookmarks","").contains("\t"+u);
        starBtn.setText(marked?"★":"☆");
    }
    void refreshStrip(){
        if(tabStrip==null) return;
        tabStrip.removeAllViews();
        for(int i=0;i<tabs.size();i++){
            final int idx=i; Tab t=tabs.get(i);
            LinearLayout cell=new LinearLayout(this); cell.setOrientation(LinearLayout.HORIZONTAL);
            cell.setGravity(Gravity.CENTER_VERTICAL);
            cell.setBackgroundColor(i==active?(t.incognito?Color.rgb(70,40,80):Color.rgb(60,50,20))
                                             :(t.incognito?Color.rgb(35,22,45):Color.rgb(25,25,35)));
            cell.setPadding(dp(6),dp(2),dp(2),dp(2));
            if(t.favicon!=null){
                ImageView iv=new ImageView(this); iv.setImageBitmap(t.favicon);
                cell.addView(iv,new LinearLayout.LayoutParams(dp(16),dp(16)));
            }
            String title=t.w.getTitle();
            if(title==null||title.length()==0) title=t.pendingUrl!=null?t.pendingUrl:"Tab baru";
            if(t.pinned) title="📌";
            else if(title.length()>20) title=title.substring(0,20)+"…";
            TextView tv=btn((t.incognito?"🕶 ":"")+title,v->switchTab(idx));
            tv.setTextSize(13); tv.setPadding(dp(4),dp(6),dp(4),dp(6));
            cell.addView(tv);
            if(!t.pinned){
                TextView x=btn("✕",v->closeTab(idx)); x.setTextSize(12); x.setPadding(dp(4),dp(6),dp(6),dp(6));
                cell.addView(x);
            }
            cell.setOnClickListener(v->switchTab(idx));
            cell.setOnLongClickListener(v->{ tabMenu(idx); return true; });
            tv.setOnLongClickListener(v->{ tabMenu(idx); return true; });
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,dp(40));
            lp.setMargins(dp(3),dp(2),dp(3),dp(2)); tabStrip.addView(cell,lp);
        }
        TextView plus=btn("＋",v->newTab(homepage(),false,true)); plus.setTextSize(16);
        tabStrip.addView(plus);
    }
    void tabMenu(int idx){
        Tab t=tabs.get(idx);
        String[] items={"Duplikat tab",t.pinned?"Lepas sematan":"Sematkan tab (pin)",
            "Muat ulang","Tutup tab","Tutup tab lain","Tutup semua tab"};
        new AlertDialog.Builder(this).setTitle(t.w.getTitle()==null?"Tab":t.w.getTitle())
            .setItems(items,(d,i)->{
                switch(i){
                    case 0: { String u=t.pendingUrl!=null?t.pendingUrl:t.w.getUrl();
                        newTab(u==null?homepage():u,t.incognito,true); break; }
                    case 1: t.pinned=!t.pinned; refreshStrip(); break;
                    case 2: t.w.reload(); break;
                    case 3: closeTab(idx); break;
                    case 4: {
                        List<Tab> keep=new ArrayList<>(); keep.add(t);
                        for(Tab o:new ArrayList<>(tabs)) if(o!=t){ container.removeView(o.w); o.w.destroy(); }
                        tabs.clear(); tabs.addAll(keep); switchTab(0); break; }
                    case 5: {
                        for(Tab o:new ArrayList<>(tabs)){ container.removeView(o.w); o.w.destroy(); }
                        tabs.clear(); newTab(homepage(),false,true); break; }
                }
            }).show();
    }
    void showTabOverview(){
        captureThumb(tab());
        ScrollView sv=new ScrollView(this);
        GridLayout grid=new GridLayout(this); grid.setColumnCount(2); grid.setPadding(dp(8),dp(8),dp(8),dp(8));
        for(int i=0;i<tabs.size();i++){
            final int idx=i; Tab t=tabs.get(i);
            LinearLayout card=new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundColor(i==active?Color.rgb(60,50,20):Color.rgb(25,25,35));
            card.setPadding(dp(6),dp(6),dp(6),dp(6));
            if(t.thumb!=null){
                ImageView iv=new ImageView(this); iv.setImageBitmap(t.thumb);
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                card.addView(iv,new LinearLayout.LayoutParams(dp(150),dp(100)));
            } else {
                TextView ph=btn(t.incognito?"🕶":"🌐",null); ph.setTextSize(36);
                card.addView(ph,new LinearLayout.LayoutParams(dp(150),dp(100)));
            }
            String title=t.w.getTitle(); if(title==null||title.length()==0) title="Tab baru";
            TextView tv=new TextView(this); tv.setText((t.incognito?"🕶 ":"")+title);
            tv.setTextColor(Color.WHITE); tv.setTextSize(12); tv.setMaxLines(2);
            card.addView(tv,new LinearLayout.LayoutParams(dp(150),-2));
            TextView x=btn("✕ Tutup",v->closeTab(idx)); x.setTextSize(12); card.addView(x);
            card.setOnClickListener(v->switchTab(idx));
            GridLayout.LayoutParams lp=new GridLayout.LayoutParams();
            lp.setMargins(dp(4),dp(4),dp(4),dp(4)); grid.addView(card,lp);
        }
        sv.addView(grid);
        new AlertDialog.Builder(this).setTitle("Tab ("+tabs.size()+")").setView(sv)
            .setPositiveButton("＋ Tab baru",(d,w)->newTab(homepage(),false,true))
            .setNeutralButton("🕶 Tab samaran",(d,w)->newTab(homepage(),true,true))
            .setNegativeButton("Tutup",null).show();
    }
    void navigate(String q){
        q=q.trim(); if(q.length()==0) return;
        hideSuggestions();
        if(q.startsWith("view-source:")){ openViewSource(q.substring(12)); omnibox.clearFocus(); return; }
        String url;
        if(q.startsWith("http://")||q.startsWith("https://")||q.startsWith("file:")||q.startsWith("content:")||q.startsWith("about:")) url=q;
        else if(q.toLowerCase(Locale.US).contains(".onion")&&!q.contains(" ")){ url="http://"+q; if(!pref("tor_on",false)) toast("Alamat .onion butuh Tor: menu ⋮ → Tor & VPN"); }
        else if(q.contains(".")&&!q.contains(" ")) url="https://"+q;
        else url=searchUrl(q);
        web().loadUrl(url); omnibox.clearFocus();
    }
    void hideSuggestions(){ if(suggestBox!=null) suggestBox.setVisibility(View.GONE); }
    void updateSuggestions(String q){
        suggestBox.removeAllViews();
        q=q.trim().toLowerCase(Locale.US);
        List<String[]> hits=new ArrayList<>();
        for(String key:new String[]{"bookmarks","history"}){
            String data=prefs.getString(key,"");
            for(String line:data.split("\n")){
                String[] p=line.split("\t",2); if(p.length<2) continue;
                if(q.length()==0||p[0].toLowerCase(Locale.US).contains(q)||p[1].toLowerCase(Locale.US).contains(q)){
                    boolean dup=false; for(String[] h:hits) if(h[1].equals(p[1])) dup=true;
                    if(!dup) hits.add(p);
                }
                if(hits.size()>=6) break;
            }
            if(hits.size()>=6) break;
        }
        if(q.length()>0){
            TextView s=btn("🔎  Cari: "+q,null); s.setTextSize(14); s.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
            final String query=q;
            s.setOnClickListener(v->navigate(query));
            suggestBox.addView(s);
        }
        for(String[] h:hits){
            TextView s=btn("↗  "+h[0]+"\n     "+h[1],null);
            s.setTextSize(13); s.setGravity(Gravity.START|Gravity.CENTER_VERTICAL); s.setMaxLines(2);
            s.setOnClickListener(v->{ hideSuggestions(); web().loadUrl(h[1]); omnibox.clearFocus(); });
            suggestBox.addView(s);
        }
        suggestBox.setVisibility(suggestBox.getChildCount()>0?View.VISIBLE:View.GONE);
    }
    void voiceSearch(){
        try{
            Intent i=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_WEB_SEARCH);
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE,"id-ID");
            i.putExtra(RecognizerIntent.EXTRA_PROMPT,"Bicara untuk mencari…");
            startActivityForResult(i,REQ_VOICE);
        }catch(Exception e){ toast("Pencarian suara tidak tersedia di HP ini"); }
    }
    void copy(String s){
        if(s==null) return;
        ((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("tautan",s));
        toast("Tautan disalin");
    }
    void share(String s){
        if(s==null) return;
        Intent i=new Intent(Intent.ACTION_SEND); i.setType("text/plain"); i.putExtra(Intent.EXTRA_TEXT,s);
        startActivity(Intent.createChooser(i,"Bagikan"));
    }
    // ===== Data tersimpan: riwayat, bookmark, daftar baca, offline =====
    void addHistory(String title,String url){
        String h=prefs.getString("history","");
        String line=(title==null?url:title).replace("\n"," ")+"\t"+url;
        if(h.startsWith(line)) return;
        StringBuilder sb=new StringBuilder(); sb.append(line).append("\n");
        int n=1;
        for(String p:h.split("\n")){ if(p.length()>0&&!p.equals(line)&&n<300){ sb.append(p).append("\n"); n++; } }
        prefs.edit().putString("history",sb.toString()).apply();
    }
    void toggleBookmark(){
        String u=web().getUrl(); if(u==null) return;
        String data=prefs.getString("bookmarks","");
        if(data.contains("\t"+u)){
            StringBuilder sb=new StringBuilder();
            for(String line:data.split("\n")) if(line.length()>0&&!line.endsWith("\t"+u)) sb.append(line).append("\n");
            prefs.edit().putString("bookmarks",sb.toString()).apply(); toast("Bookmark dihapus");
        } else {
            String line=(web().getTitle()==null?u:web().getTitle())+"\t"+u;
            prefs.edit().putString("bookmarks",line+"\n"+data).apply(); toast("⭐ Bookmark ditambah");
        }
        updateStar();
    }
    void showManagedList(String title,String key){
        String data=prefs.getString(key,"").trim();
        if(data.length()==0){ toast(title+" kosong"); return; }
        List<String[]> rows=new ArrayList<>();
        for(String line:data.split("\n")){ String[] p=line.split("\t",2); if(p.length>1) rows.add(p); }
        EditText search=new EditText(this); search.setHint("Saring…"); search.setSingleLine(true);
        ListView lv=new ListView(this);
        ArrayAdapter<String> ad=new ArrayAdapter<>(this,android.R.layout.simple_list_item_2,android.R.id.text1,new ArrayList<>());
        // Adapter sederhana dua baris manual lewat teks gabungan
        List<String> labels=new ArrayList<>(); List<String[]> shown=new ArrayList<>();
        Runnable refill=()->{
            String q=search.getText().toString().toLowerCase(Locale.US);
            labels.clear(); shown.clear();
            for(String[] p:rows) if(q.length()==0||p[0].toLowerCase(Locale.US).contains(q)||p[1].toLowerCase(Locale.US).contains(q)){
                shown.add(p); labels.add(p[0]+"\n"+p[1]);
            }
            lv.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_list_item_1,labels));
        };
        refill.run();
        search.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){ refill.run(); }
            public void afterTextChanged(Editable s){}
        });
        LinearLayout ll=new LinearLayout(this); ll.setOrientation(LinearLayout.VERTICAL);
        ll.addView(search); ll.addView(lv,new LinearLayout.LayoutParams(-1,dp(420)));
        AlertDialog dlg=new AlertDialog.Builder(this).setTitle(title+" — ketuk lama untuk hapus/ubah")
            .setView(ll).setNegativeButton("Tutup",null).show();
        lv.setOnItemClickListener((parent,view,pos,id)->{ dlg.dismiss(); web().loadUrl(shown.get(pos)[1]); });
        lv.setOnItemLongClickListener((parent,view,pos,id)->{
            String[] p=shown.get(pos);
            new AlertDialog.Builder(this).setTitle(p[0])
                .setItems(new String[]{"Buka di tab baru","Salin tautan","Bagikan","Ubah nama","Hapus"},(d,i)->{
                    if(i==0) newTab(p[1],false,true);
                    else if(i==1) copy(p[1]);
                    else if(i==2) share(p[1]);
                    else if(i==3) inputDialog("Ubah nama","Nama baru",p[0],name->{
                        rows.set(rows.indexOf(p),new String[]{name,p[1]}); saveRows(key,rows); refill.run();
                    });
                    else { rows.remove(p); saveRows(key,rows); refill.run(); toast("Dihapus"); }
                }).show();
            return true;
        });
    }
    void saveRows(String key,List<String[]> rows){
        StringBuilder sb=new StringBuilder();
        for(String[] p:rows) sb.append(p[0].replace("\n"," ")).append("\t").append(p[1]).append("\n");
        prefs.edit().putString(key,sb.toString()).apply();
    }
    void inputDialog(String title,String hint,String prefill,java.util.function.Consumer<String> ok){
        EditText et=new EditText(this); et.setHint(hint); et.setText(prefill);
        new AlertDialog.Builder(this).setTitle(title).setView(et)
            .setPositiveButton("OK",(d,w)->ok.accept(et.getText().toString()))
            .setNegativeButton("Batal",null).show();
    }

    // ===== Menu ⋮ ala Chrome =====
    void showMenu(){
        List<String> labels=new ArrayList<>(); List<Runnable> acts=new ArrayList<>();
        java.util.function.BiConsumer<String,Runnable> add=(l,a)->{ labels.add(l); acts.add(a); };
        add.accept("＋ Tab baru",()->newTab(homepage(),false,true));
        add.accept("🕶 Tab samaran baru",()->newTab(homepage(),true,true));
        if(!recentlyClosed.isEmpty())
            add.accept("↩ Buka lagi tab tertutup ("+recentlyClosed.size()+")",()->newTab(recentlyClosed.remove(0),false,true));
        add.accept("🕘 Riwayat",()->showManagedList("Riwayat","history"));
        add.accept("⬇ Unduhan",this::showDownloads);
        add.accept("🔖 Bookmark",()->showManagedList("Bookmark","bookmarks"));
        add.accept("📚 Daftar baca",()->showManagedList("Daftar baca","reading"));
        add.accept("📥 Simpan halaman offline",this::saveOffline);
        add.accept("🗂 Halaman offline tersimpan",()->showManagedList("Halaman offline","offline"));
        add.accept("↗ Bagikan…",()->share(web().getUrl()));
        add.accept("🔎 Cari di halaman…",()->{ findBar.setVisibility(View.VISIBLE); findInput.requestFocus(); });
        add.accept("🌐 Terjemahkan halaman (ke Indonesia)",this::translatePage);
        add.accept("📖 Mode baca",this::readerMode);
        add.accept("🏠 Tambah ke layar utama",this::addShortcut);
        add.accept(desktop?"🖥️ Situs desktop: AKTIF":"📱 Situs desktop: MATI",this::toggleDesktop);
        add.accept(pref("force_dark",false)?"🌙 Mode gelap paksa: AKTIF":"🌙 Mode gelap paksa: MATI",()->{
            prefs.edit().putBoolean("force_dark",!pref("force_dark",false)).apply();
            applySettingsAll(); web().reload();
        });
        add.accept("🔤 Ukuran teks: "+prefs.getInt("text_zoom",100)+"%",this::textSizeDialog);
        add.accept("📸 Tangkap layar halaman",this::screenshotPage);
        add.accept("🖨️ Cetak / simpan PDF",this::printPage);
        add.accept("📄 Buka index.html / file HTML…",()->{
            Intent in=new Intent(Intent.ACTION_OPEN_DOCUMENT);
            in.addCategory(Intent.CATEGORY_OPENABLE); in.setType("text/html");
            startActivityForResult(in,REQ_HTML);
        });
        add.accept("📁 Buka folder website (index.html)…",()->startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE),REQ_FOLDER));
        add.accept("ℹ️ Info situs",this::showSiteInfo);
        add.accept("⚙️ Setelan",this::showSettings);
        add.accept("🛠️ Mode Developer (DevTools ala Kiwi)…",()->showDevTools("elements"));
        add.accept("🎯 Inspect elemen",this::toggleInspect);
        add.accept("🧾 View Source",()->openViewSource(web().getUrl()));
        add.accept(pref("tor_on",false)?"🧅 Tor & VPN: TOR AKTIF"+(torReady?" ✓":" (Orbot belum siap)"):(vpnActive()?"🧅 Tor & VPN: VPN AKTIF ✓":"🧅 Tor & VPN…"),this::showTorVpn);
        add.accept("🧩 Ekstensi bawaan (12)…",this::showExtensions);
        add.accept("🧩 Userscript Manager (ekstensi kustom)…",this::userscriptManager);
        add.accept("❓ Bantuan & batas ekstensi",this::showHelp);
        new AlertDialog.Builder(this)
            .setTitle("Browser Ringan Olivia"+(tab().incognito?" — SAMARAN 🕶":""))
            .setItems(labels.toArray(new String[0]),(d,i)->acts.get(i).run()).show();
    }
    void toggleDesktop(){
        desktop=!desktop; prefs.edit().putBoolean("desktop",desktop).apply();
        for(Tab t:tabs) t.w.getSettings().setUserAgentString(desktop?DESKTOP_UA:null);
        web().reload(); toast(desktop?"Mode desktop aktif":"Mode HP aktif");
    }
    void textSizeDialog(){
        int[] sizes={75,90,100,110,125,150,200};
        String[] labels=new String[sizes.length];
        for(int i=0;i<sizes.length;i++) labels[i]=sizes[i]+"%"+(prefs.getInt("text_zoom",100)==sizes[i]?"  ✓":"");
        new AlertDialog.Builder(this).setTitle("Ukuran teks").setItems(labels,(d,i)->{
            prefs.edit().putInt("text_zoom",sizes[i]).apply(); applySettingsAll();
        }).show();
    }
    void translatePage(){
        String u=web().getUrl(); if(u==null||!u.startsWith("http")){ toast("Halaman ini tidak bisa diterjemahkan"); return; }
        try{ newTab("https://translate.google.com/translate?sl=auto&tl=id&u="+URLEncoder.encode(u,"UTF-8"),tab().incognito,true); }
        catch(Exception e){ toast("Gagal membuka terjemahan"); }
    }
    void readerMode(){
        String js="(function(){var c=document.body.cloneNode(true);"
          +"['script','style','nav','header','footer','aside','iframe','form','button'].forEach(function(t){"
          +"var es=c.getElementsByTagName(t);for(var i=es.length-1;i>=0;i--)es[i].remove()});"
          +"var best=c,bl=0;var arts=c.querySelectorAll('article,main,[class*=content],[class*=article]');"
          +"for(var i=0;i<arts.length;i++){var l=(arts[i].innerText||'').length;if(l>bl){bl=l;best=arts[i]}}"
          +"return document.title+'\\n\\n'+(best.innerText||'').replace(/\\n{3,}/g,'\\n\\n')})()";
        web().evaluateJavascript(js,val->{
            String text=unquoteJs(val);
            if(text.trim().length()<50){ toast("Mode baca: teks artikel tidak ditemukan"); return; }
            String html="<html><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'>"
              +"<title>Mode Baca</title><style>body{background:#111;color:#eee;font:18px/1.7 Georgia,serif;max-width:680px;margin:auto;padding:24px 18px;white-space:pre-wrap}</style></head>"
              +"<body>"+escHtml(text)+"</body></html>";
            Tab t=newTab("about:blank",tab().incognito,false);
            t.w.loadDataWithBaseURL(null,html,"text/html","UTF-8",null);
        });
    }
    void addShortcut(){
        String u=web().getUrl(); if(u==null||!u.startsWith("http")){ toast("Halaman ini tidak bisa jadi pintasan"); return; }
        try{
            android.content.pm.ShortcutManager sm=getSystemService(android.content.pm.ShortcutManager.class);
            if(sm==null||!sm.isRequestPinShortcutSupported()){ toast("Peluncur HP tidak mendukung pintasan"); return; }
            Intent intent=new Intent(Intent.ACTION_VIEW,Uri.parse(u),this,MainActivity.class);
            String label=web().getTitle(); if(label==null||label.length()==0) label=u;
            if(label.length()>24) label=label.substring(0,24);
            android.content.pm.ShortcutInfo info=new android.content.pm.ShortcutInfo.Builder(this,"pin-"+u.hashCode())
                .setShortLabel(label)
                .setIcon(android.graphics.drawable.Icon.createWithResource(this,R.drawable.ic_launcher))
                .setIntent(intent).build();
            sm.requestPinShortcut(info,null);
            toast("Pintasan diminta ke layar utama");
        }catch(Exception e){ toast("Gagal membuat pintasan: "+e.getMessage()); }
    }
    void saveOffline(){
        String u=web().getUrl(); if(u==null){ toast("Tidak ada halaman"); return; }
        File dir=new File(getFilesDir(),"offline"); dir.mkdirs();
        File f=new File(dir,"halaman-"+System.currentTimeMillis()+".mht");
        web().saveWebArchive(f.getAbsolutePath(),false,path->{
            if(path!=null){
                String title=web().getTitle(); if(title==null) title=u;
                String line=title.replace("\n"," ")+"\t"+Uri.fromFile(new File(path)).toString();
                prefs.edit().putString("offline",line+"\n"+prefs.getString("offline","")).apply();
                toast("📥 Halaman tersimpan offline");
            } else toast("Gagal menyimpan offline");
        });
    }
    void screenshotPage(){
        try{
            WebView w=web();
            int h=Math.min(w.getHeight(),4096);
            Bitmap bm=Bitmap.createBitmap(w.getWidth(),h,Bitmap.Config.ARGB_8888);
            Canvas c=new Canvas(bm); w.draw(c);
            ByteArrayOutputStream bos=new ByteArrayOutputStream();
            bm.compress(Bitmap.CompressFormat.PNG,100,bos);
            String name="tangkap-layar-"+System.currentTimeMillis()+".png";
            File f=saveToDownloads(name,bos.toByteArray(),"image/png");
            toast("📸 Tersimpan di Unduhan: "+f.getName());
        }catch(Exception e){ toast("Tangkap layar gagal: "+e.getMessage()); }
    }
    void printPage(){
        try{
            PrintManager pm=(PrintManager)getSystemService(PRINT_SERVICE);
            String name=web().getTitle(); if(name==null) name="Halaman web";
            pm.print(name,web().createPrintDocumentAdapter(name),new PrintAttributes.Builder().build());
        }catch(Exception e){ toast("Cetak gagal: "+e.getMessage()); }
    }
    void showDownloads(){
        DownloadManager dm=(DownloadManager)getSystemService(DOWNLOAD_SERVICE);
        Cursor c=dm.query(new DownloadManager.Query());
        List<String> labels=new ArrayList<>(); List<Long> ids=new ArrayList<>();
        if(c!=null){
            while(c.moveToNext()&&labels.size()<50){
                String title=c.getString(c.getColumnIndex(DownloadManager.COLUMN_TITLE));
                int st=c.getInt(c.getColumnIndex(DownloadManager.COLUMN_STATUS));
                long done=c.getLong(c.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
                long total=c.getLong(c.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
                String stTxt=st==DownloadManager.STATUS_SUCCESSFUL?"✓ selesai"
                    :st==DownloadManager.STATUS_RUNNING?"mengunduh "+(total>0?(done*100/total)+"%":"…")
                    :st==DownloadManager.STATUS_FAILED?"✗ gagal":"menunggu";
                labels.add(title+"\n"+stTxt+(total>0?" · "+(total/1024)+" KB":""));
                ids.add(c.getLong(c.getColumnIndex(DownloadManager.COLUMN_ID)));
            }
            c.close();
        }
        if(labels.isEmpty()){ toast("Belum ada unduhan"); return; }
        new AlertDialog.Builder(this).setTitle("⬇ Unduhan")
            .setItems(labels.toArray(new String[0]),(d,i)->{
                try{ startActivity(new Intent(DownloadManager.ACTION_VIEW_DOWNLOADS)); }
                catch(Exception e){ toast("Buka aplikasi File → Unduhan"); }
            })
            .setPositiveButton("Buka folder Unduhan",(d,w)->{
                try{ startActivity(new Intent(DownloadManager.ACTION_VIEW_DOWNLOADS)); }
                catch(Exception e){ toast("Buka aplikasi File → Unduhan"); }
            })
            .setNegativeButton("Tutup",null).show();
    }
    void showSiteInfo(){
        String u=web().getUrl(); if(u==null) u="(kosong)";
        String host=""; try{ host=Uri.parse(u).getHost(); }catch(Exception ignored){}
        String cookie=host!=null&&host.length()>0?CookieManager.getInstance().getCookie(u):null;
        int cookieCount=cookie==null?0:cookie.split(";").length;
        String msg="Alamat: "+u
            +"\nKoneksi: "+(u.startsWith("https://")?"🔒 Aman (HTTPS)":u.startsWith("http://")?"⚠️ Tidak aman (HTTP)":"Lokal")
            +"\nCookie situs ini: "+cookieCount
            +"\nIklan/pelacak diblokir sesi ini: "+blockedCount
            +"\nMode: "+(desktop?"Desktop":"HP")+(tab().incognito?" · Samaran 🕶":"")
            +"\nJavaScript: "+(pref("js",true)?"aktif":"mati")
            +" · Gambar: "+(pref("images",true)?"aktif":"mati");
        final String url=u;
        new AlertDialog.Builder(this).setTitle("ℹ️ Info situs").setMessage(msg)
            .setPositiveButton("Hapus data situs ini",(d,w)->{
                CookieManager.getInstance().removeAllCookies(null);
                web().clearCache(true); toast("Cookie & cache dibersihkan");
            })
            .setNeutralButton("Salin alamat",(d,w)->copy(url))
            .setNegativeButton("Tutup",null).show();
    }
    // ===== Setelan ala Chrome =====
    void showSettings(){
        List<String> labels=new ArrayList<>(); List<Runnable> acts=new ArrayList<>();
        java.util.function.BiConsumer<String,Runnable> add=(l,a)->{ labels.add(l); acts.add(a); };
        add.accept("🔎 Mesin pencari: "+prefs.getString("search_engine","google"),this::searchEngineDialog);
        add.accept("⌂ Beranda: "+(prefs.getString("homepage","").length()==0?"bawaan Olivia":prefs.getString("homepage","")),
            ()->inputDialog("Alamat beranda","Kosongkan = bawaan Olivia",prefs.getString("homepage",""),
                v->prefs.edit().putString("homepage",v.trim()).apply()));
        add.accept(toggleLabel("Pulihkan tab saat dibuka","restore_tabs",true),()->flip("restore_tabs",true));
        add.accept(toggleLabel("Situs desktop (bawaan)","desktop",true),this::toggleDesktop);
        add.accept(toggleLabel("Blokir iklan & pelacak (ringan)","adblock",true),()->flip("adblock",true));
        add.accept(toggleLabel("Blokir pop-up","popups",true),()->{ flip("popups",true); applySettingsAll(); });
        add.accept(toggleLabel("Safe Browsing Google","safe_browsing",true),()->{ flip("safe_browsing",true); applySettingsAll(); });
        add.accept(toggleLabel("Cookie","cookies",true),()->{ flip("cookies",true); applySettingsAll(); });
        add.accept(toggleLabel("Cookie pihak ketiga","third_party_cookies",false),()->{ flip("third_party_cookies",false); applySettingsAll(); });
        add.accept(toggleLabel("JavaScript","js",true),()->{ flip("js",true); applySettingsAll(); web().reload(); });
        add.accept(toggleLabel("Muat gambar (hemat data bila mati)","images",true),()->{ flip("images",true); applySettingsAll(); web().reload(); });
        add.accept(toggleLabel("Putar video otomatis","autoplay",true),()->{ flip("autoplay",true); applySettingsAll(); });
        add.accept(toggleLabel("Izin lokasi situs","location_on",true),()->{ flip("location_on",true); applySettingsAll(); });
        add.accept(toggleLabel("Mode gelap paksa","force_dark",false),()->{ flip("force_dark",false); applySettingsAll(); web().reload(); });
        add.accept("🔤 Ukuran teks: "+prefs.getInt("text_zoom",100)+"%",this::textSizeDialog);
        add.accept("🗑️ Hapus data penjelajahan…",this::clearDataDialog);
        add.accept(toggleLabel("🐞 Remote debugging USB (DevTools)","dev_mode",true),()->{
            flip("dev_mode",true);
            WebView.setWebContentsDebuggingEnabled(pref("dev_mode",true));
            toast(pref("dev_mode",true)?"Sambungkan USB lalu buka chrome://inspect di komputer":"Remote debugging mati");
        });
        add.accept("ℹ️ Tentang Browser Ringan Olivia v2.0",this::showHelp);
        new AlertDialog.Builder(this).setTitle("⚙️ Setelan")
            .setItems(labels.toArray(new String[0]),(d,i)->{ acts.get(i).run(); }).show();
    }
    String toggleLabel(String name,String key,boolean def){ return name+": "+(pref(key,def)?"AKTIF ✓":"MATI"); }
    void flip(String key,boolean def){ prefs.edit().putBoolean(key,!pref(key,def)).apply(); }
    void searchEngineDialog(){
        String[] names={"Google","Bing","DuckDuckGo","Brave","Yandex","Ecosia"};
        String[] keys={"google","bing","duckduckgo","brave","yandex","ecosia"};
        new AlertDialog.Builder(this).setTitle("Mesin pencari").setItems(names,(d,i)->{
            prefs.edit().putString("search_engine",keys[i]).apply(); toast("Mesin pencari: "+names[i]);
        }).show();
    }
    void clearDataDialog(){
        String[] items={"Riwayat penjelajahan","Cookie & data situs","Cache (gambar/file sementara)","Bookmark","Daftar baca & halaman offline"};
        boolean[] checked={true,true,true,false,false};
        new AlertDialog.Builder(this).setTitle("🗑️ Hapus data penjelajahan")
            .setMultiChoiceItems(items,checked,(d,i,on)->checked[i]=on)
            .setPositiveButton("Hapus",(d,w)->{
                SharedPreferences.Editor e=prefs.edit();
                if(checked[0]) e.remove("history").remove("session_tabs");
                if(checked[3]) e.remove("bookmarks");
                if(checked[4]) e.remove("reading").remove("offline");
                e.apply();
                if(checked[1]){ CookieManager.getInstance().removeAllCookies(null);
                    WebStorage.getInstance().deleteAllData(); }
                if(checked[2]) for(Tab t:tabs){ t.w.clearCache(true); t.w.clearHistory(); t.w.clearFormData(); }
                updateStar(); toast("Data terpilih dihapus");
            })
            .setNegativeButton("Batal",null).show();
    }
    void showHelp(){
        new AlertDialog.Builder(this).setTitle("Browser Ringan Olivia v2.0")
            .setMessage("Browser sedetail Chrome, tetap ringan (tanpa library tambahan), mesin Chromium Android System WebView — Blink + V8, mesin yang sama dengan Chrome.\n\n"
            +"FITUR: tab desktop + semat/duplikat/ikhtisar tab, tab samaran, pulihkan sesi, omnibox dengan saran riwayat/bookmark + pencarian suara, bookmark/riwayat/daftar baca terkelola, unduhan (termasuk blob), simpan offline, mode baca, terjemah, tangkap layar, cetak/PDF, pintasan layar utama, blokir iklan ringan, Safe Browsing, info situs, setelan lengkap, buka index.html & folder website, DevTools ala Kiwi + inspect + view-source + userscript + remote debugging USB.\n\n"
            +"PINTASAN KEYBOARD (bila ada): Ctrl+T tab baru · Ctrl+W tutup · Ctrl+R muat ulang · Ctrl+L omnibox · Ctrl+F cari · Ctrl+D bookmark · Ctrl+Shift+T tab tertutup.\n\n"
            +"BATAS JUJUR: ekstensi Chrome (.crx / Chrome Web Store) TIDAK bisa dipasang di WebView Android — tidak ada API chrome.*. Penggantinya Userscript Manager. Untuk ekstensi sungguhan ada Kiwi/Lemur Browser. Kata sandi tersimpan Chrome tidak ikut; isian otomatis memakai autofill Android.")
            .setPositiveButton("Mengerti",null).show();
    }

    // ===== Mode Developer ala Kiwi =====
    String jsQuote(String s){
        return "'"+s.replace("\\","\\\\").replace("'","\\'").replace("\n","\\n").replace("\r","")+"'";
    }
    void devEval(String js,ValueCallback<String> cb){ web().evaluateJavascript(js,cb); }
    String unquoteJs(String v){
        if(v==null) return "";
        try{ return new org.json.JSONArray("["+v+"]").getString(0); }
        catch(Exception e){ return v; }
    }
    void showDevTools(String startTab){
        web().evaluateJavascript(CONSOLE_HOOK,null);
        LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(10),dp(6),dp(10),dp(6));
        HorizontalScrollView hsv=new HorizontalScrollView(this); hsv.setHorizontalScrollBarEnabled(false);
        LinearLayout tabsRow=new LinearLayout(this); tabsRow.setOrientation(LinearLayout.HORIZONTAL);
        hsv.addView(tabsRow); root.addView(hsv);
        ScrollView sv=new ScrollView(this);
        devOutput=new TextView(this); devOutput.setTextSize(12);
        devOutput.setTypeface(Typeface.MONOSPACE); devOutput.setTextIsSelectable(true);
        sv.addView(devOutput); root.addView(sv,new LinearLayout.LayoutParams(-1,dp(340)));
        LinearLayout runRow=new LinearLayout(this); runRow.setOrientation(LinearLayout.HORIZONTAL);
        EditText input=new EditText(this); input.setHint("> ketik JavaScript, mis. document.title");
        input.setSingleLine(true); input.setTextSize(13);
        runRow.addView(input,new LinearLayout.LayoutParams(0,-2,1));
        TextView runBtn=btn("▶ Jalankan",v->{
            String code=input.getText().toString().trim(); if(code.length()==0) return;
            devOutput.append("> "+code+"\n");
            devEval("(function(){try{var r=eval("+jsQuote(code)+");"
                +"return (r===undefined?'undefined':(typeof r==='object'?JSON.stringify(r,null,1):String(r)))}"
                +"catch(e){return 'Error: '+(e.stack||e)}})()",
                val->devOutput.append(unquoteJs(val)+"\n"));
            input.setText("");
        });
        runBtn.setTextSize(14); runRow.addView(runBtn); root.addView(runRow);
        String[][] devTabs={{"Elements","elements"},{"Console","console"},{"Network","network"},
            {"Storage","storage"},{"Info","info"},{"🎯 Inspect","inspect"},
            {"🧾 Source","source"},{"🧩 Userscript","userscript"},{"Salin isi","copy"},{"Bersihkan","clear"}};
        AlertDialog[] holder=new AlertDialog[1];
        for(String[] t:devTabs){
            TextView b=btn(t[0],v->{
                if(t[1].equals("inspect")){ if(holder[0]!=null) holder[0].dismiss(); toggleInspect(); }
                else if(t[1].equals("source")){ if(holder[0]!=null) holder[0].dismiss(); openViewSource(web().getUrl()); }
                else if(t[1].equals("userscript")){ if(holder[0]!=null) holder[0].dismiss(); userscriptManager(); }
                else if(t[1].equals("copy")) copy(devOutput.getText().toString());
                else if(t[1].equals("clear")){ consoleLogs.clear(); devOutput.setText(""); }
                else loadDevTab(t[1]);
            });
            b.setTextSize(13); b.setBackgroundColor(Color.rgb(35,30,45));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,dp(38));
            lp.setMargins(dp(2),dp(2),dp(2),dp(2)); tabsRow.addView(b,lp);
        }
        AlertDialog dlg=new AlertDialog.Builder(this)
            .setTitle("🛠️ DevTools — "+(web().getTitle()==null?"":web().getTitle()))
            .setView(root).setPositiveButton("Tutup",(d,w)->devOutput=null)
            .setOnDismissListener(d->devOutput=null).create();
        holder[0]=dlg; dlg.show(); loadDevTab(startTab);
    }
    void loadDevTab(String tabName){
        devTabCurrent=tabName;
        if(devOutput==null) return;
        if(tabName.equals("console")){
            StringBuilder sb=new StringBuilder();
            if(consoleLogs.isEmpty()) sb.append("(belum ada log — log/error halaman akan muncul di sini)\n");
            for(String l:consoleLogs) sb.append(l).append("\n");
            devOutput.setText(sb.toString()); return;
        }
        devOutput.setText("Memuat…");
        String js;
        if(tabName.equals("elements")){
            js="(function(){var out=[],n=0;function walk(el,d){if(n>400)return;n++;"
              +"var a='';for(var i=0;i<el.attributes.length;i++){var at=el.attributes[i];"
              +"a+=' '+at.name+'=\"'+String(at.value).slice(0,60)+'\"'}"
              +"out.push(new Array(d+1).join('  ')+'<'+el.tagName.toLowerCase()+a+'>');"
              +"for(var i=0;i<el.children.length;i++)walk(el.children[i],d+1)}"
              +"walk(document.documentElement,0);"
              +"return out.join('\\n')+(n>400?'\\n…(dipotong 400 elemen)':'')})()";
        } else if(tabName.equals("network")){
            js="(function(){var es=performance.getEntriesByType('resource');"
              +"if(!es.length)return 'Belum ada resource tercatat. Muat ulang halaman lalu buka lagi.';"
              +"return es.map(function(e){return '['+(e.initiatorType||'?')+'] '+e.name"
              +"+'\\n   '+Math.round(e.duration)+' ms'+(e.transferSize?' · '+e.transferSize+' B':'')}).join('\\n')})()";
        } else if(tabName.equals("storage")){
            js="(function(){function dump(st){var o=[];try{for(var i=0;i<st.length;i++){var k=st.key(i);"
              +"o.push(k+' = '+String(st.getItem(k)).slice(0,200))}}catch(e){o.push('(tidak bisa dibaca)')} "
              +"return o.length?o.join('\\n'):'(kosong)'}"
              +"return '== localStorage ==\\n'+dump(localStorage)"
              +"+'\\n\\n== sessionStorage ==\\n'+dump(sessionStorage)"
              +"+'\\n\\n== cookie (document.cookie) ==\\n'+(document.cookie||'(kosong / HttpOnly)')})()";
        } else {
            js="(function(){var n=performance.getEntriesByType('navigation')[0];"
              +"return 'URL: '+location.href+'\\nJudul: '+document.title"
              +"+'\\nUser-Agent: '+navigator.userAgent"
              +"+'\\nViewport: '+innerWidth+'x'+innerHeight+' · DPR '+devicePixelRatio"
              +"+'\\nBahasa: '+navigator.language+' · Online: '+navigator.onLine"
              +"+(n?'\\nDOM siap: '+Math.round(n.domContentLoadedEventEnd)+' ms · Selesai: '+Math.round(n.loadEventEnd)+' ms':'')"
              +"+(performance.memory?'\\nMemori JS: '+Math.round(performance.memory.usedJSHeapSize/1048576)+' MB':'')"
              +"+'\\nElemen DOM: '+document.getElementsByTagName('*').length})()";
        }
        devEval(js,val->{ if(devOutput!=null) devOutput.setText(unquoteJs(val)); });
    }
    void toggleInspect(){
        inspectOn=!inspectOn;
        if(!inspectOn){
            web().evaluateJavascript("(function(){if(window.__oliviaInspectOff)window.__oliviaInspectOff()})()",null);
            toast("Inspect mati"); return;
        }
        web().evaluateJavascript(CONSOLE_HOOK,null);
        String js="(function(){if(window.__oliviaInspectOff)window.__oliviaInspectOff();"
          +"var hl=document.createElement('div');"
          +"hl.style.cssText='position:fixed;pointer-events:none;border:2px solid #ff2d78;background:rgba(255,45,120,.15);z-index:2147483647;transition:all .08s';"
          +"document.body.appendChild(hl);"
          +"function sel(el){var p=[];while(el&&el.nodeType===1&&p.length<5){var s=el.tagName.toLowerCase();"
          +"if(el.id){s+='#'+el.id;p.unshift(s);break}"
          +"if(el.className&&typeof el.className==='string'&&el.className.trim())s+='.'+el.className.trim().split(/\\s+/).join('.');"
          +"p.unshift(s);el=el.parentElement}return p.join(' > ')}"
          +"function over(e){var el=document.elementFromPoint(e.clientX,e.clientY);if(!el||el===hl)return;"
          +"var r=el.getBoundingClientRect();hl.style.left=r.left+'px';hl.style.top=r.top+'px';"
          +"hl.style.width=r.width+'px';hl.style.height=r.height+'px'}"
          +"function click(e){e.preventDefault();e.stopPropagation();"
          +"var el=document.elementFromPoint(e.clientX,e.clientY);if(!el||el===hl)return;"
          +"window.__oliviaInspectEl=el;var r=el.getBoundingClientRect();var cs=getComputedStyle(el);"
          +"var attrs={};for(var i=0;i<el.attributes.length;i++)attrs[el.attributes[i].name]=el.attributes[i].value;"
          +"OliviaDev.inspect(JSON.stringify({tag:el.tagName.toLowerCase(),selector:sel(el),"
          +"id:el.id||'',cls:(typeof el.className==='string'?el.className:''),attrs:attrs,"
          +"text:(el.innerText||'').slice(0,300),html:el.outerHTML.slice(0,1200),"
          +"rect:Math.round(r.width)+'x'+Math.round(r.height)+' @ '+Math.round(r.left)+','+Math.round(r.top),"
          +"font:cs.fontSize+' '+cs.fontFamily,color:cs.color,bg:cs.backgroundColor,display:cs.display}));"
          +"window.__oliviaInspectOff()}"
          +"document.addEventListener('touchmove',function(e){over(e.touches[0])},true);"
          +"document.addEventListener('mousemove',over,true);"
          +"document.addEventListener('click',click,true);"
          +"window.__oliviaInspectOff=function(){hl.remove();"
          +"document.removeEventListener('mousemove',over,true);"
          +"document.removeEventListener('click',click,true);window.__oliviaInspectOff=null};"
          +"return 'on'})()";
        web().evaluateJavascript(js,v->toast("🎯 Inspect aktif — ketuk elemen di halaman"));
    }
    void showInspectResult(String json){
        inspectOn=false;
        String pretty=json;
        try{ pretty=new org.json.JSONObject(json).toString(2); }catch(Exception e){}
        final String text=pretty;
        ScrollView sv=new ScrollView(this);
        TextView tv=new TextView(this); tv.setText(text); tv.setTextSize(12);
        tv.setTypeface(Typeface.MONOSPACE); tv.setTextIsSelectable(true); tv.setPadding(dp(16),dp(8),dp(16),dp(8));
        sv.addView(tv);
        new AlertDialog.Builder(this).setTitle("🎯 Elemen terpilih").setView(sv)
            .setPositiveButton("Aksi elemen…",(d,w)->
                new AlertDialog.Builder(this).setTitle("Aksi elemen")
                    .setItems(new String[]{"✏️ Ubah teks elemen","🎨 Ubah style CSS elemen","🗑️ Hapus elemen dari halaman"},(d2,i)->{
                        if(i==0) inputDialog("Ubah teks elemen","Teks baru","",t->
                            web().evaluateJavascript("(function(){if(window.__oliviaInspectEl)window.__oliviaInspectEl.innerText="+jsQuote(t)+"})()",null));
                        else if(i==1) inputDialog("Ubah style CSS","Contoh: color:red;font-size:24px","",t->
                            web().evaluateJavascript("(function(){if(window.__oliviaInspectEl)window.__oliviaInspectEl.style.cssText+=';"+t.replace("'","")+"'})()",null));
                        else web().evaluateJavascript("(function(){if(window.__oliviaInspectEl)window.__oliviaInspectEl.remove()})()",
                            v->toast("Elemen dihapus (muat ulang untuk kembali)"));
                    }).show())
            .setNeutralButton("⧉ Salin detail",(d,w)->copy(text))
            .setNegativeButton("Tutup",null).show();
    }
    void openViewSource(String url){
        if(url==null||url.length()==0){ toast("Tidak ada halaman"); return; }
        if(url.startsWith("view-source:")) url=url.substring(12);
        if(url.equals(web().getUrl())){
            web().evaluateJavascript("(function(){return '<!DOCTYPE html>\\n'+document.documentElement.outerHTML})()",val->{
                showSourceTab(unquoteJs(val));
            });
        } else {
            final String target=url;
            toast("Mengambil sumber…");
            new Thread(()->{
                String src;
                try{
                    java.net.HttpURLConnection c=(java.net.HttpURLConnection)new java.net.URL(target).openConnection();
                    c.setRequestProperty("User-Agent",DESKTOP_UA);
                    c.setConnectTimeout(15000); c.setReadTimeout(20000);
                    InputStream in=c.getInputStream();
                    ByteArrayOutputStream bos=new ByteArrayOutputStream();
                    byte[] buf=new byte[16384]; int n,total=0;
                    while((n=in.read(buf))>0&&total<2000000){ bos.write(buf,0,n); total+=n; }
                    in.close(); src=new String(bos.toByteArray(),"UTF-8");
                }catch(Exception e){ src="Gagal mengambil sumber: "+e.getMessage(); }
                final String s=src;
                runOnUiThread(()->showSourceTab(s));
            }).start();
        }
    }
    void showSourceTab(String src){
        String html="<html><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'>"
            +"<title>view-source</title><style>body{background:#111;color:#d6f5d6;font:12px monospace;white-space:pre-wrap;word-break:break-all;padding:12px}</style></head>"
            +"<body>"+escHtml(src)+"</body></html>";
        Tab t=newTab("about:blank",tab().incognito,false);
        t.w.loadDataWithBaseURL(null,html,"text/html","UTF-8",null);
    }
    // ===== Userscript Manager (banyak skrip, pola cocok) =====
    org.json.JSONArray userscripts(){
        try{ return new org.json.JSONArray(prefs.getString("userscripts","[]")); }
        catch(Exception e){ return new org.json.JSONArray(); }
    }
    void saveUserscripts(org.json.JSONArray a){ prefs.edit().putString("userscripts",a.toString()).apply(); }
    void migrateUserscripts(){
        if(prefs.contains("userscripts")) return;
        org.json.JSONArray a=new org.json.JSONArray();
        String old=prefs.getString("userscript","");
        if(old.length()>0){
            try{
                org.json.JSONObject o=new org.json.JSONObject();
                o.put("name","Skrip lama"); o.put("match","*"); o.put("code",old);
                o.put("on",prefs.getBoolean("userscript_on",false)); a.put(o);
            }catch(Exception ignored){}
        }
        saveUserscripts(a);
    }
    void runUserscripts(WebView v,String url){
        if(url==null) return;
        org.json.JSONArray a=userscripts();
        for(int i=0;i<a.length();i++){
            try{
                org.json.JSONObject o=a.getJSONObject(i);
                if(!o.optBoolean("on",false)) continue;
                String match=o.optString("match","*");
                if(match.equals("*")||url.contains(match))
                    v.evaluateJavascript("(function(){try{"+o.optString("code","")+"}catch(e){}})()",null);
            }catch(Exception ignored){}
        }
    }

    // ===== Tor (Orbot resmi) & VPN sistem — legal, tanpa VPN/Tor palsu =====
    boolean vpnActive(){
        try{
            ConnectivityManager cm=(ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
            Network n=cm.getActiveNetwork(); if(n==null) return false;
            NetworkCapabilities c=cm.getNetworkCapabilities(n);
            return c!=null && c.hasTransport(NetworkCapabilities.TRANSPORT_VPN);
        }catch(Exception e){ return false; }
    }
    boolean orbotInstalled(){
        try{ getPackageManager().getPackageInfo("org.torproject.android",0); return true; }
        catch(Exception e){ return false; }
    }
    void applyTor(boolean reloadAfter){
        new Thread(()->{
            boolean ready=false;
            try{ java.net.Socket so=new java.net.Socket();
                so.connect(new java.net.InetSocketAddress("127.0.0.1",9050),900);
                ready=so.isConnected(); so.close();
            }catch(Exception ignored){}
            torReady=ready;
            final boolean readyF=ready;
            final boolean ok=setProxyOverride(ready);
            runOnUiThread(()->{
                if(pref("tor_on",false)){
                    if(readyF&&ok) toast("🧅 Tor aktif lewat Orbot — cek di check.torproject.org");
                    else if(!orbotInstalled()) toast("Orbot belum terpasang — buka menu Tor & VPN untuk pasang resmi");
                    else toast("Orbot belum berjalan — halaman diblokir demi keamanan IP");
                }
                if(reloadAfter) web().reload();
            });
        }).start();
    }
    boolean setProxyOverride(boolean tor){
        try{
            Class<?> feat=Class.forName("androidx.webkit.WebViewFeature");
            Object supported=feat.getMethod("isFeatureSupported",String.class).invoke(null,"PROXY_OVERRIDE");
            if(!Boolean.TRUE.equals(supported)) return false;
            Class<?> pc=Class.forName("androidx.webkit.ProxyController");
            Object inst=pc.getMethod("getInstance").invoke(null);
            java.util.concurrent.Executor ex=r->r.run();
            if(tor){
                Class<?> builderCls=Class.forName("androidx.webkit.ProxyConfig$Builder");
                Object builder=builderCls.getDeclaredConstructor().newInstance();
                builderCls.getMethod("addProxyRule",String.class).invoke(builder,"socks5://127.0.0.1:9050");
                Object cfg=builderCls.getMethod("build").invoke(builder);
                pc.getMethod("setProxyOverride",Class.forName("androidx.webkit.ProxyConfig"),
                    java.util.concurrent.Executor.class,Runnable.class).invoke(inst,cfg,ex,(Runnable)()->{});
            } else {
                pc.getMethod("clearProxyOverride",java.util.concurrent.Executor.class,Runnable.class)
                  .invoke(inst,ex,(Runnable)()->{});
            }
            return true;
        }catch(Exception e){ return false; }
    }
    void showTorVpn(){
        boolean tor=pref("tor_on",false);
        String[] items={
            tor?"🧅 Tor: AKTIF (ketuk = matikan)":"🧅 Tor: MATI (ketuk = aktifkan lewat Orbot)",
            orbotInstalled()?"▶ Buka Orbot (Tor resmi)":"⬇ Pasang Orbot resmi (Play Store / F-Droid)",
            "🔎 Cek Tor saya (check.torproject.org)",
            "🌐 Cek IP publik saya",
            vpnActive()?"🛡️ VPN sistem: AKTIF ✓ — buka setelan VPN":"🛡️ VPN sistem: MATI — buka setelan VPN Android",
            "⬇ Pasang WireGuard resmi (VPN gratis, server sendiri)",
            "⬇ Pasang Proton VPN resmi (ada paket gratis)",
            "ℹ️ Panduan Tor & VPN yang aman"
        };
        new AlertDialog.Builder(this).setTitle("🧅 Tor & VPN")
            .setItems(items,(d,i)->{
                if(i==0){
                    boolean v=!tor; prefs.edit().putBoolean("tor_on",v).apply();
                    if(v){ toast("Menyiapkan Tor lewat Orbot…"); applyTor(true); }
                    else { torReady=false; setProxyOverride(false); toast("Tor mati, koneksi normal"); web().reload(); }
                } else if(i==1){
                    if(orbotInstalled()){
                        Intent in=getPackageManager().getLaunchIntentForPackage("org.torproject.android");
                        if(in!=null) startActivity(in); else toast("Orbot tidak bisa dibuka");
                    } else newTab("https://play.google.com/store/apps/details?id=org.torproject.android",false,true);
                } else if(i==2) newTab("https://check.torproject.org/",false,true);
                else if(i==3) newTab("https://ifconfig.me/",false,true);
                else if(i==4){
                    try{ startActivity(new Intent(Settings.ACTION_VPN_SETTINGS)); }
                    catch(Exception e){ toast("Setelan VPN tidak ditemukan di HP ini"); }
                }
                else if(i==5) newTab("https://play.google.com/store/apps/details?id=com.wireguard.android",false,true);
                else if(i==6) newTab("https://play.google.com/store/apps/details?id=ch.protonvpn.android",false,true);
                else new AlertDialog.Builder(this).setTitle("Panduan Tor & VPN aman")
                    .setMessage("TOR: Browser ini memakai Orbot, aplikasi Tor resmi dari Tor Project — bukan Tor palsu buatan sendiri. Urutan pakai: 1) Pasang & buka Orbot, 2) nyalakan Tor di Orbot sampai terhubung, 3) aktifkan Tor di menu ini, 4) cek check.torproject.org. Bila Orbot mati, halaman sengaja diblokir (fail-closed) supaya IP asli Olivia tidak bocor. Alamat .onion bisa dibuka saat Tor aktif.\n\n"
                    +"VPN: Android hanya mengizinkan satu VPN sistem aktif. Browser ini tidak membuat VPN palsu/server sendiri; pakai VPN resmi tepercaya (WireGuard untuk server sendiri, Proton VPN paket gratis, atau VPN berbayar pilihan Olivia) lalu nyalakan dari setelan VPN Android. Status VPN terbaca otomatis di menu ini.\n\n"
                    +"Pilih Tor ATAU VPN, jangan ditumpuk sembarangan. Tor lebih lambat itu normal. Tor/VPN menyembunyikan IP dari situs, tapi tidak membuat Olivia kebal: tetap jangan login akun pribadi di mode Tor bila tujuannya anonim, dan hanya pakai untuk hal legal.")
                    .setPositiveButton("Mengerti",null).show();
            }).show();
    }

    // ===== Ekstensi bawaan ringan (pengganti .crx, kode sendiri) =====
    static final String[][] EXTENSIONS={
        {"adblock","🛡️ Blokir iklan & tracker","1"},
        {"ext_cookie","🍪 Sembunyikan banner cookie","0"},
        {"ext_dark","🌙 Mode gelap semua situs","0"},
        {"ext_warm","🟠 Filter cahaya kuning (mata nyaman)","0"},
        {"ext_noautoplay","⏸️ Matikan autoplay video","0"},
        {"ext_videospeed","⏩ Kecepatan video 1,5×","0"},
        {"ext_bigtext","🔤 Teks halaman lebih besar","0"},
        {"ext_noanim","🧊 Matikan animasi halaman (hemat baterai)","0"},
        {"ext_reader","📖 Mode baca otomatis (sembunyikan header/sidebar)","0"},
        {"ext_sametab","🔗 Link selalu buka di tab sama","0"},
        {"ext_lazyimg","🖼️ Gambar lazy-load (hemat data)","1"},
        {"ext_cleanurl","🧹 Bersihkan parameter pelacak di link (utm_ dll)","0"}
    };
    void showExtensions(){
        String[] labels=new String[EXTENSIONS.length]; boolean[] checked=new boolean[EXTENSIONS.length];
        for(int i=0;i<EXTENSIONS.length;i++){
            labels[i]=EXTENSIONS[i][1];
            checked[i]=pref(EXTENSIONS[i][0],EXTENSIONS[i][2].equals("1"));
        }
        new AlertDialog.Builder(this).setTitle("🧩 Ekstensi bawaan — ketuk untuk nyala/mati")
            .setMultiChoiceItems(labels,checked,(d,i,on)->{
                prefs.edit().putBoolean(EXTENSIONS[i][0],on).apply();
            })
            .setPositiveButton("Terapkan (muat ulang)",(d,w)->web().reload())
            .setNeutralButton("＋ Ekstensi kustom (Userscript)",(d,w)->userscriptManager())
            .setNegativeButton("Tutup",null).show();
    }
    void applyExtensions(WebView v){
        StringBuilder js=new StringBuilder("(function(){try{");
        if(pref("ext_cookie",false)) js.append(
          "document.querySelectorAll('[class*=cookie i],[id*=cookie i],[class*=consent i],[id*=consent i],[class*=gdpr i]').forEach(function(e){e.style.display='none'});");
        if(pref("ext_dark",false)) js.append(
          "var s=document.createElement('style');s.textContent='html{filter:invert(1) hue-rotate(180deg);background:#111}img,video,canvas{filter:invert(1) hue-rotate(180deg)}';document.head.appendChild(s);");
        if(pref("ext_warm",false)) js.append(
          "var s2=document.createElement('style');s2.textContent='html{filter:sepia(.45) saturate(.85) brightness(.96)}';document.head.appendChild(s2);");
        if(pref("ext_noautoplay",false)) js.append(
          "document.querySelectorAll('video').forEach(function(x){x.autoplay=false;x.pause()});");
        if(pref("ext_videospeed",false)) js.append(
          "document.querySelectorAll('video').forEach(function(x){x.playbackRate=1.5});");
        if(pref("ext_bigtext",false)) js.append(
          "var s3=document.createElement('style');s3.textContent='body{font-size:115%!important;line-height:1.65!important}';document.head.appendChild(s3);");
        if(pref("ext_noanim",false)) js.append(
          "var s4=document.createElement('style');s4.textContent='*{animation:none!important;transition:none!important}';document.head.appendChild(s4);");
        if(pref("ext_reader",false)) js.append(
          "document.querySelectorAll('header,footer,nav,aside,[class*=sidebar i],[class*=popup i],[class*=modal i]').forEach(function(e){e.style.display='none'});");
        if(pref("ext_sametab",false)) js.append(
          "document.querySelectorAll('a[target=_blank]').forEach(function(a){a.removeAttribute('target')});");
        if(pref("ext_lazyimg",true)) js.append(
          "document.querySelectorAll('img').forEach(function(x){x.loading='lazy';x.decoding='async'});");
        if(pref("ext_cleanurl",false)) js.append(
          "document.querySelectorAll('a[href]').forEach(function(a){try{var u=new URL(a.href);['utm_source','utm_medium','utm_campaign','utm_term','utm_content','fbclid','gclid'].forEach(function(k){u.searchParams.delete(k)});a.href=u.toString()}catch(e){}});");
        js.append("}catch(e){}})()");
        v.evaluateJavascript(js.toString(),null);
    }
    void userscriptManager(){
        org.json.JSONArray a=userscripts();
        List<String> labels=new ArrayList<>();
        for(int i=0;i<a.length();i++){
            try{ org.json.JSONObject o=a.getJSONObject(i);
                labels.add((o.optBoolean("on",false)?"✓ ":"○ ")+o.optString("name","Skrip")+"  ·  "+o.optString("match","*"));
            }catch(Exception ignored){}
        }
        labels.add("＋ Tambah userscript baru");
        new AlertDialog.Builder(this).setTitle("🧩 Userscript Manager — pengganti ekstensi")
            .setItems(labels.toArray(new String[0]),(d,i)->{
                if(i>=a.length()) editUserscript(-1);
                else{
                    try{
                        org.json.JSONObject o=a.getJSONObject(i);
                        new AlertDialog.Builder(this).setTitle(o.optString("name","Skrip"))
                            .setItems(new String[]{o.optBoolean("on",false)?"Matikan":"Aktifkan","Ubah","Jalankan sekali sekarang","Hapus"},(d2,k)->{
                                try{
                                    if(k==0){ o.put("on",!o.optBoolean("on",false)); saveUserscripts(a); userscriptManager(); }
                                    else if(k==1) editUserscript(i);
                                    else if(k==2) web().evaluateJavascript("(function(){try{"+o.optString("code","")+"}catch(e){alert(e)}})()",null);
                                    else { a.remove(i); saveUserscripts(a); toast("Userscript dihapus"); }
                                }catch(Exception ignored){}
                            }).show();
                    }catch(Exception ignored){}
                }
            })
            .setNegativeButton("Tutup",null).show();
    }
    void editUserscript(int idx){
        org.json.JSONArray a=userscripts();
        String name="",match="*",code="";
        if(idx>=0){ try{ org.json.JSONObject o=a.getJSONObject(idx);
            name=o.optString("name",""); match=o.optString("match","*"); code=o.optString("code",""); }catch(Exception ignored){} }
        LinearLayout ll=new LinearLayout(this); ll.setOrientation(LinearLayout.VERTICAL);
        EditText etName=new EditText(this); etName.setHint("Nama skrip"); etName.setText(name);
        EditText etMatch=new EditText(this); etMatch.setHint("Berlaku di alamat mengandung… (* = semua)"); etMatch.setText(match);
        EditText etCode=new EditText(this); etCode.setHint("JavaScript…"); etCode.setText(code);
        etCode.setMinLines(6); etCode.setGravity(Gravity.TOP); etCode.setTypeface(Typeface.MONOSPACE);
        ll.addView(etName); ll.addView(etMatch); ll.addView(etCode);
        new AlertDialog.Builder(this).setTitle(idx>=0?"Ubah userscript":"Userscript baru")
            .setMessage("Hanya pakai skrip yang Olivia percaya.")
            .setView(ll)
            .setPositiveButton("Simpan & aktifkan",(d,w)->{
                try{
                    org.json.JSONObject o=new org.json.JSONObject();
                    o.put("name",etName.getText().toString().trim().length()==0?"Skrip":etName.getText().toString().trim());
                    o.put("match",etMatch.getText().toString().trim().length()==0?"*":etMatch.getText().toString().trim());
                    o.put("code",etCode.getText().toString()); o.put("on",true);
                    if(idx>=0) a.put(idx,o); else a.put(o);
                    saveUserscripts(a); web().reload(); toast("Userscript aktif");
                }catch(Exception e){ toast("Gagal menyimpan: "+e.getMessage()); }
            })
            .setNegativeButton("Batal",null).show();
    }
    // ===== File lokal index.html / folder website =====
    File copyDoc(Uri uri,File dest) throws Exception {
        dest.getParentFile().mkdirs();
        InputStream in=getContentResolver().openInputStream(uri);
        OutputStream out=new FileOutputStream(dest);
        byte[] buf=new byte[16384]; int n; while((n=in.read(buf))>0) out.write(buf,0,n);
        in.close(); out.close(); return dest;
    }
    void copyTree(String docId,Uri treeUri,File destDir) throws Exception {
        Uri children=DocumentsContract.buildChildDocumentsUriUsingTree(treeUri,docId);
        Cursor c=getContentResolver().query(children,new String[]{
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE},null,null,null);
        if(c==null) return;
        while(c.moveToNext()){
            String id=c.getString(0),name=c.getString(1),mime=c.getString(2);
            if(DocumentsContract.Document.MIME_TYPE_DIR.equals(mime)) copyTree(id,treeUri,new File(destDir,name));
            else copyDoc(DocumentsContract.buildDocumentUriUsingTree(treeUri,id),new File(destDir,name));
        }
        c.close();
    }
    @Override protected void onActivityResult(int req,int res,Intent data){
        super.onActivityResult(req,res,data);
        if(req==REQ_UPLOAD){
            if(fileCallback!=null){
                Uri[] uris=null;
                if(res==RESULT_OK&&data!=null){
                    if(data.getClipData()!=null){
                        uris=new Uri[data.getClipData().getItemCount()];
                        for(int i=0;i<uris.length;i++) uris[i]=data.getClipData().getItemAt(i).getUri();
                    } else if(data.getData()!=null) uris=new Uri[]{data.getData()};
                }
                fileCallback.onReceiveValue(uris); fileCallback=null;
            }
            return;
        }
        if(req==REQ_VOICE){
            if(res==RESULT_OK&&data!=null){
                ArrayList<String> r=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                if(r!=null&&!r.isEmpty()) navigate(r.get(0));
            }
            return;
        }
        if(res!=RESULT_OK||data==null||data.getData()==null) return;
        final Uri uri=data.getData();
        if(req==REQ_HTML){
            new Thread(()->{
                try{
                    File dir=new File(getCacheDir(),"site-"+System.currentTimeMillis());
                    File f=copyDoc(uri,new File(dir,"index.html"));
                    runOnUiThread(()->web().loadUrl(Uri.fromFile(f).toString()));
                }catch(Exception e){ runOnUiThread(()->toast("Gagal membuka file: "+e.getMessage())); }
            }).start();
        } else if(req==REQ_FOLDER){
            toast("Menyalin folder website…");
            new Thread(()->{
                try{
                    File dir=new File(getCacheDir(),"site-"+System.currentTimeMillis()); dir.mkdirs();
                    copyTree(DocumentsContract.getTreeDocumentId(uri),uri,dir);
                    File idx=new File(dir,"index.html");
                    if(!idx.exists()){
                        File[] fs=dir.listFiles((d2,n)->n.toLowerCase().endsWith(".html"));
                        if(fs!=null&&fs.length>0) idx=fs[0];
                    }
                    final File target=idx;
                    runOnUiThread(()->{
                        if(target.exists()) web().loadUrl(Uri.fromFile(target).toString());
                        else toast("Tidak ada index.html di folder itu");
                    });
                }catch(Exception e){ runOnUiThread(()->toast("Gagal membuka folder: "+e.getMessage())); }
            }).start();
        }
    }
    @Override public boolean dispatchKeyEvent(KeyEvent e){
        if(e.getAction()==KeyEvent.ACTION_DOWN && e.isCtrlPressed()){
            switch(e.getKeyCode()){
                case KeyEvent.KEYCODE_T:
                    if(e.isShiftPressed()){ if(!recentlyClosed.isEmpty()) newTab(recentlyClosed.remove(0),false,true); }
                    else newTab(homepage(),false,true);
                    return true;
                case KeyEvent.KEYCODE_W: closeTab(active); return true;
                case KeyEvent.KEYCODE_R: web().reload(); return true;
                case KeyEvent.KEYCODE_L: omnibox.requestFocus(); omnibox.selectAll(); return true;
                case KeyEvent.KEYCODE_F: findBar.setVisibility(View.VISIBLE); findInput.requestFocus(); return true;
                case KeyEvent.KEYCODE_D: toggleBookmark(); return true;
                case KeyEvent.KEYCODE_N: newTab(homepage(),e.isShiftPressed(),true); return true;
            }
        }
        return super.dispatchKeyEvent(e);
    }
    @Override public void onBackPressed(){
        if(customView!=null){ ((FrameLayout)getWindow().getDecorView()).removeView(customView); customView=null;
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            if(customCb!=null) customCb.onCustomViewHidden(); return; }
        if(findBar.getVisibility()==View.VISIBLE){ findBar.setVisibility(View.GONE); web().clearMatches(); return; }
        if(web().canGoBack()) web().goBack(); else super.onBackPressed();
    }
    @Override protected void onNewIntent(Intent in){
        super.onNewIntent(in);
        if(in==null) return;
        if(in.getData()!=null) newTab(in.getData().toString(),false,true);
        else if(Intent.ACTION_SEND.equals(in.getAction())&&in.getStringExtra(Intent.EXTRA_TEXT)!=null)
            newTab(searchUrl(in.getStringExtra(Intent.EXTRA_TEXT)),false,true);
    }
    @Override protected void onDestroy(){
        saveSession();
        for(Tab t:tabs) t.w.destroy();
        super.onDestroy();
    }
}
