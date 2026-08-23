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
                "https://img4.nga.cn/proxy/cache_attach/ficon/-7u.png?776",
                forum(model, 0).getIconUrl());
        assertEquals(
                "https://img4.nga.cn/proxy/cache_attach/ficon/34032251v.png?816",
                forum(model, 1).getIconUrl());
        assertEquals(
                "https://img4.nga.cn/proxy/cache_attach/ficon/-7u.png?776",
                forum(model, 2).getIconUrl());
        assertEquals(BoardIconResolver.DEFAULT_ICON_URL, forum(model, 3).getIconUrl());
    }

    private ForumsListModel.Forum forum(ForumsListModel model, int index) {
        return model.getResult().get(0).getGroups().get(0).getForums().get(index);
    }
}
