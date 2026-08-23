package sp.phone.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.junit.Test;

import java.net.URI;

public class NgaLoginUrlTest {

    @Test
    public void loginUsesOfficialHttpsHost() throws Exception {
        URI uri = new URI(NgaLoginUrl.LOGIN_URL);

        assertEquals("https", uri.getScheme());
        assertEquals("bbs.nga.cn", uri.getHost());
        assertEquals("/nuke.php", uri.getPath());
        assertFalse(NgaLoginUrl.LOGIN_URL.contains("ngabbs.com"));
    }
}
