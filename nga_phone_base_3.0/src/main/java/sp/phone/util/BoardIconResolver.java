package sp.phone.util;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Resolves the board icon URLs published by NGA's category API.
 *
 * <p>The API publishes separate icon indexes for forums ({@code fid}) and
 * collections ({@code stid}). A collection without its own icon must fall
 * back to the icon of its parent forum.</p>
 */
public final class BoardIconResolver {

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
                                        @Nullable String forumLargePrefix,
                                        @Nullable String forumLargeSuffix,
                                        @Nullable String collectionLargePrefix,
                                        @Nullable String collectionLargeSuffix,
                                        @Nullable String forumSmallPrefix,
                                        @Nullable String forumSmallSuffix,
                                        @Nullable String collectionSmallPrefix,
                                        @Nullable String collectionSmallSuffix) {
        return new IconIndex(
                parseIconVersions(forumIcons),
                parseIconVersions(collectionIcons),
                IconVariant.optional(forumLargePrefix, forumLargeSuffix),
                IconVariant.optional(collectionLargePrefix, collectionLargeSuffix),
                IconVariant.withDefaults(forumSmallPrefix, forumSmallSuffix,
                        DEFAULT_FORUM_PREFIX, DEFAULT_FORUM_SUFFIX),
                IconVariant.withDefaults(collectionSmallPrefix, collectionSmallSuffix,
                        DEFAULT_COLLECTION_PREFIX, DEFAULT_COLLECTION_SUFFIX));
    }

    public static IconUrls resolveOfficialIconUrls(int fid, int stid,
                                                   @Nullable IconIndex index) {
        if (index == null) {
            return IconUrls.empty();
        }

        String stidKey = stid == 0 ? null : String.valueOf(stid);
        String fidKey = fid == 0 ? null : String.valueOf(fid);
        return new IconUrls(
                resolve(index.collectionVersions, index.collectionLarge, stidKey),
                resolve(index.forumVersions, index.forumLarge, fidKey),
                resolve(index.collectionVersions, index.collectionSmall, stidKey),
                resolve(index.forumVersions, index.forumSmall, fidKey));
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

    @Nullable
    private static String resolve(Map<String, String> versions, IconVariant variant,
                                  @Nullable String id) {
        if (id == null || !variant.available || !versions.containsKey(id)) {
            return null;
        }
        return buildUrl(variant.prefix, id, variant.suffix, versions.get(id));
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

    public static final class IconUrls {
        @Nullable
        private final String largeCollectionUrl;
        @Nullable
        private final String largeForumUrl;
        @Nullable
        private final String smallCollectionUrl;
        @Nullable
        private final String smallForumUrl;

        public IconUrls(@Nullable String largeCollectionUrl,
                        @Nullable String largeForumUrl,
                        @Nullable String smallCollectionUrl,
                        @Nullable String smallForumUrl) {
            this.largeCollectionUrl = largeCollectionUrl;
            this.largeForumUrl = largeForumUrl;
            this.smallCollectionUrl = smallCollectionUrl;
            this.smallForumUrl = smallForumUrl;
        }

        public static IconUrls empty() {
            return new IconUrls(null, null, null, null);
        }

        @Nullable
        public String getLargeCollectionUrl() {
            return largeCollectionUrl;
        }

        @Nullable
        public String getLargeForumUrl() {
            return largeForumUrl;
        }

        @Nullable
        public String getSmallCollectionUrl() {
            return smallCollectionUrl;
        }

        @Nullable
        public String getSmallForumUrl() {
            return smallForumUrl;
        }

        public List<String> asList() {
            List<String> urls = new ArrayList<>(4);
            addIfPresent(urls, largeCollectionUrl);
            addIfPresent(urls, largeForumUrl);
            addIfPresent(urls, smallCollectionUrl);
            addIfPresent(urls, smallForumUrl);
            return Collections.unmodifiableList(urls);
        }

        private static void addIfPresent(List<String> urls, @Nullable String url) {
            if (url != null && !url.trim().isEmpty()) {
                urls.add(url);
            }
        }
    }

    public static final class IconIndex {
        private final Map<String, String> forumVersions;
        private final Map<String, String> collectionVersions;
        private final IconVariant forumLarge;
        private final IconVariant collectionLarge;
        private final IconVariant forumSmall;
        private final IconVariant collectionSmall;

        private IconIndex(Map<String, String> forumVersions,
                          Map<String, String> collectionVersions,
                          IconVariant forumLarge,
                          IconVariant collectionLarge,
                          IconVariant forumSmall,
                          IconVariant collectionSmall) {
            this.forumVersions = forumVersions;
            this.collectionVersions = collectionVersions;
            this.forumLarge = forumLarge;
            this.collectionLarge = collectionLarge;
            this.forumSmall = forumSmall;
            this.collectionSmall = collectionSmall;
        }
    }

    private static final class IconVariant {
        private final boolean available;
        private final String prefix;
        private final String suffix;

        private IconVariant(boolean available, String prefix, String suffix) {
            this.available = available;
            this.prefix = prefix;
            this.suffix = suffix;
        }

        private static IconVariant optional(@Nullable String prefix, @Nullable String suffix) {
            if (prefix == null || prefix.trim().isEmpty()
                    || suffix == null || suffix.trim().isEmpty()) {
                return new IconVariant(false, "", "");
            }
            return new IconVariant(true, normalizePrefix(prefix, ""), suffix.trim());
        }

        private static IconVariant withDefaults(@Nullable String prefix, @Nullable String suffix,
                                                String defaultPrefix, String defaultSuffix) {
            return new IconVariant(
                    true,
                    normalizePrefix(prefix, defaultPrefix),
                    normalizeSuffix(suffix, defaultSuffix));
        }
    }
}
