package dev.branchtemplates;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.ui.EditorTextField;
import git4idea.i18n.GitBundle;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/** Narrow adapter for the bundled Git dialog. No private field access or Git mutations. */
public final class DialogIntegration implements Disposable {
  private volatile boolean disposed;
  private final AWTEventListener listener = event -> {
    if(!disposed && event instanceof WindowEvent w && w.getID()==WindowEvent.WINDOW_OPENED)
      SwingUtilities.invokeLater(() -> fill(w.getWindow()));
  };
  public DialogIntegration() { Toolkit.getDefaultToolkit().addAWTEventListener(listener, AWTEvent.WINDOW_EVENT_MASK); }
  private void fill(Window window) {
    if(disposed || com.intellij.openapi.application.ApplicationManager.getApplication().isDisposed() || !window.isShowing() || !(window instanceof RootPaneContainer root)) return;
    DialogWrapper dialog=DialogWrapper.findInstance(root.getRootPane());
    if(dialog==null || !dialog.getClass().getName().equals("git4idea.branch.GitNewBranchDialog")) return;
    var settings=TemplateSettings.get().getState(); if(!settings.enabled) return;
    String marker="BRANCH_TEMPLATE_SOURCE";
    String pattern=GitBundle.message("action.Git.New.Branch.dialog.title",marker);
    int split=pattern.indexOf(marker); if(split<0) return;
    String prefix=pattern.substring(0,split), suffix=pattern.substring(split+marker.length());
    String title=dialog.getTitle();
    if(title==null || !title.startsWith(prefix) || !title.endsWith(suffix) || title.length()<prefix.length()+suffix.length()) return;
    String source=title.substring(prefix.length(),title.length()-suffix.length());
    java.util.Set<String> remotes=new java.util.HashSet<>();
    for(var project:com.intellij.openapi.project.ProjectManager.getInstance().getOpenProjects()) {
      if(project.isDisposed()) continue;
      for(var repository:git4idea.repo.GitRepositoryManager.getInstance(project).getRepositories())
        for(var remote:repository.getRemotes()) remotes.add(remote.getName());
    }
    String template=TemplateMatcher.match(source,settings.rules,remotes); if(template==null) return;
    EditorTextField field=findField(root.getRootPane()); if(field==null) return;
    field.setText(template);
    var editor=field.getEditor();
    if(editor!=null) {
      int start=template.indexOf("__");
      if(start>=0) { editor.getCaretModel().moveToOffset(start); editor.getSelectionModel().setSelection(start,start+2); }
      else { editor.getSelectionModel().removeSelection(); editor.getCaretModel().moveToOffset(template.length()); }
    }
  }
  private EditorTextField findField(Component c) {
    if(c instanceof EditorTextField f) return f;
    if(c instanceof Container parent) for(Component child:parent.getComponents()) { var found=findField(child); if(found!=null) return found; }
    return null;
  }
  @Override public void dispose() {
    disposed = true;
    Toolkit.getDefaultToolkit().removeAWTEventListener(listener);
  }
}
