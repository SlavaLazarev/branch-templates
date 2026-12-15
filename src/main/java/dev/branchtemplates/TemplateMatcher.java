package dev.branchtemplates;
import java.util.List;
final class TemplateMatcher {
  static String match(String source, List<TemplateSettings.Rule> rules, java.util.Set<String> remotes) {
    // Exact rules win, including source branches containing slashes.
    for(var rule:rules) if(source.equals(rule.branch)) return rule.template;
    String remote=source.startsWith("refs/remotes/") ? source.substring(13) : source;
    int slash=remote.indexOf('/');
    if(slash>=0 && remotes.contains(remote.substring(0,slash))) for(var rule:rules) if(remote.substring(slash+1).equals(rule.branch)) return rule.template;
    return null;
  }
}
