package com.worldline.wcs.web.config;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class SecurityConfigFrontendMatchersTest {

    @Test
    void permitsStaticAssetsAndDocumentNavigation() {
        assertTrue(SecurityConfig.isFrontendPublicGet(get("/env.js")));
        assertTrue(SecurityConfig.isFrontendPublicGet(get("/umi.abc123.js")));
        assertTrue(SecurityConfig.isFrontendPublicGet(get("/user/login/index.html")));

        MockHttpServletRequest document = get("/home/workbench");
        document.addHeader("Sec-Fetch-Dest", "document");
        assertTrue(SecurityConfig.isFrontendPublicGet(document));

        MockHttpServletRequest htmlAccept = get("/case-manager/collection-tasks");
        htmlAccept.addHeader("Accept", "text/html,application/xhtml+xml");
        assertTrue(SecurityConfig.isFrontendPublicGet(htmlAccept));
    }

    @Test
    void rejectsTypicalApiGets() {
        MockHttpServletRequest api = get("/home");
        api.addHeader("Accept", "application/json");
        assertFalse(SecurityConfig.isFrontendPublicGet(api));

        MockHttpServletRequest xhr = get("/outsource/case-defer/options");
        xhr.addHeader("Accept", "*/*");
        xhr.addHeader("Sec-Fetch-Dest", "empty");
        assertFalse(SecurityConfig.isFrontendPublicGet(xhr));
    }

    private static MockHttpServletRequest get(String uri) {
        return new MockHttpServletRequest("GET", uri);
    }
}
