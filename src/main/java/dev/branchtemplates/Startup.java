package dev.branchtemplates;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.startup.ProjectActivity;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import org.jetbrains.annotations.NotNull;

/** Non-suspending project activity; the application service is shared by all projects. */
public final class Startup implements ProjectActivity {
  @Override
  public Object execute(@NotNull Project project, @NotNull Continuation<? super Unit> continuation) {
    var application = ApplicationManager.getApplication();
    if (!project.isDisposed() && !application.isDisposed() && !application.isHeadlessEnvironment()) {
      application.getService(DialogIntegration.class);
    }
    return Unit.INSTANCE;
  }
}
