package sp.phone.mvp.model.convert;

import static org.junit.Assert.assertEquals;

import com.alibaba.fastjson.JSONObject;

import org.junit.Test;

import gov.anzong.androidnga.common.util.NgaImageHost;

public class ArticleConvertFactoryTest {

    @Test
    public void extractsAttachmentHostFromThreadPageGlobal() {
        JSONObject global = new JSONObject();
        global.put("_ATTACH_BASE_VIEW", "img.nga.cn");
        JSONObject data = new JSONObject();
        data.put("__GLOBAL", global);

        assertEquals(
                "https://img.nga.cn/attachments",
                ArticleConvertFactory.resolveAttachmentsPrefix(
                        data, NgaImageHost.MODE_AUTO));
    }

    @Test
    public void missingOrMalformedGlobalUsesSafeFallback() {
        JSONObject missing = new JSONObject();
        JSONObject malformed = new JSONObject();
        malformed.put("__GLOBAL", "./template/js/nga_global.xml");

        assertEquals(
                NgaImageHost.DEFAULT_ATTACHMENTS_PREFIX,
                ArticleConvertFactory.resolveAttachmentsPrefix(
                        missing, NgaImageHost.MODE_AUTO));
        assertEquals(
                NgaImageHost.DEFAULT_ATTACHMENTS_PREFIX,
                ArticleConvertFactory.resolveAttachmentsPrefix(
                        malformed, NgaImageHost.MODE_AUTO));
    }

    @Test
    public void manualSelectionOverridesServerValue() {
        JSONObject global = new JSONObject();
        global.put("_ATTACH_BASE_VIEW", "page.example");
        JSONObject data = new JSONObject();
        data.put("__GLOBAL", global);

        assertEquals(
                NgaImageHost.DEFAULT_ATTACHMENTS_PREFIX,
                ArticleConvertFactory.resolveAttachmentsPrefix(
                        data, NgaImageHost.MODE_DEFAULT));
    }
}
