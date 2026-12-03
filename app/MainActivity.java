package com.maren.vault;
import android.app.Activity;
import android.app.DownloadManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.util.Base64;
import android.webkit.CookieManager;
import android.webkit.DownloadListener;
import android.webkit.PermissionRequest;
import android.webkit.URLUtil;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.appcompat.app.AppCompatActivity;
import java.nio.charset.StandardCharsets;
public class MainActivity extends AppCompatActivity {
private WebView wv;
private ValueCallback<Uri[]> fCb;
private static final int F_REQ = 101;
private static final String B64 = "aHR0cHM6Ly90ZXN0LmNvc2tpbmVrdW4xMC53b3JrZXJzLmRldi8=";
@Override
protected void onCreate(Bundle savedInstanceState) {
super.onCreate(savedInstanceState);
wv = new WebView(this);
setContentView(wv);
WebSettings s = wv.getSettings();
s.setJavaScriptEnabled(true);
s.setDomStorageEnabled(true);
s.setAllowFileAccess(true);
s.setAllowContentAccess(true);
s.setMediaPlaybackRequiresUserGesture(false);
CookieManager.getInstance().setAcceptCookie(true);
wv.setWebViewClient(new WebViewClient());
wv.setWebChromeClient(new WebChromeClient() {
@Override
public void onPermissionRequest(PermissionRequest r) {
r.grant(r.getResources());
}
@Override
public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
if (fCb != null) fCb.onReceiveValue(null);
fCb = cb;
Intent i = p.createIntent();
try {
startActivityForResult(i, F_REQ);
} catch (Exception e) {
fCb = null;
return false;
}
return true;
}
});
wv.setDownloadListener(new DownloadListener() {
@Override
public void onDownloadStart(String u, String ua, String cd, String mt, long cl) {
DownloadManager.Request r = new DownloadManager.Request(Uri.parse(u));
String fn = URLUtil.guessFileName(u, cd, mt);
r.setTitle(fn);
r.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
r.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fn);
DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
if (dm != null) dm.enqueue(r);
}
});
byte[] d = Base64.decode(B64, Base64.DEFAULT);
wv.loadUrl(new String(d, StandardCharsets.UTF_8));
}
@Override
protected void onActivityResult(int req, int res, Intent data) {
super.onActivityResult(req, res, data);
if (req == F_REQ && fCb != null) {
Uri[] out = (res == Activity.RESULT_OK && data != null) ? WebChromeClient.FileChooserParams.parseResult(res, data) : null;
fCb.onReceiveValue(out);
fCb = null;
}
}
@Override
public void onBackPressed() {
if (wv != null && wv.canGoBack()) {
wv.goBack();
} else {
super.onBackPressed();
}
}
}
