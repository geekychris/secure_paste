package com.securepaste.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

/**
 * Anonymous requests to anything that is not an explicitly public path must
 * be refused by security (401/403, or a redirect to login), not fall through
 * to the app (which answers 404/200). The H2 console must not be reachable in
 * the default (non-dev) profile.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DenyByDefaultTest {

    @Autowired
    private MockMvc mockMvc;

    private int anonymousStatus(String path) throws Exception {
        return mockMvc.perform(get(path)).andReturn().getResponse().getStatus();
    }

    private static void assertRefusedBySecurity(String path, int status) {
        assertThat(status)
            .as("anonymous GET %s should be refused by security, was %d", path, status)
            .isIn(401, 403, 302);
    }

    @Test
    void h2ConsoleIsNotReachableInDefaultProfile() throws Exception {
        assertRefusedBySecurity("/h2-console/", anonymousStatus("/h2-console/"));
    }

    @Test
    void unknownPathsAreDenied() throws Exception {
        assertRefusedBySecurity("/no-such-path", anonymousStatus("/no-such-path"));
    }
}
