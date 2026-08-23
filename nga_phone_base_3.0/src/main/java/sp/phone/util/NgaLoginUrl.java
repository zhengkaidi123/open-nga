package sp.phone.util;

/** NGA 登录页面地址。账号凭据只提交到官方主域。 */
public final class NgaLoginUrl {

    public static final String OFFICIAL_BASE_URL = "https://bbs.nga.cn";
    public static final String LOGIN_URL =
            OFFICIAL_BASE_URL + "/nuke.php?__lib=login&__act=account&login";

    private NgaLoginUrl() {
    }
}
