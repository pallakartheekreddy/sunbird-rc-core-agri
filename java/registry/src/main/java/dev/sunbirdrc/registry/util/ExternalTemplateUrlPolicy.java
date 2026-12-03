package dev.sunbirdrc.registry.util;

import java.net.URI;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Decides whether a certificate template URL supplied in a request may be fetched.
 *
 * The registry downloads the template itself, so an unchecked URL would let a caller
 * make it request any address it can reach. Only http(s) URLs on a configured host
 * are allowed; nothing is allowed when no host is configured.
 */
public class ExternalTemplateUrlPolicy {

    private final Set<String> allowedHosts;

    /** @param allowedHosts comma-separated host names, compared case-insensitively */
    public ExternalTemplateUrlPolicy(String allowedHosts) {
        this.allowedHosts = allowedHosts == null ? Set.of() : Arrays.stream(allowedHosts.split(","))
                .map(h -> h.trim().toLowerCase(Locale.ROOT))
                .filter(h -> !h.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
    }

    public boolean isAllowed(String url) {
        if (url == null || allowedHosts.isEmpty()) return false;
        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme();
            String host = uri.getHost();
            return ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))
                    && uri.getRawUserInfo() == null
                    && host != null
                    && allowedHosts.contains(host.toLowerCase(Locale.ROOT));
        } catch (Exception e) {
            return false;
        }
    }
}
