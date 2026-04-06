package org.company;

import io.quarkus.test.junit.QuarkusIntegrationTest;

/**
 * Native/packaged-mode integration test – executes the same test cases as
 * {@link GreetingResourceTest} but against the packaged artifact.
 */
@QuarkusIntegrationTest
class GreetingResourceIT extends GreetingResourceTest {
    // Inherits all tests from GreetingResourceTest
}
