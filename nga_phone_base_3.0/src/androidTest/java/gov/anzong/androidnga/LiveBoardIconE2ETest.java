package gov.anzong.androidnga;

import static org.junit.Assert.assertTrue;

import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Assume;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.concurrent.atomic.AtomicBoolean;

import gov.anzong.androidnga.activity.ForumListActivity;

/** Optional live smoke test for NGA's category and board-icon metadata. */
@RunWith(AndroidJUnit4.class)
public class LiveBoardIconE2ETest {

    @Test
    public void collectionAndDefaultIconsRenderFromOfficialMetadata() {
        Bundle arguments = InstrumentationRegistry.getArguments();
        Assume.assumeTrue("liveE2e=true is required",
                "true".equals(arguments.getString("liveE2e")));

        try (ActivityScenario<ForumListActivity> scenario =
                     ActivityScenario.launch(ForumListActivity.class)) {
            assertTrue("official board list did not load",
                    waitForItemCount(scenario, 100, 30_000));
            assertTrue("stid without a dedicated icon did not use a high-resolution parent icon",
                    filterAndWaitForHighResolutionIcon(scenario, "考研讨论", 15_000));
            assertTrue("board without metadata did not use the high-resolution default icon",
                    filterAndWaitForHighResolutionIcon(scenario, "运动与奥运", 15_000));
        }
    }

    private boolean waitForItemCount(ActivityScenario<ForumListActivity> scenario,
                                     int minimum, long timeoutMillis) {
        long deadline = SystemClock.uptimeMillis() + timeoutMillis;
        while (SystemClock.uptimeMillis() < deadline) {
            AtomicBoolean ready = new AtomicBoolean(false);
            scenario.onActivity(activity -> {
                RecyclerView list = activity.findViewById(R.id.list);
                ready.set(list.getAdapter() != null
                        && list.getAdapter().getItemCount() >= minimum);
            });
            if (ready.get()) {
                return true;
            }
            SystemClock.sleep(200);
        }
        return false;
    }

    private boolean filterAndWaitForHighResolutionIcon(
            ActivityScenario<ForumListActivity> scenario,
            String boardName,
            long timeoutMillis) {
        scenario.onActivity(activity -> {
            EditText filter = activity.findViewById(R.id.filer_text);
            filter.setText(boardName);
        });

        long deadline = SystemClock.uptimeMillis() + timeoutMillis;
        while (SystemClock.uptimeMillis() < deadline) {
            AtomicBoolean loaded = new AtomicBoolean(false);
            scenario.onActivity(activity -> {
                RecyclerView list = activity.findViewById(R.id.list);
                if (list.getAdapter() == null || list.getAdapter().getItemCount() != 1
                        || list.getChildCount() == 0) {
                    return;
                }
                View row = list.getChildAt(0);
                ImageView icon = row.findViewById(R.id.icon_board_img);
                loaded.set(isHighResolutionIcon(icon.getDrawable()));
            });
            if (loaded.get()) {
                return true;
            }
            SystemClock.sleep(200);
        }
        return false;
    }

    private boolean isHighResolutionIcon(Drawable drawable) {
        if (!(drawable instanceof BitmapDrawable)) {
            return false;
        }
        Bitmap bitmap = ((BitmapDrawable) drawable).getBitmap();
        return bitmap != null && bitmap.getWidth() >= 180 && bitmap.getHeight() >= 180;
    }
}
