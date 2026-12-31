package com.research.document.storage;

import com.research.config.StorageProperties;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class StorageKeyFactoryTest {

    @Test
    void sanitize_replacesUnsafeCharacters() {
        // Arrange: готуємо об'єкти для тесту
        var properties = new StorageProperties(null, null, null, null, null, null, false);
        var factory = new StorageKeyFactory(properties);

        // Act: викликаємо метод на вхідному рядку
        String actual = factory.sanitize("report final?.pdf");

        // Assert: пробіл і ? мають замінитися на _
        assertEquals("report_final_.pdf", actual);
    }

    @Test
    void sanitize_nullFilename_returnsFile(){
        var properties = new StorageProperties(null, null, null, null, null, null, false);
        var factory = new StorageKeyFactory(properties);

        String actual = factory.sanitize(null);

        assertEquals("file", actual);
    }

    @Test
    void sanitize_blankFilename_returnsFile(){
        var properties = new StorageProperties(null, null, null, null, null, null, false);
        var factory = new StorageKeyFactory(properties);

        String actual = factory.sanitize(" ");

        assertEquals("file", actual);
    }

    @Test
    void sanitize_safeFilename_keepsItUnchanged(){
        var properties = new StorageProperties(null, null, null, null, null, null, false);
        var factory = new StorageKeyFactory(properties);

        String actual = factory.sanitize("meeting-notes.pdf");

        assertEquals("meeting-notes.pdf", actual);
    }
}
