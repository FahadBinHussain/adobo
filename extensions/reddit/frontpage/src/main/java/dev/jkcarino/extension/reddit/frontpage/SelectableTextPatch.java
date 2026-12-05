package dev.jkcarino.extension.reddit.frontpage;

import kotlin.Unit;
import kotlin.jvm.functions.Function2;

@SuppressWarnings("unused")
public final class SelectableTextPatch implements Function2<Object, Object, Object> {
    private static final int CHANGED_STATIC_CONTENT = 0x30;
    private static final int DEFAULT_MODIFIER_FLAG = 1;

    private final Object content;

    private SelectableTextPatch(Object content) {
        this.content = content;
    }

    public static Function2<Object, Object, Object> wrap(Object content) {
        return new SelectableTextPatch(content);
    }

    @Override
    public Object invoke(Object composer, Object changed) {
        callSelectionContainer(CHANGED_STATIC_CONTENT, DEFAULT_MODIFIER_FLAG, composer, null, content);
        return Unit.INSTANCE;
    }

    // Body is replaced at patch time with an invoke-static/range to Compose SelectionContainer.
    private static void callSelectionContainer(
            int changed,
            int defaultFlags,
            Object composer,
            Object modifier,
            Object content) {
    }
}
