package gov.anzong.androidnga.debug;

import android.app.Activity;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import java.util.ArrayList;

import gov.anzong.androidnga.R;
import sp.phone.view.webview.LocalWebView;

/** Debug-only host used by instrumentation to exercise the production WebView client. */
public class HarnessWebViewActivity extends Activity {

    public static final String EXTRA_HTML = "html";
    public static final String EXTRA_IMAGE_URLS = "image_urls";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LocalWebView webView = new LocalWebView(this);
        webView.setId(R.id.harness_webview);
        webView.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        ArrayList<String> imageUrls = getIntent().getStringArrayListExtra(EXTRA_IMAGE_URLS);
        webView.getWebViewClientEx().setImgUrls(imageUrls);
        setContentView(webView);
        webView.loadDataWithBaseURL(
                null,
                getIntent().getStringExtra(EXTRA_HTML),
                "text/html",
                "utf-8",
                null);
    }
}
