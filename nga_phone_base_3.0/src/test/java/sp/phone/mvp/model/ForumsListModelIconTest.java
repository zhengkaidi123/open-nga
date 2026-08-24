package sp.phone.mvp.model;

import com.alibaba.fastjson.JSON;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import sp.phone.util.BoardIconResolver;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class ForumsListModelIconTest {

    @Test
    public void officialCategoryFixtureResolvesAllFallbackLevels() throws Exception {
        InputStream input = getClass().getClassLoader()
                .getResourceAsStream("fixtures/forum-category-icons.json");
        assertNotNull(input);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int read;
        while ((read = input.read(buffer)) != -1) {
            output.write(buffer, 0, read);
        }
        input.close();
        byte[] bytes = output.toByteArray();

        ForumsListModel model = JSON.parseObject(
                new String(bytes, StandardCharsets.UTF_8), ForumsListModel.class);
        model.resolveForumIcons();

        assertEquals(
                "https://img4.nga.cn/ngabbs/nga_classic/f/app/-7.png?776",
                forum(model, 0).getIconUrls().getLargeForumUrl());
        assertEquals(
                "https://img4.nga.cn/ngabbs/nga_classic/f/app/34032251.png?816",
                forum(model, 1).getIconUrls().getLargeCollectionUrl());
        assertEquals(
                "https://img4.nga.cn/ngabbs/nga_classic/f/app/428.png?476",
                forum(model, 1).getIconUrls().getLargeForumUrl());
        assertEquals(
                "https://img4.nga.cn/proxy/cache_attach/ficon/34032251v.png?816",
                forum(model, 1).getIconUrls().getSmallCollectionUrl());
        assertEquals(
                "https://img4.nga.cn/proxy/cache_attach/ficon/428u.png?476",
                forum(model, 1).getIconUrls().getSmallForumUrl());
        assertEquals(
                "https://img4.nga.cn/ngabbs/nga_classic/f/app/-7.png?776",
                forum(model, 2).getIconUrls().getLargeForumUrl());
        assertEquals(0, forum(model, 3).getIconUrls().asList().size());
    }

    private ForumsListModel.Forum forum(ForumsListModel model, int index) {
        return model.getResult().get(0).getGroups().get(0).getForums().get(index);
    }
}
