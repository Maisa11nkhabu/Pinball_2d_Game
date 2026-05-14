package com.lesotho.pinball.util;

import java.io.InputStream;
import javafx.scene.image.Image;

public final class AssetLoader {
    private AssetLoader() {
    }

    public static Image loadImage(String path) {
        try (InputStream input = AssetLoader.class.getResourceAsStream(path)) {
            if (input == null) {
                return null;
            }
            return new Image(input);
        } catch (Exception ex) {
            return null;
        }
    }
}
