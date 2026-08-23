package gov.anzong.androidnga.common.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class NgaImageHostTest {

    @Test
    public void autoModeUsesPageScopedAttachmentHost() {
        assertEquals(
                "https://img.nga.cn/attachments",
                NgaImageHost.resolveAttachmentsPrefix(
                        NgaImageHost.MODE_AUTO, "img.nga.cn"));
        assertEquals(
                "http://page.example/attachments",
                NgaImageHost.resolveAttachmentsPrefix(
                        NgaImageHost.MODE_AUTO, "http://page.example/attachments/"));
    }

    @Test
    public void invalidPageHostFallsBackWithoutLeakingPlaceholder() {
        String[] invalid = {
                null,
                "",
                "null",
                "undefined/attachments",
                "ftp://img.nga.cn",
                "https://user@img.nga.cn",
                "https://.",
                "https://-bad.example",
                "https://a..b",
                "https://img.nga.cn:99999",
                "https://img.nga.cn/not-attachments",
                "https://img.nga.cn/attachments?token=secret"
        };
        for (String value : invalid) {
            assertEquals(
                    NgaImageHost.DEFAULT_ATTACHMENTS_PREFIX,
                    NgaImageHost.resolveAttachmentsPrefix(NgaImageHost.MODE_AUTO, value));
        }
    }

    @Test
    public void manualModeIgnoresPageHost() {
        assertEquals(
                NgaImageHost.DEFAULT_ATTACHMENTS_PREFIX,
                NgaImageHost.resolveAttachmentsPrefix(
                        NgaImageHost.MODE_DEFAULT, "page.example"));
        assertEquals(
                "http://img9.nga.cn/attachments",
                NgaImageHost.resolveAttachmentsPrefix(
                        NgaImageHost.MODE_IMG9, "page.example"));
    }

    @Test
    public void legacyMigrationKeepsResourcePathFamiliesSeparate() {
        String source = "[img]http://img6.nga.178.com/attachments/mon_a.jpg[/img] "
                + "https://img4.nga.178.com/ngabbs/post/smile/ac15.png";
        String expected = "[img]https://page.example/attachments/mon_a.jpg[/img] "
                + "https://img4.nga.cn/ngabbs/post/smile/ac15.png";
        assertEquals(
                expected,
                NgaImageHost.normalizeLegacyHosts(
                        source, "https://page.example/attachments"));
    }
}
