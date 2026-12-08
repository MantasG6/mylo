package io.github.mantasg6.mylo.core.openapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Keeps the committed OpenAPI snapshot ({@code docs/openapi.yaml}) in step with the running application.
 * Fails when the generated contract differs from the snapshot.
 * Run with {@code -Dopenapi.update=true} to regenerate the snapshot instead.
 *
 */
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:openapi;DB_CLOSE_DELAY=-1",
    "spring.jpa.show-sql=false"
})
@AutoConfigureMockMvc
class OpenApiSnapshotTest {

    private static final Path SNAPSHOT = Path.of("docs", "openapi.yaml");

    @Autowired
    private MockMvc mockMvc;

    @Test
    void generatedSpec_shouldMatchCommittedSnapshot() throws Exception {
        String generated = mockMvc.perform(get("/v3/api-docs.yaml"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);

        if (Boolean.getBoolean("openapi.update")) {
            write(generated);
            return;
        }

        assertThat(SNAPSHOT)
                .as("OpenAPI snapshot is missing. Run: ./mvnw test -Dtest=OpenApiSnapshotTest -Dopenapi.update=true")
                .exists();
        assertThat(generated)
                .as("API contract changed. Review the change, then run: "
                        + "./mvnw test -Dtest=OpenApiSnapshotTest -Dopenapi.update=true")
                .isEqualTo(Files.readString(SNAPSHOT, StandardCharsets.UTF_8));
    }

    private static void write(String spec) throws IOException {
        Files.createDirectories(SNAPSHOT.getParent());
        Files.writeString(SNAPSHOT, spec, StandardCharsets.UTF_8);
    }
}
