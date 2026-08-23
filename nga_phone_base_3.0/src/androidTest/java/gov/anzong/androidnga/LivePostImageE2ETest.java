package gov.anzong.androidnga;

import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry;
import androidx.test.runner.lifecycle.Stage;

import org.junit.Assume;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import gov.anzong.androidnga.activity.ArticleListActivity;
import gov.anzong.androidnga.gallery.ImageZoomActivity;

/** Optional read-only smoke test for the user-supplied regression thread. */
@RunWith(AndroidJUnit4.class)
public class LivePostImageE2ETest {

    private static final Uri REGRESSION_POST =
            Uri.parse("https://bbs.nga.cn/read.php?tid=47423852");

    @Test
    public void regressionPostOpensWithLoadedImage() throws Exception {
        Bundle arguments = InstrumentationRegistry.getArguments();
        Assume.assumeTrue("liveE2e=true is required",
                "true".equals(arguments.getString("liveE2e")));

        Intent intent = new Intent(
                Intent.ACTION_VIEW,
                REGRESSION_POST,
                InstrumentationRegistry.getInstrumentation().getTargetContext(),
                ArticleListActivity.class);

        try (ActivityScenario<ArticleListActivity> scenario = ActivityScenario.launch(intent)) {
            AtomicReference<ArticleListActivity> activityRef = new AtomicReference<>();
            scenario.onActivity(activityRef::set);
            assertTrue(
                    "tid=47423852 did not render a loaded attachment image; check NGA login/permission",
                    waitForAttachmentImage(activityRef.get(), 30_000));
            assertTrue("loaded attachment could not be clicked", clickFirstAttachment(activityRef.get()));
            assertTrue("image click did not open gallery",
                    waitForResumedActivity(ImageZoomActivity.class, 10_000));
        }
    }

    private static boolean waitForAttachmentImage(Activity activity, long timeoutMillis)
            throws InterruptedException {
        long deadline = SystemClock.uptimeMillis() + timeoutMillis;
        while (SystemClock.uptimeMillis() < deadline) {
            for (WebView webView : webViews(activity)) {
                String loaded = evaluate(webView,
                        "(function(){var a=[].slice.call(document.images).find(function(i){"
                                + "return i.src.indexOf('/attachments/')>=0;});"
                                + "return !!a&&a.complete&&a.naturalWidth>0;})()");
                if ("true".equals(loaded)) {
                    return true;
                }
            }
            SystemClock.sleep(200);
        }
        return false;
    }

    private static boolean clickFirstAttachment(Activity activity) throws InterruptedException {
        for (WebView webView : webViews(activity)) {
            String clicked = evaluate(webView,
                    "(function(){var a=[].slice.call(document.images).find(function(i){"
                            + "return i.src.indexOf('/attachments/')>=0&&i.naturalWidth>0;});"
                            + "if(!a)return false;(a.parentElement||a).click();return true;})()");
            if ("true".equals(clicked)) {
                return true;
            }
        }
        return false;
    }

    private static List<WebView> webViews(Activity activity) {
        List<WebView> result = new ArrayList<>();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() ->
                collectWebViews(activity.getWindow().getDecorView(), result));
        return result;
    }

    private static void collectWebViews(View view, List<WebView> output) {
        if (view instanceof WebView) {
            output.add((WebView) view);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collectWebViews(group.getChildAt(i), output);
            }
        }
    }

    private static String evaluate(WebView webView, String script) throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<String> value = new AtomicReference<>();
        webView.post(() ->
                webView.evaluateJavascript(script, response -> {
                    value.set(response);
                    latch.countDown();
                }));
        return latch.await(2, TimeUnit.SECONDS) ? value.get() : null;
    }

    private static boolean waitForResumedActivity(Class<? extends Activity> type, long timeoutMillis) {
        long deadline = SystemClock.uptimeMillis() + timeoutMillis;
        while (SystemClock.uptimeMillis() < deadline) {
            AtomicBoolean found = new AtomicBoolean(false);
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
}
