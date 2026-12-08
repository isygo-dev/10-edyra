package eu.isygoit.async;

/**
 * Test-only access to the package-private executor configuration of {@link ContextAwareAsync}, so that code using it
 * can run synchronously in unit tests without a Spring context.
 */
public final class AsyncTestSupport {

    private AsyncTestSupport() {
    }

    public static void useDirectExecutor() {
        ContextAwareAsync.setDefaultExecutor(Runnable::run);
    }
}
