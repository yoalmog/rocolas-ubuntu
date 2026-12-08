package com.rockola.ui;

import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

/**
 * Vector SVG icon factory (24x24 viewBox) replacing structural emojis
 * to ensure crisp rendering and token-consistent theming.
 */
public final class Icons {
    private Icons() {}

    public static Node musicNote(double size, String hexColor) {
        return svg("M12 3v10.55A4 4 0 1 0 14 17V7h4V3h-6z", size, hexColor);
    }

    public static Node play(double size, String hexColor) {
        return svg("M8 5v14l11-7z", size, hexColor);
    }

    public static Node pause(double size, String hexColor) {
        return svg("M6 19h4V5H6v14zm8-14v14h4V5h-4z", size, hexColor);
    }

    public static Node skipNext(double size, String hexColor) {
        return svg("M6 18l8.5-6L6 6v12zM16 6v12h2V6h-2z", size, hexColor);
    }

    public static Node stop(double size, String hexColor) {
        return svg("M6 6h12v12H6z", size, hexColor);
    }

    public static Node volume(double size, String hexColor) {
        return svg("M3 9v6h4l5 5V4L7 9H3zm13.5 3A4.5 4.5 0 0 0 14 7.97v8.05c1.48-.73 2.5-2.25 2.5-4.02z", size, hexColor);
    }

    public static Node coin(double size, String hexColor) {
        return svg("M12 2a10 10 0 1 0 10 10A10 10 0 0 0 12 2zm1 15h-2v-1a3 3 0 0 1-2.5-1.5l1.6-.9A1.5 1.5 0 0 0 11.5 14h1a1 1 0 0 0 0-2h-1a2.5 2.5 0 0 1 0-5V6h2v1a3 3 0 0 1 2.2 1.2l-1.5 1A1.4 1.4 0 0 0 12.5 9h-1a1 1 0 0 0 0 2h1a2.5 2.5 0 0 1 0 5v1z", size, hexColor);
    }

    public static Node expand(double size, String hexColor) {
        return svg("M7 14H5v5h5v-2H7v-3zm-2-4h2V7h3V5H5v5zm12 7h-3v2h5v-5h-2v3zM14 5v2h3v3h2V5h-5z", size, hexColor);
    }

    public static Node settings(double size, String hexColor) {
        return svg("M10 2h4l.7 2.6 2.1.9 2.3-1.4 2.8 2.8-1.4 2.3.9 2.1L22 10v4l-2.6.7-.9 2.1 1.4 2.3-2.8 2.8-2.3-1.4-2.1.9L14 22h-4l-.7-2.6-2.1-.9-2.3 1.4-2.8-2.8 1.4-2.3-.9-2.1L2 14v-4l2.6-.7.9-2.1-1.4-2.3 2.8-2.8 2.3 1.4 2.1-.9L10 2zm2 6.5L8.5 12l3.5 3.5 3.5-3.5L12 8.5z", size, hexColor);
    }

    public static Node chart(double size, String hexColor) {
        return svg("M5 9.2h3V19H5V9.2zM10.6 5h2.8v14h-2.8V5zm5.6 8H19v6h-2.8v-6z", size, hexColor);
    }

    public static Node close(double size, String hexColor) {
        return svg("M18.3 5.71L12 12l6.3 6.29-1.41 1.42L10.59 13.4 4.29 19.71 2.88 18.3 9.17 12 2.88 5.71 4.29 4.29l6.3 6.3 6.3-6.3z", size, hexColor);
    }

    private static Node svg(String pathData, double size, String hexColor) {
        SVGPath path = new SVGPath();
        path.setContent(pathData);
        path.setFill(Color.web(hexColor));
        double scale = size / 24.0;
        path.setScaleX(scale);
        path.setScaleY(scale);

        StackPane box = new StackPane(path);
        box.setMinSize(size, size);
        box.setPrefSize(size, size);
        box.setMaxSize(size, size);
        box.setMouseTransparent(true);
        return box;
    }
}
