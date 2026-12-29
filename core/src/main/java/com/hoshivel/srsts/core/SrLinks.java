package com.hoshivel.srsts.core;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Exact allowlist of official public HTTPS links opened by sr-sts UI buttons.
 */
public final class SrLinks {
    public static final String DEMO_URL =
            "https://demo.sr.hoshivel.com/?utm_source=sr_sts&utm_medium=mod_about";
    public static final String SITE_URL =
            "https://sr.hoshivel.com/?utm_source=sr_sts&utm_medium=mod_about";
    public static final String MC_URL = "https://github.com/Hoshivel/sr-mc";
    public static final String MINI_URL = "https://github.com/Hoshivel/sr-mini";
    public static final String WALLPAPER_URL = "https://github.com/Hoshivel/sr-wallpaper";
    public static final String ISSUES_URL = "https://github.com/Hoshivel/sr-sts/issues";
    public static final String REPO_URL = "https://github.com/Hoshivel/sr-sts";

    private static final Set<String> ALLOWED_URLS = Collections.unmodifiableSet(
            new LinkedHashSet<String>(Arrays.asList(
                    DEMO_URL,
                    SITE_URL,
                    MC_URL,
                    MINI_URL,
                    WALLPAPER_URL,
                    ISSUES_URL,
                    REPO_URL
            ))
    );

    private SrLinks() {
    }

    /**
     * Checks whether a candidate URL matches an exact allowlisted HTTPS destination.
     *
     * @param url candidate URL string
     * @return true only on exact match with the official allowlist
     */
    public static boolean isAllowedUrl(String url) {
        return url != null && ALLOWED_URLS.contains(url);
    }

    /**
     * Returns the immutable set of allowed URLs in display order.
     *
     * @return unmodifiable set of allowed HTTPS links
     */
    public static Set<String> getAllowedUrls() {
        return ALLOWED_URLS;
    }
}
