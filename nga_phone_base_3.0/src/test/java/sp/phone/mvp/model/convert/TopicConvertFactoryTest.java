package sp.phone.mvp.model.convert;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import sp.phone.http.bean.TopicListBean;

public class TopicConvertFactoryTest {

    @Test
    public void normalizesJavaScriptHexEscapesOnlyInsideStrings() {
        String input = "outside\\x41 {\"upper\":\"\\xAF\",\"lower\":\"\\x5c\"}";

        assertEquals(
                "outside\\x41 {\"upper\":\"\\u00AF\",\"lower\":\"\\u005c\"}",
                TopicConvertFactory.normalizeJavaScriptHexEscapes(input));
    }

    @Test
    public void respectsOddAndEvenBackslashRuns() {
        String input = "{\"one\":\"\\x41\",\"two\":\"\\\\x42\","
                + "\"three\":\"\\\\\\x43\",\"four\":\"\\\\\\\\x44\"}";

        assertEquals(
                "{\"one\":\"\\u0041\",\"two\":\"\\\\x42\","
                        + "\"three\":\"\\\\\\u0043\",\"four\":\"\\\\\\\\x44\"}",
                TopicConvertFactory.normalizeJavaScriptHexEscapes(input));
    }

    @Test
    public void preservesExistingUnicodeAndMalformedHexEscapes() {
        String input = "{\"unicode\":\"\\u0041\",\"short\":\"\\x4\","
                + "\"badHigh\":\"\\xG1\",\"badLow\":\"\\x1G\"}";

        assertEquals(input, TopicConvertFactory.normalizeJavaScriptHexEscapes(input));
    }

    @Test
    public void escapedQuoteDoesNotEndTheStringLiteral() {
        String input = "{\"value\":\"before\\\"after\\x41\"}";

        assertEquals(
                "{\"value\":\"before\\\"after\\u0041\"}",
                TopicConvertFactory.normalizeJavaScriptHexEscapes(input));
    }

    @Test
    public void parsesTopicFixtureContainingHexEscapeInUnknownField() throws Exception {
        String response = readFixture("fixtures/topic-list-fid-414-hex-escape.txt");

        TopicListBean bean = TopicConvertFactory.parseTopicListBean(response);

        assertNotNull(bean);
        assertEquals(414, bean.getData().get__F().getFid());
        assertEquals("游戏综合讨论区", bean.getData().get__F().name);
        assertEquals(1, bean.getData().get__T().size());
        assertEquals(47423852, bean.getData().get__T().get("0").getTid());
        assertEquals("包含十六进制转义元数据的帖子", bean.getData().get__T().get("0").getSubject());
    }

    private String readFixture(String name) throws Exception {
        InputStream input = getClass().getClassLoader().getResourceAsStream(name);
        assertNotNull(input);
        try {
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
            return new String(output.toByteArray(), StandardCharsets.UTF_8);
        } finally {
            input.close();
        }
    }
}
