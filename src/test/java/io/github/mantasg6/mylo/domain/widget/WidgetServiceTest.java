package io.github.mantasg6.mylo.domain.widget;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import io.github.mantasg6.mylo.domain.goal.GoalResponse;
import io.github.mantasg6.mylo.domain.goal.widget.GoalWidgetContentHandler;
import io.github.mantasg6.mylo.domain.goal.widget.GoalWidgetMapper;
import io.github.mantasg6.mylo.domain.workspace.Workspace;
import io.github.mantasg6.mylo.domain.workspace.WorkspaceNotFoundException;
import io.github.mantasg6.mylo.domain.workspace.WorkspaceRepository;

@ExtendWith(MockitoExtension.class)
public class WidgetServiceTest {

    @Mock
    private WorkspaceRepository workspaceRepository;

    @Mock
    private WidgetRepository widgetRepository;

    @Mock
    private GoalWidgetContentHandler goalWidgetContentHandler;

    private WidgetContentMapper<GoalResponse> widgetContentMapper;

    private WidgetService widgetService;

    @BeforeEach
    void setUp() {
        widgetContentMapper = Mappers.getMapper(GoalWidgetMapper.class);
        WidgetRequestMapper widgetRequestMapper = Mappers.getMapper(WidgetRequestMapper.class);

        WidgetContentHandlerRegistry handlerRegistry = mock(WidgetContentHandlerRegistry.class);
        lenient().doReturn(goalWidgetContentHandler).when(handlerRegistry).getHandler(WidgetType.GOAL);

        widgetService = new WidgetService(workspaceRepository, widgetRepository,
                widgetRequestMapper, handlerRegistry);
    }

    @Test
    void getWidgetById_shouldReturnWidget_whenValidId() {
        Workspace workspace = new Workspace();
        Widget widget = new Widget(workspace, 1, WidgetType.GOAL);
        widget.setId(1L);
        when(widgetRepository.findById(1L)).thenReturn(Optional.of(widget));
        when(goalWidgetContentHandler.loadContent(widget)).thenReturn(widgetContentMapper.toDto(widget, null));

        WidgetResponse<?> actual = widgetService.getWidgetById(1L);

        assertThat(actual.id()).isEqualTo(1L);
        assertThat(actual.position()).isEqualTo(1);
        assertThat(actual.type()).isEqualTo(WidgetType.GOAL);
        assertThat(actual.content()).isNull();
    }

    @Test
    void getWidgetById_shouldThrow_whenWidgetNotFound() {
        when(widgetRepository.findById(99L)).thenReturn(Optional.empty());

        WidgetNotFoundException actual = assertThrows(
                WidgetNotFoundException.class,
                () -> widgetService.getWidgetById(99L)
        );

        assertThat(actual.getMessage()).isEqualTo("Widget with id 99 not found!");
    }

    @Test
    void createWidget_shouldThrow_whenWorkspaceNotFound() {
        WidgetCreateRequest request = WidgetCreateRequest.builder()
                .workspaceId(11L).build();
        when(workspaceRepository.findById(11L)).thenReturn(Optional.empty());

        WorkspaceNotFoundException actual = assertThrows(
                WorkspaceNotFoundException.class,
                () -> widgetService.createWidget(request)
        );

        assertThat(actual.getMessage()).isEqualTo("Workspace with id 11 not found!");
    }

    @Test
    void createWidget_shouldThrow_whenPositionTaken() {
        WidgetCreateRequest request = WidgetCreateRequest.builder()
                .workspaceId(11L).position(1).build();
        Workspace workspace = new Workspace();
        workspace.setId(11L);
        Widget other = new Widget();
        other.setPosition(1);
        workspace.addWidget(other);
        when(workspaceRepository.findById(11L)).thenReturn(Optional.of(workspace));

        WidgetPositionException actual = assertThrows(
                WidgetPositionException.class,
                () -> widgetService.createWidget(request)
        );

        assertThat(actual.getMessage()).isEqualTo("Position 1 is already taken in Workspace with id 11.");
    }

    @Test
    void createWidget_shouldReturnCreatedWidget_whenValidRequest() {
        WidgetCreateRequest request = WidgetCreateRequest.builder()
                .workspaceId(11L)
                .position(1)
                .type(WidgetType.GOAL)
                .contentId(1L)
                .build();
        Workspace workspace = new Workspace();
        workspace.setId(11L);
        when(workspaceRepository.findById(11L)).thenReturn(Optional.of(workspace));
        Widget created = new Widget(workspace, 1, WidgetType.GOAL);
        created.setId(1L);
        when(widgetRepository.save(any(Widget.class))).thenReturn(created);
        when(goalWidgetContentHandler.createContent(created, 1L))
                .thenReturn(widgetContentMapper.toDto(created, null));

        WidgetResponse<?> actual = widgetService.createWidget(request);

        verify(widgetRepository).save(any(Widget.class));
        assertThat(actual.id()).isEqualTo(1L);
        assertThat(actual.workspaceId()).isEqualTo(11L);
        assertThat(actual.position()).isEqualTo(1);
        assertThat(actual.type()).isEqualTo(WidgetType.GOAL);
    }

    @Test
    void updateWidget_shouldThrow_whenWidgetNotFound() {
        when(widgetRepository.findById(99L)).thenReturn(Optional.empty());

        WidgetNotFoundException actual = assertThrows(
                WidgetNotFoundException.class,
                () -> widgetService.updateWidget(99L, WidgetUpdateRequest.builder().build())
        );

        assertThat(actual.getMessage()).isEqualTo("Widget with id 99 not found!");
    }

    @Test
    void updateWidget_shouldThrow_whenCurrentWorkspaceNotFound() {
        Workspace workspace = new Workspace();
        workspace.setId(99L);
        Widget widget = new Widget();
        widget.setId(1L);
        workspace.addWidget(widget);
        when(widgetRepository.findById(1L)).thenReturn(Optional.of(widget));
        when(workspaceRepository.findById(99L)).thenReturn(Optional.empty());

        WorkspaceNotFoundException actual = assertThrows(
                WorkspaceNotFoundException.class,
                () -> widgetService.updateWidget(1L, WidgetUpdateRequest.builder().build())
        );

        assertThat(actual.getMessage()).isEqualTo("Workspace with id 99 not found!");
    }

    @Test
    void updateWidget_shouldThrow_whenTypeChanged() {
        WidgetUpdateRequest request = WidgetUpdateRequest.builder()
                .type(WidgetType.GOAL).build();
        Workspace workspace = new Workspace();
        workspace.setId(11L);
        // WidgetType has a single value, so the null type of this Widget stands in for "any other type".
        Widget widget = new Widget();
        widget.setId(1L);
        workspace.addWidget(widget);
        when(widgetRepository.findById(1L)).thenReturn(Optional.of(widget));

        WidgetTypeChangeException actual = assertThrows(
                WidgetTypeChangeException.class,
                () -> widgetService.updateWidget(1L, request)
        );

        assertThat(actual.getField()).isEqualTo("type");
        assertThat(actual.getMessage()).isEqualTo("Widget type cannot be changed");
        verify(widgetRepository, never()).save(any(Widget.class));
    }

    @Test
    void updateWidget_shouldMoveWidget_whenSameTypeAndNewPosition() {
        WidgetUpdateRequest request = WidgetUpdateRequest.builder()
                .type(WidgetType.GOAL)
                .position(2)
                .build();
        Workspace workspace = new Workspace();
        workspace.setId(11L);
        Widget widget = new Widget(null, 1, WidgetType.GOAL);
        widget.setId(1L);
        workspace.addWidget(widget);
        when(widgetRepository.findById(1L)).thenReturn(Optional.of(widget));
        when(workspaceRepository.findById(11L)).thenReturn(Optional.of(workspace));
        when(widgetRepository.save(widget)).thenReturn(widget);
        when(goalWidgetContentHandler.loadContent(widget))
                .thenAnswer(invocation -> widgetContentMapper.toDto(widget, null));

        WidgetResponse<?> actual = widgetService.updateWidget(1L, request);

        verify(widgetRepository).save(widget);
        assertThat(actual.id()).isEqualTo(1L);
        assertThat(actual.workspaceId()).isEqualTo(11L);
        assertThat(actual.position()).isEqualTo(2);
        assertThat(actual.type()).isEqualTo(WidgetType.GOAL);
    }

    @Test
    void updateWidget_shouldChangeNothing_whenOnlySameType() {
        WidgetUpdateRequest request = WidgetUpdateRequest.builder()
                .type(WidgetType.GOAL).build();
        Workspace workspace = new Workspace();
        workspace.setId(11L);
        Widget widget = new Widget(null, 1, WidgetType.GOAL);
        widget.setId(1L);
        workspace.addWidget(widget);
        when(widgetRepository.findById(1L)).thenReturn(Optional.of(widget));
        when(workspaceRepository.findById(11L)).thenReturn(Optional.of(workspace));
        when(widgetRepository.save(widget)).thenReturn(widget);
        when(goalWidgetContentHandler.loadContent(widget))
                .thenAnswer(invocation -> widgetContentMapper.toDto(widget, null));

        WidgetResponse<?> actual = widgetService.updateWidget(1L, request);

        assertThat(actual.workspaceId()).isEqualTo(11L);
        assertThat(actual.position()).isEqualTo(1);
        assertThat(actual.type()).isEqualTo(WidgetType.GOAL);
    }

    @Test
    void updateWidget_shouldThrow_whenNewWorkspaceNotFound() {
        WidgetUpdateRequest request = WidgetUpdateRequest.builder()
                .workspaceId(99L).build();
        Workspace workspace = new Workspace();
        workspace.setId(11L);
        Widget widget = new Widget();
        widget.setId(1L);
        workspace.addWidget(widget);
        when(widgetRepository.findById(1L)).thenReturn(Optional.of(widget));
        when(workspaceRepository.findById(11L)).thenReturn(Optional.of(workspace));
        when(workspaceRepository.findById(99L)).thenReturn(Optional.empty());

        WorkspaceNotFoundException actual = assertThrows(
                WorkspaceNotFoundException.class,
                () -> widgetService.updateWidget(1L, request)
        );

        assertThat(actual.getMessage()).isEqualTo("Workspace with id 99 not found!");
    }

    @Test
    void updateWidget_shouldThrow_whenPositionTaken() {
        WidgetUpdateRequest request = WidgetUpdateRequest.builder()
                .position(1).build();
        Workspace workspace = new Workspace();
        workspace.setId(22L);
        Widget other = new Widget();
        other.setPosition(1);
        workspace.addWidget(other);
        Widget widget = new Widget();
        widget.setId(1L);
        workspace.addWidget(widget);
        when(widgetRepository.findById(1L)).thenReturn(Optional.of(widget));
        when(workspaceRepository.findById(22L)).thenReturn(Optional.of(workspace));

        WidgetPositionException actual = assertThrows(
                WidgetPositionException.class,
                () -> widgetService.updateWidget(1L, request)
        );

        assertThat(actual.getMessage()).isEqualTo("Position 1 is already taken in Workspace with id 22.");
    }

    @Test
    void updateWidget_shouldThrowAndChangeNothing_whenOnlyWorkspaceChangesAndPositionTakenThere() {
        WidgetUpdateRequest request = WidgetUpdateRequest.builder()
                .workspaceId(22L).build();
        Workspace current = workspace(11L);
        Workspace target = workspace(22L);
        Widget widget = addWidget(current, 1L, 1);
        Widget other = addWidget(target, 2L, 1);
        when(widgetRepository.findById(1L)).thenReturn(Optional.of(widget));

        WidgetPositionException actual = assertThrows(
                WidgetPositionException.class,
                () -> widgetService.updateWidget(1L, request)
        );

        assertThat(actual.getMessage()).isEqualTo("Position 1 is already taken in Workspace with id 22.");
        verify(widgetRepository, never()).save(any(Widget.class));
        assertThat(widget.getWorkspace()).isSameAs(current);
        assertThat(widget.getPosition()).isEqualTo(1);
        assertThat(current.getWidgets()).containsExactly(widget);
        assertThat(target.getWidgets()).containsExactly(other);
    }

    @Test
    void updateWidget_shouldKeepPosition_whenOnlyWorkspaceChangesAndPositionFreeThere() {
        WidgetUpdateRequest request = WidgetUpdateRequest.builder()
                .workspaceId(22L).build();
        Workspace current = workspace(11L);
        Workspace target = workspace(22L);
        Widget widget = addWidget(current, 1L, 1);
        Widget other = addWidget(target, 2L, 2);
        stubSuccessfulUpdate(widget);

        WidgetResponse<?> actual = widgetService.updateWidget(1L, request);

        assertThat(actual.workspaceId()).isEqualTo(22L);
        assertThat(actual.position()).isEqualTo(1);
        assertThat(current.getWidgets()).isEmpty();
        assertThat(target.getWidgets()).containsExactly(other, widget);
    }

    @Test
    void updateWidget_shouldCheckOnlyNewPosition_whenWorkspaceAndPositionChange() {
        WidgetUpdateRequest request = WidgetUpdateRequest.builder()
                .workspaceId(22L).position(2).build();
        Workspace current = workspace(11L);
        Workspace target = workspace(22L);
        Widget widget = addWidget(current, 1L, 1);
        addWidget(target, 2L, 1);
        stubSuccessfulUpdate(widget);

        WidgetResponse<?> actual = widgetService.updateWidget(1L, request);

        assertThat(actual.workspaceId()).isEqualTo(22L);
        assertThat(actual.position()).isEqualTo(2);
    }

    @Test
    void updateWidget_shouldSucceed_whenOwnPositionRepeated() {
        WidgetUpdateRequest request = WidgetUpdateRequest.builder()
                .position(1).build();
        Widget widget = addWidget(workspace(11L), 1L, 1);
        stubSuccessfulUpdate(widget);

        WidgetResponse<?> actual = widgetService.updateWidget(1L, request);

        assertThat(actual.workspaceId()).isEqualTo(11L);
        assertThat(actual.position()).isEqualTo(1);
    }

    @Test
    void updateWidget_shouldSucceed_whenOwnWorkspaceAndPositionRepeated() {
        WidgetUpdateRequest request = WidgetUpdateRequest.builder()
                .workspaceId(11L).position(1).build();
        Workspace workspace = workspace(11L);
        Widget widget = addWidget(workspace, 1L, 1);
        stubSuccessfulUpdate(widget);

        WidgetResponse<?> actual = widgetService.updateWidget(1L, request);

        assertThat(actual.workspaceId()).isEqualTo(11L);
        assertThat(actual.position()).isEqualTo(1);
        assertThat(workspace.getWidgets()).containsExactly(widget);
    }

    @Test
    void updateWidget_shouldUpdateContent_whenPositionAlreadyShared() {
        WidgetUpdateRequest request = WidgetUpdateRequest.builder()
                .contentId(5L).build();
        Workspace workspace = workspace(11L);
        Widget widget = addWidget(workspace, 1L, 1);
        addWidget(workspace, 2L, 1);
        when(widgetRepository.findById(1L)).thenReturn(Optional.of(widget));
        when(widgetRepository.save(widget)).thenReturn(widget);
        when(goalWidgetContentHandler.updateContent(widget, 5L))
                .thenReturn(widgetContentMapper.toDto(widget, null));

        WidgetResponse<?> actual = widgetService.updateWidget(1L, request);

        verify(goalWidgetContentHandler).updateContent(widget, 5L);
        assertThat(actual.position()).isEqualTo(1);
    }

    @Test
    void updateWidget_shouldReturnUpdatedWidget_whenValidRequest() {
        WidgetUpdateRequest request = WidgetUpdateRequest.builder()
                .workspaceId(22L)
                .position(2)
                .build();
        Workspace currentWorkspace = new Workspace();
        currentWorkspace.setId(11L);
        Widget currentWidget = new Widget(currentWorkspace, 1, WidgetType.GOAL);
        currentWorkspace.addWidget(currentWidget);
        when(widgetRepository.findById(1L)).thenReturn(Optional.of(currentWidget));
        when(workspaceRepository.findById(11L)).thenReturn(Optional.of(currentWorkspace));
        Workspace newWorkspace = new Workspace();
        newWorkspace.setId(22L);
        when(workspaceRepository.findById(22L)).thenReturn(Optional.of(newWorkspace));
        Widget updated = new Widget(newWorkspace, 2, WidgetType.GOAL);
        updated.setId(1L);
        when(widgetRepository.save(any(Widget.class))).thenReturn(updated);
        when(goalWidgetContentHandler.loadContent(updated))
                .thenReturn(widgetContentMapper.toDto(updated, null));

        WidgetResponse<?> actual = widgetService.updateWidget(1L, request);

        verify(widgetRepository).save(any(Widget.class));
        assertThat(actual.id()).isEqualTo(1L);
        assertThat(actual.workspaceId()).isEqualTo(22L);
        assertThat(actual.position()).isEqualTo(2);
        assertThat(actual.type()).isEqualTo(WidgetType.GOAL);
    }

    private Workspace workspace(Long id) {
        Workspace workspace = new Workspace();
        workspace.setId(id);
        when(workspaceRepository.findById(id)).thenReturn(Optional.of(workspace));
        return workspace;
    }

    private Widget addWidget(Workspace workspace, Long id, int position) {
        Widget widget = new Widget(null, position, WidgetType.GOAL);
        widget.setId(id);
        workspace.addWidget(widget);
        return widget;
    }

    private void stubSuccessfulUpdate(Widget widget) {
        when(widgetRepository.findById(widget.getId())).thenReturn(Optional.of(widget));
        when(widgetRepository.save(widget)).thenReturn(widget);
        when(goalWidgetContentHandler.loadContent(widget))
                .thenAnswer(invocation -> widgetContentMapper.toDto(widget, null));
    }

}
