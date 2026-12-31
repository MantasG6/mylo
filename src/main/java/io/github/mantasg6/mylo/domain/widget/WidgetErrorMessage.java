package io.github.mantasg6.mylo.domain.widget;

/**
 * Class containing all Widget error messages.
 *
 */
public class WidgetErrorMessage {

    /**
     * Widget not found message.
     *
     * @param id ID that was not found.
     * @return Formatted message for the user.
     */
    public static final String WIDGET_NOT_FOUND(Long id) {
        return String.format("Widget with id %d not found!", id);
    }

    /**
     * Position already taken message.
     *
     * @param workspaceId Workspace that contains the taken position.
     * @param position The position that is already taken.
     * @return Formatted message for the user.
     */
    public static final String POSITION_TAKEN(Long workspaceId, Integer position) {
        return String.format("Position %d is already taken in Workspace with id %d.", position, workspaceId);
    }

    /**
     * Widget type change message.
     *
     * @return Message for the user.
     */
    public static final String TYPE_CHANGE() {
        return "Widget type cannot be changed";
    }
}
