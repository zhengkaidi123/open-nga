package sp.phone.util;

import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.assertEquals;

public class BoardIconResolverTest {

    @Test
    public void officialUrlsKeepLargeBeforeSmallAndCollectionBeforeParentForum() {
        BoardIconResolver.IconIndex index = BoardIconResolver.createIndex(
                " 428,?476",
                " 34032251,?816",
                "http://img4.nga.cn/ngabbs/nga_classic/f/app/",
                ".png",
                "http://img4.nga.cn/ngabbs/nga_classic/f/app/",
                ".png",
                "http://img4.nga.cn/proxy/cache_attach/ficon/",
                "u.png",
                "http://img4.nga.cn/proxy/cache_attach/ficon/",
                "v.png");

        assertEquals(
                Arrays.asList(
                        "https://img4.nga.cn/ngabbs/nga_classic/f/app/34032251.png?816",
                        "https://img4.nga.cn/ngabbs/nga_classic/f/app/428.png?476",
                        "https://img4.nga.cn/proxy/cache_attach/ficon/34032251v.png?816",
                        "https://img4.nga.cn/proxy/cache_attach/ficon/428u.png?476"),
                BoardIconResolver.resolveOfficialIconUrls(428, 34032251, index).asList());
    }

    @Test
    public void collectionWithoutIconFallsBackToParentForumInEachSize() {
        BoardIconResolver.IconIndex index = BoardIconResolver.createIndex(
                " -7,?776",
                " 34032251,?816",
                "https://img4.nga.cn/large/",
                ".png",
                "https://img4.nga.cn/large/",
                ".png",
                null,
                null,
                null,
                null);

        assertEquals(
                Arrays.asList(
                        "https://img4.nga.cn/large/-7.png?776",
                        "https://img4.nga.cn/proxy/cache_attach/ficon/-7u.png?776"),
                BoardIconResolver.resolveOfficialIconUrls(-7, 39827852, index).asList());
    }

    @Test
    public void missingMetadataLeavesRemoteCandidatesEmpty() {
        BoardIconResolver.IconIndex index = BoardIconResolver.createIndex(
                " -7,?776", "",
                null, null, null, null,
                null, null, null, null);

        assertEquals(Arrays.asList(),
                BoardIconResolver.resolveOfficialIconUrls(-522474, 0, index).asList());
    }

    @Test
    public void resourceNameSupportsPositiveAndNegativeFids() {
        assertEquals("p7", BoardIconResolver.localResourceName(7));
        assertEquals("p_447601", BoardIconResolver.localResourceName(-447601));
    }
}
