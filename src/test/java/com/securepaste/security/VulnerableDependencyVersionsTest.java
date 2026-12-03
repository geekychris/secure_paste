package com.securepaste.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * SECUP-1: the dependencies below have published security advisories that are fixed in the
 * listed version. Asserts the version actually resolved on the classpath is at least the fixed
 * one. No Spring context is started, so it does not depend on the datasource configuration.
 */
class VulnerableDependencyVersionsTest {

    /** artifactId -> {representative class, minimum fixed version}. */
    private static final Map<String, String[]> FIXED = new LinkedHashMap<>();

    static {
        FIXED.put("postgresql", new String[] {"org.postgresql.Driver", "42.7.11"});
        FIXED.put("tomcat-embed-core", new String[] {"org.apache.catalina.startup.Tomcat", "10.1.58"});
        FIXED.put("tomcat-embed-websocket", new String[] {"org.apache.tomcat.websocket.WsSession", "10.1.19"});
        FIXED.put("spring-webmvc", new String[] {"org.springframework.web.servlet.DispatcherServlet", "6.1.14"});
        FIXED.put("spring-web", new String[] {"org.springframework.web.client.RestTemplate", "6.1.21"});
        FIXED.put("spring-core", new String[] {"org.springframework.core.SpringVersion", "6.1.3"});
        FIXED.put("spring-context", new String[] {"org.springframework.context.ApplicationContext", "6.1.20"});
        FIXED.put("spring-security-web", new String[] {"org.springframework.security.web.FilterChainProxy", "6.2.7"});
        FIXED.put("spring-security-core", new String[] {"org.springframework.security.core.Authentication", "6.2.8"});
        FIXED.put("spring-security-crypto", new String[] {"org.springframework.security.crypto.password.PasswordEncoder", "6.2.10"});
        FIXED.put("thymeleaf", new String[] {"org.thymeleaf.TemplateEngine", "3.1.5"});
        FIXED.put("thymeleaf-spring6", new String[] {"org.thymeleaf.spring6.SpringTemplateEngine", "3.1.5"});
        FIXED.put("jackson-databind", new String[] {"com.fasterxml.jackson.databind.ObjectMapper", "2.18.11"});
        FIXED.put("jackson-core", new String[] {"com.fasterxml.jackson.core.JsonParser", "2.18.11"});
        FIXED.put("json-smart", new String[] {"net.minidev.json.JSONValue", "2.5.2"});
        FIXED.put("json-path", new String[] {"com.jayway.jsonpath.JsonPath", "2.9.0"});
        FIXED.put("assertj-core", new String[] {"org.assertj.core.api.Assertions", "3.27.7"});
        FIXED.put("commons-lang3", new String[] {"org.apache.commons.lang3.StringUtils", "3.18.0"});
        FIXED.put("commons-compress", new String[] {"org.apache.commons.compress.archivers.ArchiveEntry", "1.26.0"});
        FIXED.put("logback-core", new String[] {"ch.qos.logback.core.Appender", "1.5.34"});
        FIXED.put("log4j-api", new String[] {"org.apache.logging.log4j.LogManager", "2.25.5"});
        FIXED.put("xmlunit-core", new String[] {"org.xmlunit.builder.DiffBuilder", "2.10.0"});
    }

    @Test
    void resolvedDependenciesAreAtLeastTheAdvisoryFixedVersions() {
        List<String> vulnerable = new ArrayList<>();
        for (Map.Entry<String, String[]> e : FIXED.entrySet()) {
            String artifact = e.getKey();
            String minimum = e.getValue()[1];
            String actual = resolvedVersion(artifact, e.getValue()[0]);
            if (actual == null) {
                continue; // not on the classpath at all, nothing to be vulnerable
            }
            if (compare(actual, minimum) < 0) {
                vulnerable.add(artifact + " " + actual + " < " + minimum);
            }
        }
        assertThat(vulnerable).as("dependencies resolved below their advisory-fixed version").isEmpty();
    }

    private static String resolvedVersion(String artifact, String className) {
        try {
            Class<?> c = Class.forName(className, false, VulnerableDependencyVersionsTest.class.getClassLoader());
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

    /** Compares the numeric dotted prefix of two versions; qualifiers such as .RELEASE are ignored. */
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
