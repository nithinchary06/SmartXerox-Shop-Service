package com.smartxerox.shop.service;

import org.junit.jupiter.api.Test;
import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import static org.junit.jupiter.api.Assertions.*;

class QrCodeServiceTest {
    private final QrCodeService service = new QrCodeService();

    @Test
    void generatesValidPngImage() throws Exception {
        byte[] bytes = service.png("https://example.com/shop/SX-ABC123", 320);
        assertNotNull(bytes);
        assertTrue(bytes.length > 100);
        var image = ImageIO.read(new ByteArrayInputStream(bytes));
        assertNotNull(image);
        assertEquals(320, image.getWidth());
        assertEquals(320, image.getHeight());
    }

    @Test
    void rejectsInvalidSizeOrPayloadGracefully() {
        assertThrows(IllegalStateException.class, () -> service.png("", 0));
    }
}
