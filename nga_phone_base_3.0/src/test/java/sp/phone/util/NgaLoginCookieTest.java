package sp.phone.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class NgaLoginCookieTest {

    @Test
    public void acceptsModernMinimumSessionWithoutUserNameCookie() {
        NgaLoginCookie.Session session = NgaLoginCookie.parse(
                "other=value; ngaPassportUid=123; ngaPassportCid=token");

        assertEquals("123", session.getUid());
        assertEquals("token", session.getCid());
        assertEquals("UID:123", session.getUserName());
    }

    @Test
    public void preservesEqualsCharactersInsideCookieValue() {
        NgaLoginCookie.Session session = NgaLoginCookie.parse(
                "ngaPassportUid=123; ngaPassportCid=token=with=equals");

        assertEquals("token=with=equals", session.getCid());
    }

    @Test
    public void decodesOptionalLegacyUserName() throws Exception {
        NgaLoginCookie.Session session = NgaLoginCookie.parse(
                "ngaPassportUid=123; ngaPassportCid=token; "
                        + "ngaPassportUrlencodedUname=%25D6%25D0%25CE%25C4");

        assertEquals("中文", session.getUserName());
    }

    @Test
    public void rejectsSessionMissingEitherCredential() {
        assertNull(NgaLoginCookie.parse("ngaPassportUid=123"));
        assertNull(NgaLoginCookie.parse("ngaPassportCid=token"));
    }

    @Test
    public void doesNotAcceptCookieNamesBySubstring() {
        assertNull(NgaLoginCookie.parse(
                "fake_ngaPassportUid=123; fake_ngaPassportCid=token"));
    }
}
