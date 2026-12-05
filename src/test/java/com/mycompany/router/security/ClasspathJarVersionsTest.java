package com.mycompany.router.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * RESTROUTER-1: complements VulnerableDependenciesTest for jars that ship no META-INF/maven pom.properties
 * (reactor-netty, snappy-java). Reads versions from the jar file names on the test classpath and fails if a
 * required artifact is missing, so the check cannot pass vacuously.
 */
class ClasspathJarVersionsTest {

    private static final String[][] MINIMUMS = {
        {"reactor-netty-http", "1.2.8"},
        {"reactor-netty-core", "1.2.8"},
        {"snappy-java", "1.1.10.9"},
    };

    @Test
    void jarsWithoutPomPropertiesAreAtOrAboveFixedVersions() {
        String[] entries = System.getProperty("java.class.path").split(File.pathSeparator);
        List<String> problems = new ArrayList<>();
        for (String[] m : MINIMUMS) {
            boolean found = false;
            for (String e : entries) {
                String name = new File(e).getName();
                if (name.startsWith(m[0] + "-") && name.endsWith(".jar")) {
                    found = true;
                    String v = name.substring(m[0].length() + 1, name.length() - 4);
                    if (compare(v, m[1]) < 0) problems.add(m[0] + " " + v + " < " + m[1]);
                }
            }
            if (!found) problems.add(m[0] + " not found on the test classpath");
        }
        assertThat(problems).isEmpty();
    }

    private static int compare(String a, String b) {
        String[] x = a.split("\\."), y = b.split("\\.");
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int xi = i < x.length ? Integer.parseInt(x[i].replaceAll("\\D.*", "")) : 0;
            int yi = i < y.length ? Integer.parseInt(y[i]) : 0;
            if (xi != yi) return Integer.compare(xi, yi);
        }
        return 0;
    }
}
