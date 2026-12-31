package io.github.mantasg6.mylo.domain.widget;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.http.ProblemDetail;
import org.springframework.test.web.servlet.client.RestTestClient;

import io.github.mantasg6.mylo.core.BaseIT;
import io.github.mantasg6.mylo.domain.goal.Goal;
import io.github.mantasg6.mylo.domain.goal.GoalRepository;
import io.github.mantasg6.mylo.domain.goal.widget.GoalWidget;
import io.github.mantasg6.mylo.domain.goal.widget.GoalWidgetRepository;
import io.github.mantasg6.mylo.domain.workspace.Workspace;
import io.github.mantasg6.mylo.domain.workspace.WorkspaceRepository;

@AutoConfigureRestTestClient
public class WidgetMoveIT extends BaseIT {

    @Autowired private RestTestClient restTestClient;
    @Autowired private WorkspaceRepository workspaceRepository;
    @Autowired private WidgetRepository widgetRepository;
    @Autowired private GoalWidgetRepository goalWidgetRepository;
    @Autowired private GoalRepository goalRepository;

    private Workspace source;
    private Workspace target;
    private Goal goal;
    private Widget widget;

    @BeforeEach
    void setUp() {
        source = saveWorkspace("Source");
        target = saveWorkspace("Target");
        goal = new Goal();
        goal.setName("Test Goal");
        goal.setTarget(BigDecimal.TEN);
        goal = goalRepository.save(goal);
        widget = saveWidget(source, 1);
    }

    @AfterEach
    void cleanUp() {
        goalWidgetRepository.deleteAll();
        widgetRepository.deleteAll();
        workspaceRepository.deleteAll();
        goalRepository.deleteAll();
    }

    @Test
    void PATCH_shouldKeepWidgetAndGoal_whenMovedToFreePosition() {
        restTestClient.patch().uri("/api/widgets/{id}", widget.getId())
                .body(Map.of("workspaceId", target.getId()))
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(widget.getId())
                .jsonPath("$.workspaceId").isEqualTo(target.getId())
                .jsonPath("$.position").isEqualTo(1)
                .jsonPath("$.content.id").isEqualTo(goal.getId());

        assertWidgetIn(target, 1);
        expectWidgetCount(source, 0);
        expectWidgetCount(target, 1);
    }

    @Test
    void PATCH_shouldReturnConflictAndChangeNothing_whenPositionTakenInNewWorkspace() {
        saveWidget(target, 1);

        ProblemDetail actual = restTestClient.patch().uri("/api/widgets/{id}", widget.getId())
                .body(Map.of("workspaceId", target.getId()))
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody(ProblemDetail.class)
                .returnResult()
                .getResponseBody();

        assertThat(actual.getDetail())
                .isEqualTo("Position 1 is already taken in Workspace with id %d.".formatted(target.getId()));
        assertWidgetIn(source, 1);
        expectWidgetCount(source, 1);
        expectWidgetCount(target, 1);
    }

    /** Reads the Widget back in a new request, so the result comes from the database. */
    private void assertWidgetIn(Workspace workspace, int position) {
        restTestClient.get().uri("/api/widgets/{id}", widget.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.workspaceId").isEqualTo(workspace.getId())
                .jsonPath("$.position").isEqualTo(position)
                .jsonPath("$.content.id").isEqualTo(goal.getId());
        restTestClient.get().uri("/api/workspaces/{id}", workspace.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.widgets[?(@.id == %d)]".formatted(widget.getId())).isNotEmpty();
    }

    private void expectWidgetCount(Workspace workspace, int count) {
        restTestClient.get().uri("/api/workspaces/{id}", workspace.getId())
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.widgets.length()").isEqualTo(count);
    }

    private Workspace saveWorkspace(String name) {
        Workspace workspace = new Workspace();
        workspace.setName(name);
        return workspaceRepository.save(workspace);
    }

    private Widget saveWidget(Workspace workspace, int position) {
        Widget saved = widgetRepository.save(new Widget(workspace, position, WidgetType.GOAL));
        goalWidgetRepository.save(new GoalWidget(saved, goal));
        return saved;
    }
}
