package sp.phone.util;

import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Resolves the board icon URLs published by NGA's category API.
 *
 * <p>The API publishes separate icon indexes for forums ({@code fid}) and
 * collections ({@code stid}). A collection without its own icon must fall
 * back to the icon of its parent forum.</p>
 */
public final class BoardIconResolver {

    public static final String DEFAULT_ICON_URL =
            "https://img4.nga.cn/ngabbs/nga_classic/f/00.png";

    private static final String DEFAULT_FORUM_PREFIX =
            "https://img4.nga.cn/proxy/cache_attach/ficon/";
    private static final String DEFAULT_FORUM_SUFFIX = "u.png";
    private static final String DEFAULT_COLLECTION_PREFIX =
            "https://img4.nga.cn/proxy/cache_attach/ficon/";
    private static final String DEFAULT_COLLECTION_SUFFIX = "v.png";

    private BoardIconResolver() {
    }

    public static IconIndex createIndex(@Nullable String forumIcons,
                                        @Nullable String collectionIcons,
                                        @Nullable String forumPrefix,
                                        @Nullable String forumSuffix,
                                        @Nullable String collectionPrefix,
                                        @Nullable String collectionSuffix) {
        return new IconIndex(
                parseIconVersions(forumIcons),
                parseIconVersions(collectionIcons),
                normalizePrefix(forumPrefix, DEFAULT_FORUM_PREFIX),
                normalizeSuffix(forumSuffix, DEFAULT_FORUM_SUFFIX),
                normalizePrefix(collectionPrefix, DEFAULT_COLLECTION_PREFIX),
                normalizeSuffix(collectionSuffix, DEFAULT_COLLECTION_SUFFIX));
    }

    public static String resolveOfficialIconUrl(int fid, int stid, @Nullable IconIndex index) {
        if (index == null) {
            return DEFAULT_ICON_URL;
        }

        String stidKey = String.valueOf(stid);
        if (stid != 0 && index.collectionVersions.containsKey(stidKey)) {
            return buildUrl(index.collectionPrefix, stidKey, index.collectionSuffix,
                    index.collectionVersions.get(stidKey));
        }

        String fidKey = String.valueOf(fid);
        if (fid != 0 && index.forumVersions.containsKey(fidKey)) {
            return buildUrl(index.forumPrefix, fidKey, index.forumSuffix,
                    index.forumVersions.get(fidKey));
        }

        return DEFAULT_ICON_URL;
    }

    public static String forumIconUrl(int fid) {
        return buildUrl(DEFAULT_FORUM_PREFIX, String.valueOf(fid), DEFAULT_FORUM_SUFFIX, null);
    }

    public static String collectionIconUrl(int stid) {
        return buildUrl(DEFAULT_COLLECTION_PREFIX, String.valueOf(stid),
                DEFAULT_COLLECTION_SUFFIX, null);
    }

    public static String localResourceName(int fid) {
        return fid > 0 ? "p" + fid : "p_" + Math.abs(fid);
    }

    static Map<String, String> parseIconVersions(@Nullable String encoded) {
        if (encoded == null || encoded.trim().isEmpty()) {
            return Collections.emptyMap();
        }

        String[] tokens = encoded.split(",");
        Map<String, String> result = new LinkedHashMap<>();
        for (int i = 0; i < tokens.length; i++) {
            String id = tokens[i].trim();
            if (id.isEmpty() || id.startsWith("?")) {
                continue;
            }

            String version = null;
            if (i + 1 < tokens.length) {
                String candidate = tokens[i + 1].trim();
                if (candidate.startsWith("?")) {
                    version = candidate;
                    i++;
                }
            }
            result.put(id, version);
        }
        return Collections.unmodifiableMap(result);
    }

    private static String buildUrl(String prefix, String id, String suffix,
                                   @Nullable String version) {
        return prefix + id + suffix + (version == null ? "" : version);
    }

    private static String normalizePrefix(@Nullable String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim().replaceFirst("^http://", "https://");
    }

    private static String normalizeSuffix(@Nullable String value, String fallback) {
        return value == null || value.trim().isEmpty() ? fallback : value.trim();
    }

    public static final class IconIndex {
        private final Map<String, String> forumVersions;
        private final Map<String, String> collectionVersions;
        private final String forumPrefix;
        private final String forumSuffix;
        private final String collectionPrefix;
        private final String collectionSuffix;

        private IconIndex(Map<String, String> forumVersions,
                          Map<String, String> collectionVersions,
                          String forumPrefix,
                          String forumSuffix,
                          String collectionPrefix,
                          String collectionSuffix) {
            this.forumVersions = forumVersions;
            this.collectionVersions = collectionVersions;
            this.forumPrefix = forumPrefix;
            this.forumSuffix = forumSuffix;
            this.collectionPrefix = collectionPrefix;
            this.collectionSuffix = collectionSuffix;
        }
    }
}
