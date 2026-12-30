package io.github.mantasg6.mylo.domain.widget;

import io.github.mantasg6.mylo.core.exception.InvalidRequestException;

/**
 * Exception thrown when an update tries to change the type of a Widget.
 *
 */
public class WidgetTypeChangeException extends InvalidRequestException {

    public WidgetTypeChangeException() {
        super("type", WidgetErrorMessage.TYPE_CHANGE());
    }
}
