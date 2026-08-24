package sp.phone.util;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import com.bumptech.glide.RequestBuilder;

import java.util.ArrayList;
import java.util.List;

import gov.anzong.androidnga.R;
import gov.anzong.androidnga.util.GlideApp;
import gov.anzong.androidnga.util.GlideRequests;
import sp.phone.common.ApiConstants;

/** Loads bundled board icons at their original resolution before trying NGA URLs. */
public final class BoardIconLoader {

    private BoardIconLoader() {
    }

    public static void load(Context context, ImageView target, int fid, int stid) {
        BoardIconResolver.IconUrls urls = new BoardIconResolver.IconUrls(
                stid == 0 ? null : String.format(ApiConstants.URL_BOARD_ICON, stid),
                fid == 0 ? null : String.format(ApiConstants.URL_BOARD_ICON, fid),
                stid == 0 ? null : BoardIconResolver.collectionIconUrl(stid),
                fid == 0 ? null : BoardIconResolver.forumIconUrl(fid));
        load(context, target, fid, urls);
    }

    public static void load(Context context, ImageView target, int fid, int stid,
                            @Nullable BoardIconResolver.IconUrls officialUrls) {
        load(context, target, fid, officialUrls);
    }

    private static void load(Context context, ImageView target, int fid,
                             @Nullable BoardIconResolver.IconUrls officialUrls) {
        int localResource = localResource(context, fid);
        if (localResource != 0) {
            target.setImageResource(localResource);
            return;
        }

        GlideRequests requests = GlideApp.with(context);
        List<Object> models = fallbackModels(officialUrls);
        RequestBuilder<Drawable> request = requests.load(models.get(models.size() - 1));
        for (int i = models.size() - 2; i >= 0; i--) {
            request = requests.load(models.get(i)).error(request);
        }

        request.placeholder(R.drawable.default_board_icon)
                .fallback(R.drawable.default_board_icon)
                .dontAnimate()
                .into(target);
    }

    static List<Object> fallbackModels(
            @Nullable BoardIconResolver.IconUrls officialUrls) {
        List<Object> models = new ArrayList<>(5);
        if (officialUrls != null) {
            models.addAll(officialUrls.asList());
        }
        models.add(R.drawable.default_board_icon);
        return models;
    }

    private static int localResource(Context context, int fid) {
        if (fid == 0) {
            return 0;
        }
        return context.getResources().getIdentifier(
                BoardIconResolver.localResourceName(fid),
                "drawable",
                context.getPackageName());
    }
}
