package app.cue.tv;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Cue for Fire TV: a full-screen WebView around the TV interface in assets/cue. */
public class MainActivity extends Activity {
    private WebView web;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.setBackgroundColor(0xFF0F0A0B);
        web.setFocusable(true);
        web.setFocusableInTouchMode(true);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);                 // keeps your list, ratings, key and diary
        s.setMediaPlaybackRequiresUserGesture(false); // free films start when you press Play
        s.setAllowFileAccess(true);
        s.setAllowUniversalAccessFromFileURLs(true);  // the bundled page may call TMDB and the Internet Archive
        s.setUserAgentString(s.getUserAgentString() + " CueTV");
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient());
        web.addJavascriptInterface(new Bridge(), "CueAndroid");
        setContentView(web);
        web.requestFocus(View.FOCUS_DOWN);
        if (state != null) web.restoreState(state);
        else web.loadUrl("file:///android_asset/cue/index.html");
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }

    @Override
    protected void onPause() { super.onPause(); web.onPause(); }

    @Override
    protected void onResume() { super.onResume(); web.onResume(); }

    /** The remote's Back button asks the page first; if it has nowhere to go back to, the app closes. */
    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.KEYCODE_BACK) {
            if (e.getAction() == KeyEvent.ACTION_UP) {
                web.evaluateJavascript("window.cueBack?String(window.cueBack()):'false'", r -> {
                    if (!"\"true\"".equals(r) && !"true".equals(r)) finish();
                });
            }
            return true;
        }
        return super.dispatchKeyEvent(e);
    }

    private static String norm(String x) {
        return x.toLowerCase(Locale.US).replace("+", " plus").replaceAll("[^a-z0-9]", "");
    }

    /** Finds an installed app whose name matches a TMDB provider name, e.g. "Netflix" or "Disney Plus". */
    private Intent findApp(String provider) {
        String want = norm(provider).replace("amazonprimevideo", "primevideo").replace("withads", "").replace("basic", "");
        PackageManager pm = getPackageManager();
        List<ResolveInfo> apps = new ArrayList<>();
        for (String cat : new String[]{Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER}) {
            apps.addAll(pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(cat), 0));
        }
        for (ResolveInfo ri : apps) {
            String label = norm(String.valueOf(ri.loadLabel(pm)));
            if (label.isEmpty()) continue;
            if (label.equals(want) || label.contains(want) || want.contains(label) && label.length() >= 3) {
                Intent i = pm.getLeanbackLaunchIntentForPackage(ri.activityInfo.packageName);
                if (i == null) i = pm.getLaunchIntentForPackage(ri.activityInfo.packageName);
                if (i != null) return i;
            }
        }
        return null;
    }

    private class Bridge {
        /** "Watch on Netflix": opens the Netflix app if installed, otherwise its Appstore page. */
        @JavascriptInterface
        public void openProvider(String provider, String title) {
            runOnUiThread(() -> {
                Intent app = findApp(provider);
                try {
                    if (app != null) {
                        app.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(app);
                        Toast.makeText(MainActivity.this, "Search for \"" + title + "\" in " + provider, Toast.LENGTH_LONG).show();
                    } else {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("amzn://apps/android?s=" + Uri.encode(provider))));
                        Toast.makeText(MainActivity.this, provider + " isn't installed yet. Here it is in the Appstore.", Toast.LENGTH_LONG).show();
                    }
                } catch (Exception ex) {
                    Toast.makeText(MainActivity.this, "Couldn't open " + provider, Toast.LENGTH_LONG).show();
                }
            });
        }

        /** Which of these streaming apps are installed? Returns a JSON array of their names. */
        @JavascriptInterface
        public String installedApps(String namesJson) {
            org.json.JSONArray out = new org.json.JSONArray();
            try {
                org.json.JSONArray names = new org.json.JSONArray(namesJson);
                for (int i = 0; i < names.length(); i++) {
                    String n = names.getString(i);
                    if (findApp(n) != null) out.put(n);
                }
            } catch (Exception ignored) { }
            return out.toString();
        }

        /** Opens a web page (for example JustWatch) in the Fire TV browser. */
        @JavascriptInterface
        public void openUrl(String url) {
            runOnUiThread(() -> {
                try {
                    Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                } catch (Exception ex) {
                    Toast.makeText(MainActivity.this, "No web browser on this Fire TV. Install Silk or Firefox from the Appstore.", Toast.LENGTH_LONG).show();
                }
            });
        }

        @JavascriptInterface
        public void openService(String service, String title) { openProvider(service, title); }
    }
}
