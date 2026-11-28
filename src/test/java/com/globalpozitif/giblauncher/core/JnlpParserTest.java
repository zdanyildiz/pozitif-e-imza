package com.globalpozitif.giblauncher.core;

import com.globalpozitif.giblauncher.core.model.JnlpDoc;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

class JnlpParserTest {

    @Test
    void parsesEFaturaWebSocketJnlpSuccessfully() throws Exception {
        File jnlpFile = new File("EFaturaWebSocket.jnlp");
        assertTrue(jnlpFile.exists(), "EFaturaWebSocket.jnlp proje kökünde bulunmalıdır");

        JnlpParser parser = new JnlpParser();
        JnlpDoc doc = parser.parse(jnlpFile);

        assertNotNull(doc);
        assertEquals("https://ebelge.gib.gov.tr/EFaturaWebSocket/", doc.getCodebase());
        assertNotNull(doc.getInformation());
        assertEquals("EFatura Web Socket", doc.getInformation().getTitle());
        assertNotNull(doc.getResources());
        assertNotNull(doc.getResources().getJ2se());
        assertNotNull(doc.getResources().getJars());
        assertEquals(17, doc.getResources().getJars().size());
        assertEquals("EfaturaWebSocket.jar", doc.getResources().getJars().get(0).getHref());
        assertNotNull(doc.getApplicationDesc());
        assertEquals("tr.com.cs.imz.websocket.ImzWebSocketMain", doc.getApplicationDesc().getMainClass());
    }

    @Test
    void verifiesRequiredUiResourcesExist() {
        try (InputStream css = getClass().getResourceAsStream("/styles/app.css");
             InputStream logo = getClass().getResourceAsStream("/images/logo.png");
             InputStream icon = getClass().getResourceAsStream("/images/appicon.png")) {
            assertNotNull(css, "/styles/app.css kaynağı mevcut olmalıdır");
            assertNotNull(logo, "/images/logo.png kaynağı mevcut olmalıdır");
            assertNotNull(icon, "/images/appicon.png kaynağı mevcut olmalıdır");
        } catch (Exception e) {
            fail("Kaynak doğrulama hatası: " + e.getMessage());
        }
    }
}
