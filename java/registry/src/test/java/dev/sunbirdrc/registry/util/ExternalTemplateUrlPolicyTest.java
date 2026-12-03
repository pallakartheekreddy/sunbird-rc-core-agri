package dev.sunbirdrc.registry.util;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ExternalTemplateUrlPolicyTest {

    private final ExternalTemplateUrlPolicy policy = new ExternalTemplateUrlPolicy("templates.example.org, CDN.Example.com ");

    @Test
    public void allowsHttpAndHttpsUrlsOnAConfiguredHost() {
        assertTrue(policy.isAllowed("https://templates.example.org/cert.html"));
        assertTrue(policy.isAllowed("http://templates.example.org:8080/a/b.html?x=1"));
        assertTrue(policy.isAllowed("https://cdn.example.com/t.svg"));
    }

    @Test
    public void refusesHostsThatAreNotConfigured() {
        assertFalse(policy.isAllowed("http://169.254.169.254/latest/meta-data/"));
        assertFalse(policy.isAllowed("http://localhost:8200/v1/sys/health"));
        assertFalse(policy.isAllowed("http://vault:8200/"));
        assertFalse(policy.isAllowed("https://templates.example.org.attacker.net/x"));
        assertFalse(policy.isAllowed("https://eviltemplates.example.org/x"));
    }

    @Test
    public void refusesUserInfoOtherSchemesAndUnparseableUrls() {
        assertFalse(policy.isAllowed("https://templates.example.org@169.254.169.254/x"));
        assertFalse(policy.isAllowed("file:///etc/passwd"));
        assertFalse(policy.isAllowed("ftp://templates.example.org/x"));
        assertFalse(policy.isAllowed("https:// templates.example.org/x"));
        assertFalse(policy.isAllowed(""));
        assertFalse(policy.isAllowed(null));
    }

    @Test
    public void allowsNothingWhenNoHostIsConfigured() {
        assertFalse(new ExternalTemplateUrlPolicy("").isAllowed("https://templates.example.org/cert.html"));
        assertFalse(new ExternalTemplateUrlPolicy(null).isAllowed("https://templates.example.org/cert.html"));
    }
}
