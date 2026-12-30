package manjaro.mpb;

import java.util.Objects;

public interface Icons {
    ScaledGifIcon MARIO = createIcon("/mario.gif", "Mario");
    ScaledGifIcon LUIGI = createIcon("/luigi.gif", "Luigi");
    ScaledGifIcon SHELL = createIcon("/shell.gif", "Shell");

    static ScaledGifIcon createIcon(String path, String description) {
        java.net.URL url = Icons.class.getResource(path);
        Objects.requireNonNull(url, "Resource not found: " + path);
        return new ScaledGifIcon(url, description);
    }
}
