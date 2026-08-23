package gov.anzong.androidnga;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Intent;
import android.os.SystemClock;
import android.webkit.WebView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;

import com.alibaba.fastjson.JSONObject;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import gov.anzong.androidnga.debug.HarnessWebViewActivity;
import gov.anzong.androidnga.gallery.ImageZoomActivity;
import sp.phone.http.bean.ThreadData;
import sp.phone.http.bean.ThreadRowInfo;
import sp.phone.mvp.model.convert.ArticleConvertFactory;

@RunWith(AndroidJUnit4.class)
public class ImageHostWebViewE2ETest {

    @Test
    public void pageScopedImageLoadsAndOpensGallery() throws Exception {
        try (PngServer server = new PngServer()) {
            ThreadData threadData = ArticleConvertFactory.getArticleInfo(threadPageFixture(server.host()));
            assertNotNull("THREAD.PAGE fixture did not parse", threadData);
            assertTrue("THREAD.PAGE fixture did not contain a row", !threadData.getRowList().isEmpty());
            ThreadRowInfo row = threadData.getRowList().get(0);
            ArrayList<String> imageUrls = new ArrayList<>(row.getImageUrls());
            String html = row.getFormattedHtmlData();
            assertTrue("page-scoped host was not propagated through ArticleConvertFactory",
                    imageUrls.contains(server.host() + "/attachments/regression.png"));

            Intent intent = new Intent(
                    InstrumentationRegistry.getInstrumentation().getTargetContext(),
                    HarnessWebViewActivity.class);
            intent.putExtra(HarnessWebViewActivity.EXTRA_HTML, html);
            intent.putStringArrayListExtra(HarnessWebViewActivity.EXTRA_IMAGE_URLS, imageUrls);

            try (ActivityScenario<HarnessWebViewActivity> scenario = ActivityScenario.launch(intent)) {
                AtomicReference<WebView> webViewRef = new AtomicReference<>();
                scenario.onActivity(activity ->
                        webViewRef.set(activity.findViewById(R.id.harness_webview)));
                WebView webView = webViewRef.get();
                assertNotNull(webView);

                assertTrue("fixture page did not finish loading", waitForPageReady(webView, 15_000));
                assertTrue("fixture image did not load", waitForLoadedAttachmentImage(webView, 10_000));
                evaluate(webView, "document.images[0].parentElement.click();");
                assertTrue("image click did not open gallery", waitForResumedActivity(
                        ImageZoomActivity.class, 10_000));
            }
        }
    }

    private static String threadPageFixture(String attachmentHost) {
        JSONObject row = new JSONObject();
        row.put("tid", 47423852);
        row.put("pid", 1);
        row.put("content", "[img]./regression.png[/img]");

        JSONObject rows = new JSONObject();
        rows.put("0", row);
        JSONObject global = new JSONObject();
        global.put("_ATTACH_BASE_VIEW", attachmentHost);
        JSONObject data = new JSONObject();
        data.put("__ROWS", 1);
        data.put("__R__ROWS", 1);
        data.put("__R", rows);
        data.put("__T", new JSONObject());
        data.put("__U", new JSONObject());
        data.put("__GLOBAL", global);
        JSONObject root = new JSONObject();
        root.put("data", data);
        return root.toJSONString();
    }

    private static boolean waitForPageReady(WebView webView, long timeoutMillis) {
        long deadline = SystemClock.uptimeMillis() + timeoutMillis;
        while (SystemClock.uptimeMillis() < deadline) {
            AtomicReference<Boolean> ready = new AtomicReference<>(false);
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() ->
                    ready.set(webView.getProgress() == 100 && webView.getUrl() != null));
            if (ready.get()) {
                return true;
            }
            SystemClock.sleep(100);
        }
        return false;
    }

    private static boolean waitForLoadedAttachmentImage(WebView webView, long timeoutMillis)
            throws InterruptedException {
        long deadline = SystemClock.uptimeMillis() + timeoutMillis;
        while (SystemClock.uptimeMillis() < deadline) {
            String value = evaluate(webView,
                    "(function(){var i=document.images[0];return !!i&&i.complete&&i.naturalWidth>0;})()");
            if ("true".equals(value)) {
                return true;
            }
            SystemClock.sleep(100);
        }
        return false;
    }

    private static String evaluate(WebView webView, String script)
            throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<String> value = new AtomicReference<>();
        webView.post(() ->
                webView.evaluateJavascript(script, response -> {
                    value.set(response);
                    latch.countDown();
                }));
        if (!latch.await(5, TimeUnit.SECONDS)) {
            throw new AssertionError("WebView JavaScript timed out");
        }
        return value.get();
    }

    private static boolean waitForResumedActivity(Class<? extends Activity> type, long timeoutMillis) {
        long deadline = SystemClock.uptimeMillis() + timeoutMillis;
        while (SystemClock.uptimeMillis() < deadline) {
            AtomicReference<Boolean> found = new AtomicReference<>(false);
            InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
                Collection<Activity> resumed = ActivityLifecycleMonitorRegistry.getInstance()
                        .getActivitiesInStage(Stage.RESUMED);
                for (Activity activity : resumed) {
                    if (type.isInstance(activity)) {
                        found.set(true);
                    }
                }
            });
            if (found.get()) {
                return true;
            }
            SystemClock.sleep(100);
        }
        return false;
    }

    private static final class PngServer implements AutoCloseable {

        private static final byte[] PNG = Base64.getDecoder().decode(
                "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII=");

        private final ServerSocket serverSocket;
        private final Thread thread;
        private volatile boolean running = true;

        private PngServer() throws IOException {
            serverSocket = new ServerSocket(0);
            thread = new Thread(this::serve, "opennga-image-fixture");
            thread.start();
        }

        private String host() {
            return "http://127.0.0.1:" + serverSocket.getLocalPort();
        }

        private void serve() {
            while (running) {
                try (Socket socket = serverSocket.accept();
                     BufferedInputStream input = new BufferedInputStream(socket.getInputStream());
                     BufferedOutputStream output = new BufferedOutputStream(socket.getOutputStream())) {
                    while (input.read() != -1 && input.available() > 0) {
                        // Consume the small HTTP request.
                    }
                    String headers = "HTTP/1.1 200 OK\r\n"
                            + "Content-Type: image/png\r\n"
                            + "Content-Length: " + PNG.length + "\r\n"
                            + "Connection: close\r\n\r\n";
                    output.write(headers.getBytes(StandardCharsets.US_ASCII));
                    output.write(PNG);
                    output.flush();
                } catch (IOException ignored) {
                    if (running) {
                        throw new AssertionError(ignored);
                    }
                }
            }
        }

        @Override
        public void close() throws IOException {
            running = false;
            serverSocket.close();
            try {
                thread.join(2_000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}
