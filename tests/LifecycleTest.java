package dev.branchtemplates;

import com.intellij.openapi.project.Project;
import java.awt.AWTEvent;
import java.awt.Toolkit;
import java.lang.reflect.Proxy;
import kotlin.Unit;
import kotlin.coroutines.*;

public final class LifecycleTest {
  public static void main(String[] args) {
    var toolkit = Toolkit.getDefaultToolkit();
    int before = toolkit.getAWTEventListeners(AWTEvent.WINDOW_EVENT_MASK).length;
    var integration = new DialogIntegration();
    check(toolkit.getAWTEventListeners(AWTEvent.WINDOW_EVENT_MASK).length == before + 1,
          "Window listener must be registered once");
    integration.dispose();
    check(toolkit.getAWTEventListeners(AWTEvent.WINDOW_EVENT_MASK).length == before,
          "Disposal must remove window listener");
    integration.dispose();
    check(toolkit.getAWTEventListeners(AWTEvent.WINDOW_EVENT_MASK).length == before,
          "Repeated disposal must be harmless");
    Project closed = (Project) Proxy.newProxyInstance(Project.class.getClassLoader(),
      new Class<?>[]{Project.class}, (proxy, method, arguments) -> {
        if (method.getName().equals("isDisposed")) return true;
        throw new AssertionError("Closed project must not be accessed: " + method.getName());
      });
    Continuation<Unit> continuation = new Continuation<>() {
      public CoroutineContext getContext() { return EmptyCoroutineContext.INSTANCE; }
      public void resumeWith(Object result) { throw new AssertionError("Activity must complete synchronously"); }
    };
    check(new Startup().execute(closed, continuation) == Unit.INSTANCE,
          "Disposed project must finish without creating application services");
    System.out.println("4 lifecycle checks passed");
  }
  private static void check(boolean condition, String message) {
    if (!condition) throw new AssertionError(message);
  }
}
