package com.mycompany.router.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

/** RESTROUTER-1: resolved dependencies must be at or above the versions that fix known advisories. */
class VulnerableDependenciesTest {

    private static final String[][] MINIMUMS = {
        {"org.springframework", "spring-webflux", "6.1.14"},
        {"org.springframework", "spring-web", "6.1.21"},
        {"org.springframework", "spring-context", "6.1.20"},
        {"io.netty", "netty-handler", "4.1.137"},
        {"io.netty", "netty-resolver-dns", "4.1.135"},
        {"io.netty", "netty-codec", "4.1.136"},
        {"io.netty", "netty-codec-dns", "4.1.136"},
        {"io.netty", "netty-codec-http", "4.1.137"},
        {"io.netty", "netty-codec-http2", "4.1.136"},
        {"io.netty", "netty-common", "4.1.118"},
        {"io.netty", "netty-transport-native-epoll", "4.1.135"},
        {"io.netty", "netty-handler-proxy", "4.1.133"},
        {"org.apache.kafka", "kafka-clients", "3.9.2"},
        {"com.fasterxml.jackson.core", "jackson-databind", "2.18.11"},
        {"com.fasterxml.jackson.core", "jackson-core", "2.18.11"},
        {"net.minidev", "json-smart", "2.5.2"},
        {"org.xerial.snappy", "snappy-java", "1.1.10.9"},
        {"org.lz4", "lz4-java", "1.8.1"},
        {"org.assertj", "assertj-core", "3.27.7"},
        {"io.projectreactor.netty", "reactor-netty-http", "1.2.8"},
        {"org.apache.commons", "commons-compress", "1.26.0"},
        {"org.springframework.retry", "spring-retry", "2.0.13"},
        {"com.jayway.jsonpath", "json-path", "2.9.0"},
        {"ch.qos.logback", "logback-core", "1.5.34"},
        {"org.apache.logging.log4j", "log4j-api", "2.25.5"},
        {"org.xmlunit", "xmlunit-core", "2.10.0"},
    };

    @Test
    void resolvedDependenciesAreAtOrAboveFixedVersions() throws Exception {
        List<String> vulnerable = new ArrayList<>();
        for (String[] m : MINIMUMS) {
            String path = "META-INF/maven/" + m[0] + "/" + m[1] + "/pom.properties";
            Enumeration<URL> urls = getClass().getClassLoader().getResources(path);
            while (urls.hasMoreElements()) {
                Properties p = new Properties();
                try (InputStream in = urls.nextElement().openStream()) {
                    p.load(in);
                }
                String actual = p.getProperty("version");
                if (compare(actual, m[2]) < 0) {
                    vulnerable.add(m[0] + ":" + m[1] + " " + actual + " < " + m[2]);
                }
            }
        }
        assertThat(vulnerable).as("dependencies below their fixed version").isEmpty();
    }

    private static int compare(String a, String b) {
        int[] x = nums(a), y = nums(b);
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int xi = i < x.length ? x[i] : 0, yi = i < y.length ? y[i] : 0;
            if (xi != yi) return Integer.compare(xi, yi);
        }
        return 0;
    }

    private static int[] nums(String v) {
        List<Integer> out = new ArrayList<>();
        Matcher mt = Pattern.compile("\\d+").matcher(v.replaceAll("\\.Final$", ""));
        while (mt.find()) out.add(Integer.parseInt(mt.group()));
        return out.stream().mapToInt(Integer::intValue).toArray();
    }
}
