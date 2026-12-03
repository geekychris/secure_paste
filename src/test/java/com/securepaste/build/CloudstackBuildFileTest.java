package com.securepaste.build;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/**
 * SECUP-2: Jenkins pr-check fails with "No stack recognised" because the repository
 * has no cloudstack.build.yaml. It must exist at the repo root, name the Maven stack
 * and give a verify command.
 */
class CloudstackBuildFileTest {

    private static final Path FILE = Path.of("cloudstack.build.yaml");

    @Test
    void buildFileExistsAtRepoRoot() {
        assertTrue(Files.isRegularFile(FILE),
                "cloudstack.build.yaml missing at repo root: Jenkins reports 'No stack recognised'");
    }

    @Test
    void buildFileNamesStackAndVerifyCommand() throws Exception {
        assertTrue(Files.isRegularFile(FILE), "cloudstack.build.yaml missing");
        String yaml = Files.readString(FILE);
        assertTrue(yaml.contains("stack:"), "build file must name a stack");
        assertTrue(yaml.contains("verify"), "build file must define a verify command");
    }
}
