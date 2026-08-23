package sp.phone.util;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;

/** Parses the minimum NGA session carried by the login WebView. */
public final class NgaLoginCookie {

    private static final String UID = "ngaPassportUid";
    private static final String CID = "ngaPassportCid";
    private static final String USER_NAME = "ngaPassportUrlencodedUname";

    private NgaLoginCookie() {
    }

    public static Session parse(String cookies) {
        if (isEmpty(cookies)) {
            return null;
        }

        String uid = null;
        String cid = null;
        String userName = null;
        for (String item : cookies.split(";")) {
            String cookie = item.trim();
            int separator = cookie.indexOf('=');
            if (separator <= 0) {
                continue;
            }
            String name = cookie.substring(0, separator);
            String value = cookie.substring(separator + 1);
            if (UID.equals(name)) {
                uid = value;
            } else if (CID.equals(name)) {
                cid = value;
            } else if (USER_NAME.equals(name)) {
                userName = decodeUserName(value);
            }
        }

        if (isEmpty(uid) || isEmpty(cid)) {
            return null;
        }
        if (isEmpty(userName)) {
            userName = "UID:" + uid;
        }
        return new Session(uid, cid, userName);
    }

    private static String decodeUserName(String value) {
        try {
            // NGA historically encodes this cookie twice using GBK.
            return URLDecoder.decode(URLDecoder.decode(value, "gbk"), "gbk");
        } catch (UnsupportedEncodingException | IllegalArgumentException ignored) {
            return value;
        }
    }

    private static boolean isEmpty(String value) {
        return value == null || value.isEmpty();
    }

    public static final class Session {

        private final String uid;
        private final String cid;
        private final String userName;

        private Session(String uid, String cid, String userName) {
            this.uid = uid;
            this.cid = cid;
            this.userName = userName;
        }

        public String getUid() {
            return uid;
        }

        public String getCid() {
            return cid;
        }

        public String getUserName() {
            return userName;
        }
    }
}
