package dev.branchtemplates;
import com.intellij.ide.AppLifecycleListener;
import com.intellij.openapi.application.ApplicationManager;
public final class Startup implements AppLifecycleListener {
  @Override public void appStarted() { ApplicationManager.getApplication().getService(DialogIntegration.class); }
}
