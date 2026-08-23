package sp.phone.util;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.widget.ImageView;

import androidx.annotation.Nullable;

import com.bumptech.glide.RequestBuilder;

import gov.anzong.androidnga.R;
import gov.anzong.androidnga.util.GlideApp;
import gov.anzong.androidnga.util.GlideRequests;
import sp.phone.common.ApiConstants;

/** Centralized Glide request and fallback chain for NGA board icons. */
public final class BoardIconLoader {

    private BoardIconLoader() {
    }

    public static void load(Context context, ImageView target, int fid, int stid) {
        load(context, target, fid, stid, null);
    }

    public static void load(Context context, ImageView target, int fid, int stid,
                            @Nullable String officialUrl) {
        GlideRequests requests = GlideApp.with(context);
        RequestBuilder<Drawable> request = requests
                .load(BoardIconResolver.DEFAULT_ICON_URL)
                .error(R.drawable.default_board_icon);

        int localResource = localResource(context, fid);
        if (localResource != 0) {
            request = requests.load(localResource).error(request);
        }

        if (fid != 0) {
            RequestBuilder<Drawable> legacyRequest = requests
                    .load(String.format(ApiConstants.URL_BOARD_ICON, fid))
                    .error(request);
            request = requests.load(BoardIconResolver.forumIconUrl(fid)).error(legacyRequest);
        }

        if (stid != 0) {
            request = requests.load(BoardIconResolver.collectionIconUrl(stid)).error(request);
        }

        if (officialUrl != null && !officialUrl.trim().isEmpty()) {
            request = requests.load(officialUrl).error(request);
        }

        request.placeholder(R.drawable.default_board_icon)
                .fallback(R.drawable.default_board_icon)
                .dontAnimate()
                .into(target);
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
