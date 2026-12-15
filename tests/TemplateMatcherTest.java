package dev.branchtemplates;
import java.util.*;
public final class TemplateMatcherTest {
 public static void main(String[] args) {
  var rules=List.of(new TemplateSettings.Rule("master","FIN-"),new TemplateSettings.Rule("Prod","FIN-__-to-prod"),new TemplateSettings.Rule("preprod","FIN-__-to-preprod"));
  check("FIN-",TemplateMatcher.match("master",rules,Set.of("origin")));
  check("FIN-__-to-prod",TemplateMatcher.match("Prod",rules,Set.of("origin")));
  check("FIN-__-to-preprod",TemplateMatcher.match("origin/preprod",rules,Set.of("origin")));
  check("FIN-",TemplateMatcher.match("refs/remotes/origin/master",rules,Set.of("origin")));
  check(null,TemplateMatcher.match("prod",rules,Set.of("origin")));
  check(null,TemplateMatcher.match("feature/master",rules,Set.of("origin")));
  check(null,TemplateMatcher.match("develop",rules,Set.of("origin")));
  var exact=List.of(new TemplateSettings.Rule("origin/master","EXACT"),rules.get(0));
  check("EXACT",TemplateMatcher.match("origin/master",exact,Set.of("origin")));
  System.out.println("8 matching checks passed");
 }
 static void check(String expected,String actual) { if(!Objects.equals(expected,actual)) throw new AssertionError(expected+" != "+actual); }
}
