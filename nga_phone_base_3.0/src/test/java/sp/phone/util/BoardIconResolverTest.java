package sp.phone.util;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class BoardIconResolverTest {

    @Test
    public void collectionIconTakesPriorityOverParentForum() {
        BoardIconResolver.IconIndex index = BoardIconResolver.createIndex(
                " 428,?476",
                " 34032251,?816",
                "http://img4.nga.cn/proxy/cache_attach/ficon/",
                "u.png",
                "http://img4.nga.cn/proxy/cache_attach/ficon/",
                "v.png");

        assertEquals(
                "https://img4.nga.cn/proxy/cache_attach/ficon/34032251v.png?816",
                BoardIconResolver.resolveOfficialIconUrl(428, 34032251, index));
    }

    @Test
    public void collectionWithoutIconFallsBackToParentForum() {
        BoardIconResolver.IconIndex index = BoardIconResolver.createIndex(
                " -7,?776",
                " 34032251,?816",
                null,
                null,
                null,
                null);

        assertEquals(
                "https://img4.nga.cn/proxy/cache_attach/ficon/-7u.png?776",
                BoardIconResolver.resolveOfficialIconUrl(-7, 39827852, index));
    }

    @Test
    public void missingMetadataUsesOfficialDefaultIcon() {
        BoardIconResolver.IconIndex index = BoardIconResolver.createIndex(
                " -7,?776", "", null, null, null, null);

        assertEquals(
                BoardIconResolver.DEFAULT_ICON_URL,
                BoardIconResolver.resolveOfficialIconUrl(-522474, 0, index));
    }

    @Test
    public void resourceNameSupportsPositiveAndNegativeFids() {
        assertEquals("p7", BoardIconResolver.localResourceName(7));
        assertEquals("p_447601", BoardIconResolver.localResourceName(-447601));
    }
}
