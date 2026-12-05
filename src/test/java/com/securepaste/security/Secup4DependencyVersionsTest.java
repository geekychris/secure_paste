package com.securepaste.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * SECUP-4: advisories on postgresql (fixed in 42.7.12) and on the Spring Framework / Boot /
 * Security / Data 6.1 / 3.3 / 6.3 lines, which have no fix; the fixed lines are Spring Framework
 * 6.2.x+, Boot 3.5.x and Security 6.5.x. Asserts the resolved jar versions are at least those.
 */
class Secup4DependencyVersionsTest {

    /** artifactId -> {representative class, minimum version}. */
    private static final Map<String, String[]> MINIMUM = new LinkedHashMap<>();

    static {
        MINIMUM.put("postgresql", new String[] {"org.postgresql.Driver", "42.7.12"});
        MINIMUM.put("spring-webmvc", new String[] {"org.springframework.web.servlet.DispatcherServlet", "6.2.19"});
        MINIMUM.put("spring-web", new String[] {"org.springframework.web.client.RestTemplate", "6.2.19"});
        MINIMUM.put("spring-core", new String[] {"org.springframework.core.SpringVersion", "6.2.19"});
        MINIMUM.put("spring-expression", new String[] {"org.springframework.expression.ExpressionParser", "6.2.19"});
        MINIMUM.put("spring-boot", new String[] {"org.springframework.boot.SpringApplication", "3.5.16"});
        MINIMUM.put("spring-boot-autoconfigure", new String[] {"org.springframework.boot.autoconfigure.SpringBootApplication", "3.5.16"});
        MINIMUM.put("spring-security-web", new String[] {"org.springframework.security.web.FilterChainProxy", "6.5.0"});
        MINIMUM.put("spring-security-core", new String[] {"org.springframework.security.core.Authentication", "6.5.0"});
        MINIMUM.put("spring-data-commons", new String[] {"org.springframework.data.domain.Sort", "3.5.0"});
    }

    @Test
    void resolvedDependenciesAreAtLeastTheAdvisoryFixedVersions() {
        List<String> vulnerable = new ArrayList<>();
        for (Map.Entry<String, String[]> e : MINIMUM.entrySet()) {
            String actual = resolvedVersion(e.getKey(), e.getValue()[0]);
            if (actual != null && compare(actual, e.getValue()[1]) < 0) {
                vulnerable.add(e.getKey() + " " + actual + " < " + e.getValue()[1]);
            }
        }
        assertThat(vulnerable).as("dependencies resolved below their advisory-fixed version").isEmpty();
    }

    private static String resolvedVersion(String artifact, String className) {
        try {
            Class<?> c = Class.forName(className, false, Secup4DependencyVersionsTest.class.getClassLoader());
            String name = new File(c.getProtectionDomain().getCodeSource().getLocation().toURI()).getName();
            String prefix = artifact + "-";
            if (!name.startsWith(prefix) || !name.endsWith(".jar")) {
                return null;
            }
            return name.substring(prefix.length(), name.length() - ".jar".length());
        } catch (ClassNotFoundException | java.net.URISyntaxException | RuntimeException ex) {
            return null;
        }
    }

    private static int compare(String a, String b) {
        int[] x = numeric(a);
        int[] y = numeric(b);
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int xi = i < x.length ? x[i] : 0;
            int yi = i < y.length ? y[i] : 0;
            if (xi != yi) {
                return Integer.compare(xi, yi);
            }
        }
        return 0;
    }

    private static int[] numeric(String v) {
        List<Integer> parts = new ArrayList<>();
        for (String s : v.split("[.\\-]")) {
            if (!s.matches("\\d+")) {
                break;
            }
            parts.add(Integer.parseInt(s));
        }
        return parts.stream().mapToInt(Integer::intValue).toArray();
    }
}
