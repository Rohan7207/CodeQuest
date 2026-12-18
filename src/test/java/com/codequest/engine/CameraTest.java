package com.codequest.engine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CameraTest {

    @Test
    void followsPlayerCenterAndConvertsWorldToScreenCoordinates() {
        Camera camera = new Camera(800, 600);
        camera.centerOn(700, 500, 1440, 960);

        assertEquals(300.0, camera.getX(), 1e-6);
        assertEquals(200.0, camera.getY(), 1e-6);
        assertEquals(400.0, camera.worldToScreenX(700.0), 1e-6);
        assertEquals(300.0, camera.worldToScreenY(500.0), 1e-6);
    }

    @Test
    void clampsCameraToMapBoundariesOnLargeMaps() {
        Camera camera = new Camera(960, 640);

        // Near top-left corner -> clamped at (0, 0)
        camera.centerOn(100, 100, 1440, 960);
        assertEquals(0.0, camera.getX(), 1e-6);
        assertEquals(0.0, camera.getY(), 1e-6);

        // Near bottom-right corner -> clamped at (1440 - 960, 960 - 640)
        camera.centerOn(1400, 920, 1440, 960);
        assertEquals(480.0, camera.getX(), 1e-6);
        assertEquals(320.0, camera.getY(), 1e-6);
    }

    @Test
    void centersSmallMapsInsideLargerViewport() {
        Camera camera = new Camera(960, 640);
        camera.centerOn(240, 160, 480, 320);

        assertEquals(-240.0, camera.getX(), 1e-6);
        assertEquals(-160.0, camera.getY(), 1e-6);
        // World origin (0, 0) appears at screen (240, 160)
        assertEquals(240.0, camera.worldToScreenX(0.0), 1e-6);
        assertEquals(160.0, camera.worldToScreenY(0.0), 1e-6);
    }
}
