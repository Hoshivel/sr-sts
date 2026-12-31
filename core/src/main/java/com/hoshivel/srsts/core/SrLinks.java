package com.hoshivel.srsts.core;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Exact HTTPS allowlist for official Shattered Realms ecosystem links exposed by sr-sts UI buttons.
 */
public final class SrLinks {
    public static final String DEMO_URL =
            "https://demo.sr.hoshivel.com/?utm_source=sr_sts&utm_medium=mod_about";
    public static final String SITE_URL =
            "https://sr.hoshivel.com/?utm_source=sr_sts&utm_medium=mod_about";
    public static final String HOSHIVEL_URL =
            "https://hoshivel.com/?utm_source=sr_sts&utm_medium=mod_about";
    public static final String REPO_URL = "https://github.com/Hoshivel/sr-sts";
    public static final String ISSUES_URL = "https://github.com/Hoshivel/sr-sts/issues";

    private static final Set<String> ALLOWED_URLS = Collections.unmodifiableSet(
            new LinkedHashSet<String>(Arrays.asList(
                    DEMO_URL,
                    SITE_URL,
                    HOSHIVEL_URL,
                    REPO_URL,
                    ISSUES_URL
            ))
    );

    private SrLinks() {
    }

    /**
     * Checks whether a candidate URL exactly matches the official HTTPS allowlist.
     *
     * @param url candidate URL string
     * @return true only on exact match with the official allowlist
     */
    public static boolean isAllowedUrl(String url) {
        return url != null && ALLOWED_URLS.contains(url);
    }

    /**
     * Returns the immutable set of allowed official HTTPS URLs in display order.
     *
     * @return unmodifiable set of allowed URLs
     */
    public static Set<String> getAllowedUrls() {
        return ALLOWED_URLS;
    }
}
