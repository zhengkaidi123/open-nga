package gov.anzong.androidnga.core;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.net.URLEncoder;

public class ExampleUnitTest {
    @Test
    public void ngaQueryTextUsesGbkEncoding() throws Exception {
        assertEquals("%B2%E2%CA%D4", URLEncoder.encode("测试", "GBK"));
    }
}
