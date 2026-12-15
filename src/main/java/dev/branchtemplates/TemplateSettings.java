package dev.branchtemplates;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.*;
import java.util.*;

@State(name="BranchTemplates", storages=@Storage("branchTemplates.xml"))
public final class TemplateSettings implements PersistentStateComponent<TemplateSettings.Data> {
  public static final class Rule {
    public String branch = "";
    public String template = "";
    public Rule() {}
    public Rule(String branch, String template) { this.branch=branch; this.template=template; }
  }
  public static final class Data {
    public boolean enabled = true;
    public List<Rule> rules = new ArrayList<>(List.of(new Rule("master", "FIN-"), new Rule("Prod", "FIN-__-to-prod"), new Rule("preprod", "FIN-__-to-preprod")));
  }
  private Data data = new Data();
  public static TemplateSettings get() { return ApplicationManager.getApplication().getService(TemplateSettings.class); }
  public Data getState() { return data; }
  public void loadState(Data state) { data=state; }
}
