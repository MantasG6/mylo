package io.github.mantasg6.mylo.core.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.web.servlet.client.RestTestClient;

import io.github.mantasg6.mylo.core.BaseIT;
import io.github.mantasg6.mylo.domain.goal.GoalRepository;
import io.github.mantasg6.mylo.domain.goal.GoalResponse;
import io.github.mantasg6.mylo.domain.goal.progress.ProgressResponse;
import io.github.mantasg6.mylo.domain.widget.WidgetRepository;
import io.github.mantasg6.mylo.domain.workspace.WorkspaceRepository;
import io.github.mantasg6.mylo.domain.workspace.WorkspaceResponse;

/**
 * Each User sees and changes only their own data.
 *
 */
@AutoConfigureRestTestClient
class UserScopingIT extends BaseIT {

    private static final String ALICE = "alice";
    private static final String BOB = "bob";
    private static final String DAY = "2026-01-15";

    @Autowired private RestTestClient client;
    @Autowired private WorkspaceRepository workspaceRepository;
    @Autowired private WidgetRepository widgetRepository;
    @Autowired private GoalRepository goalRepository;

    private Long aliceWorkspace;
    private Long aliceGoal;
    private Long aliceWidget;

    @BeforeEach
    void aliceCreatesData() {
        aliceWorkspace = post(ALICE, "/api/workspaces", Map.of("name", "Alice's"), WorkspaceResponse.class).id();
        aliceGoal = post(ALICE, "/api/goals", Map.of("name", "Run", "target", 100), GoalResponse.class).id();
        aliceWidget = post(ALICE, "/api/widgets",
                Map.of("type", "GOAL", "workspaceId", aliceWorkspace, "position", 1, "contentId", aliceGoal),
                Map.class).get("id") instanceof Number n ? n.longValue() : null;
        client.put().uri("/api/goals/{id}/progress/{day}", aliceGoal, DAY)
                .header(AUTHORIZATION, bearer(ALICE))
                .body(Map.of("amount", 5))
                .exchange()
                .expectStatus().isOk();
    }

    @AfterEach
    void cleanUp() {
        widgetRepository.deleteAll();
        workspaceRepository.deleteAll();
        goalRepository.deleteAll();
    }

    @Test
    void request_shouldBeUnauthorized_withoutToken() {
        client.get().uri("/api/goals").exchange().expectStatus().isUnauthorized();
    }

    @Test
    void authConfig_shouldBePublic() {
        Map<String, String> config = client.get().uri("/api/auth/config")
                .exchange()
                .expectStatus().isOk()
                .expectBody(new ParameterizedTypeReference<Map<String, String>>() {})
                .returnResult()
                .getResponseBody();

        assertThat(config).containsEntry("domain", "test.mylo.invalid")
                .containsEntry("clientId", "test-client")
                .containsEntry("audience", "https://api.mylo.test");
    }

    @Test
    void lists_shouldOnlyShowOwnData() {
        assertThat(list(ALICE, "/api/workspaces")).hasSize(1);
        assertThat(list(ALICE, "/api/goals")).hasSize(1);
        assertThat(list(ALICE, "/api/widgets")).hasSize(1);

        assertThat(list(BOB, "/api/workspaces")).isEmpty();
        assertThat(list(BOB, "/api/goals")).isEmpty();
        assertThat(list(BOB, "/api/widgets")).isEmpty();
    }

    @Test
    void otherUsersResources_shouldBeNotFound() {
        for (String path : List.of("/api/workspaces/" + aliceWorkspace, "/api/goals/" + aliceGoal,
                "/api/widgets/" + aliceWidget)) {
            client.get().uri(path).header(AUTHORIZATION, bearer(BOB)).exchange().expectStatus().isNotFound();
            client.patch().uri(path).header(AUTHORIZATION, bearer(BOB)).body(Map.of("name", "Mine"))
                    .exchange().expectStatus().isNotFound();
        }
        client.put().uri("/api/goals/{id}/progress/{day}", aliceGoal, DAY)
                .header(AUTHORIZATION, bearer(BOB))
                .body(Map.of("amount", 9))
                .exchange()
                .expectStatus().isNotFound();
        assertThat(progress(BOB).amount()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(progress(ALICE).amount()).isEqualByComparingTo("5");
    }

    @Test
    void deletingOtherUsersResources_shouldLeaveThemUntouched() {
        for (String path : List.of("/api/widgets/" + aliceWidget, "/api/workspaces/" + aliceWorkspace,
                "/api/goals/" + aliceGoal)) {
            client.delete().uri(path).header(AUTHORIZATION, bearer(BOB)).exchange();
        }

        assertThat(list(ALICE, "/api/workspaces")).hasSize(1);
        assertThat(list(ALICE, "/api/goals")).hasSize(1);
        assertThat(list(ALICE, "/api/widgets")).hasSize(1);
        assertThat(progress(ALICE).amount()).isEqualByComparingTo("5");
    }

    @Test
    void widgets_shouldNotUseOtherUsersWorkspacesOrGoals() {
        Long bobWorkspace = post(BOB, "/api/workspaces", Map.of("name", "Bob's"), WorkspaceResponse.class).id();
        Long bobGoal = post(BOB, "/api/goals", Map.of("name", "Read", "target", 12), GoalResponse.class).id();

        // Bob's Goal in Alice's Workspace
        client.post().uri("/api/widgets").header(AUTHORIZATION, bearer(BOB))
                .body(Map.of("type", "GOAL", "workspaceId", aliceWorkspace, "position", 2, "contentId", bobGoal))
                .exchange().expectStatus().isNotFound();
        // Alice's Goal in Bob's Workspace
        client.post().uri("/api/widgets").header(AUTHORIZATION, bearer(BOB))
                .body(Map.of("type", "GOAL", "workspaceId", bobWorkspace, "position", 1, "contentId", aliceGoal))
                .exchange().expectStatus().isNotFound();

        assertThat(list(BOB, "/api/widgets")).isEmpty();
        assertThat(list(ALICE, "/api/widgets")).hasSize(1);
    }

    private <T> T post(String user, String path, Object body, Class<T> type) {
        return client.post().uri(path)
                .header(AUTHORIZATION, bearer(user))
                .body(body)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(type)
                .returnResult()
                .getResponseBody();
    }

    private List<?> list(String user, String path) {
        return client.get().uri(path)
                .header(AUTHORIZATION, bearer(user))
                .exchange()
                .expectStatus().isOk()
                .expectBody(List.class)
                .returnResult()
                .getResponseBody();
    }

    private ProgressResponse progress(String user) {
        return client.get().uri("/api/goals/{id}/progress/{day}", aliceGoal, DAY)
                .header(AUTHORIZATION, bearer(user))
                .exchange()
                .expectStatus().isOk()
                .expectBody(ProgressResponse.class)
                .returnResult()
                .getResponseBody();
    }
}
