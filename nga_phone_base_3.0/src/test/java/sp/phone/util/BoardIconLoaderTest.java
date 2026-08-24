package sp.phone.util;

import org.junit.Test;

import java.util.Arrays;

import gov.anzong.androidnga.R;

import static org.junit.Assert.assertEquals;

public class BoardIconLoaderTest {

    @Test
    public void remoteFallbackModelsKeepLargeThenSmallThenDefault() {
        BoardIconResolver.IconUrls urls = new BoardIconResolver.IconUrls(
                "large-stid", "large-fid", "small-stid", "small-fid");

        assertEquals(
                Arrays.asList(
                        "large-stid", "large-fid",
                        "small-stid", "small-fid",
                        R.drawable.default_board_icon),
                BoardIconLoader.fallbackModels(urls));
    }
}
