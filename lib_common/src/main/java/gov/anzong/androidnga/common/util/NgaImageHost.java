package gov.anzong.androidnga.common.util;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import gov.anzong.androidnga.base.util.PreferenceUtils;
import gov.anzong.androidnga.common.PreferenceKey;

/**
 * NGA 图片地址的单一解析入口。
 *
 * <p>附件资源位于 {@code /attachments/...}，表情和勋章等论坛资源位于
 * {@code /ngabbs/...}。两类资源不是同一个主机族，不能做无差别替换。
 */
public final class NgaImageHost {

    public static final int MODE_AUTO = 0;
    public static final int MODE_DEFAULT = 1;
    public static final int MODE_IMG9 = 2;

    public static final String DEFAULT_BASE_URL = "https://img.nga.cn";
    public static final String IMG9_BASE_URL = "http://img9.nga.cn";
    public static final String DEFAULT_ATTACHMENTS_PREFIX = DEFAULT_BASE_URL + "/attachments";

    private static final String ATTACHMENTS_PATH = "/attachments";
    private static final String LEGACY_HOST =
            "img(\\d*)\\.(?:nga\\.178\\.com|ngacn\\.cc|ngabbs\\.com)";
    private static final Pattern LEGACY_ATTACHMENT = Pattern.compile(
            "(?:https?:)?//" + LEGACY_HOST + "/attachments(?=/|[?#]|$)",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern LEGACY_OTHER = Pattern.compile(
            "(?:https?:)?//" + LEGACY_HOST,
            Pattern.CASE_INSENSITIVE);
    private static final Pattern VALID_DNS_LABEL = Pattern.compile(
            "[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?");

    private NgaImageHost() {
    }

    /** 当前设置在没有页面上下文时使用的附件主机。 */
    public static String attachmentBaseUrl() {
        String prefix = attachmentsPrefix();
        return prefix.substring(0, prefix.length() - ATTACHMENTS_PATH.length());
    }

    /** 当前设置在没有页面上下文时使用的完整附件前缀。 */
    public static String attachmentsPrefix() {
        return attachmentsPrefix(null);
    }

    /**
     * 解析当前页面的附件前缀。只有自动模式读取服务端的
     * {@code _ATTACH_BASE_VIEW}；手动模式始终以用户选择为准。
     */
    public static String attachmentsPrefix(String serverAttachmentBaseView) {
        return resolveAttachmentsPrefix(readMode(), serverAttachmentBaseView);
    }

    /** 不依赖 Android 的决策入口，供解析层和 JVM 契约测试复用。 */
    public static String resolveAttachmentsPrefix(int mode, String serverAttachmentBaseView) {
        switch (normalizeMode(mode)) {
            case MODE_DEFAULT:
                return DEFAULT_ATTACHMENTS_PREFIX;
            case MODE_IMG9:
                return IMG9_BASE_URL + ATTACHMENTS_PATH;
            case MODE_AUTO:
            default:
                String serverPrefix = sanitizeServerAttachmentBaseView(serverAttachmentBaseView);
                return serverPrefix == null ? DEFAULT_ATTACHMENTS_PREFIX : serverPrefix;
        }
    }

    private static int readMode() {
        try {
            return normalizeMode(Integer.parseInt(
                    PreferenceUtils.getData(PreferenceKey.KEY_NGA_IMAGE_DOMAIN, "0")));
        } catch (Throwable ignored) {
            // JVM 测试没有 Android Context，偏好也可能被外部导入破坏；都按自动模式处理。
            return MODE_AUTO;
        }
    }

    private static int normalizeMode(int mode) {
        return mode >= MODE_AUTO && mode <= MODE_IMG9 ? mode : MODE_AUTO;
    }

    /** 把服务端值规范为 {@code scheme://host/attachments}。 */
    static String sanitizeServerAttachmentBaseView(String raw) {
        if (raw == null) {
            return null;
        }
        String value = raw.trim();
        if (value.isEmpty() || value.indexOf('?') >= 0 || value.indexOf('#') >= 0) {
            return null;
        }

        String scheme = "https";
        if (value.startsWith("//")) {
            value = value.substring(2);
        } else {
            int schemeEnd = value.indexOf("://");
            if (schemeEnd >= 0) {
                String declared = value.substring(0, schemeEnd).toLowerCase(Locale.ROOT);
                if (!"http".equals(declared) && !"https".equals(declared)) {
                    return null;
                }
                scheme = declared;
                value = value.substring(schemeEnd + 3);
            }
        }

        URI uri;
        try {
            uri = new URI(scheme + "://" + value);
        } catch (URISyntaxException ignored) {
            return null;
        }

        String host = uri.getHost();
        int port = uri.getPort();
        String path = uri.getPath();
        if (host == null
                || isPlaceholderHost(host)
                || !isValidHost(host)
                || port > 65535
                || uri.getUserInfo() != null
                || uri.getQuery() != null
                || uri.getFragment() != null
                || (!path.isEmpty()
                && !"/".equals(path)
                && !ATTACHMENTS_PATH.equals(path)
                && !(ATTACHMENTS_PATH + "/").equals(path))) {
            return null;
        }
        return scheme + "://" + host + (port < 0 ? "" : ":" + port) + ATTACHMENTS_PATH;
    }

    private static boolean isPlaceholderHost(String host) {
        return "null".equalsIgnoreCase(host) || "undefined".equalsIgnoreCase(host);
    }

    private static boolean isValidHost(String host) {
        String[] labels = host.split("\\.", -1);
        for (String label : labels) {
            if (!VALID_DNS_LABEL.matcher(label).matches()) {
                return false;
            }
        }
        return true;
    }

    public static String normalizeLegacyHosts(String content) {
        return normalizeLegacyHosts(content, attachmentsPrefix());
    }

    /**
     * 旧附件地址迁移到当前页面附件前缀；其他旧图片地址保留 img 编号并迁移到 .nga.cn。
     */
    public static String normalizeLegacyHosts(String content, String attachmentsPrefix) {
        if (content == null || content.isEmpty()) {
            return content;
        }
        String safePrefix = sanitizeServerAttachmentBaseView(attachmentsPrefix);
        if (safePrefix == null) {
            safePrefix = DEFAULT_ATTACHMENTS_PREFIX;
        }
        String result = LEGACY_ATTACHMENT.matcher(content)
                .replaceAll(Matcher.quoteReplacement(safePrefix));
        return LEGACY_OTHER.matcher(result).replaceAll("https://img$1.nga.cn");
    }
}
