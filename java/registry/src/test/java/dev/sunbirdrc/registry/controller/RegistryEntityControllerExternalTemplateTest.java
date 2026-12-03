package dev.sunbirdrc.registry.controller;

import org.junit.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

// The `template` request header names a URL the registry fetches. It must only
// ever reach hosts the operator configured.
public class RegistryEntityControllerExternalTemplateTest {

    private static String templateUrlFor(String allowedHosts, String header) {
        RegistryEntityController controller = new RegistryEntityController();
        ReflectionTestUtils.setField(controller, "externalTemplatesEnabled", true);
        ReflectionTestUtils.setField(controller, "externalTemplateAllowedHosts", allowedHosts);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("template", header);
        return ReflectionTestUtils.invokeMethod(controller, "getTemplateUrlFromRequest", request, "Institute");
    }

    @Test
    public void passesATemplateUrlOnAnAllowedHost() {
        assertEquals("https://templates.example.org/cert.html",
                templateUrlFor("templates.example.org", "https://templates.example.org/cert.html"));
    }

    @Test
    public void refusesATemplateUrlOnAnyOtherHost() {
        try {
            templateUrlFor("templates.example.org", "http://169.254.169.254/latest/meta-data/");
            fail("expected the template URL to be refused");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("not an allowed host"));
        }
    }

    @Test
    public void refusesEveryTemplateUrlWhenNoHostIsConfigured() {
        try {
            templateUrlFor("", "https://templates.example.org/cert.html");
            fail("expected the template URL to be refused");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("not an allowed host"));
        }
    }
}
