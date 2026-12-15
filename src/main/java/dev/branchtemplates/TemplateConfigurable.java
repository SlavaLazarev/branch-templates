package dev.branchtemplates;

import com.intellij.openapi.options.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;

public final class TemplateConfigurable implements Configurable {
  private JPanel panel;
  private JCheckBox enabled;
  private JTable table;
  private DefaultTableModel model;
  public String getDisplayName() { return "Branch Templates"; }
  public JComponent createComponent() {
    panel=new JPanel(new BorderLayout(8,8));
    enabled=new JCheckBox("Enable branch name templates"); panel.add(enabled, BorderLayout.NORTH);
    model=new DefaultTableModel(new String[]{"Source branch (case-sensitive)", "Name template"},0);
    table=new JTable(model); table.putClientProperty("terminateEditOnFocusLost",true);
    panel.add(new JScrollPane(table),BorderLayout.CENTER);
    JPanel bottom=new JPanel(new BorderLayout()); JPanel buttons=new JPanel(new FlowLayout(FlowLayout.LEFT));
    JButton add=new JButton("Add"); add.addActionListener(e -> model.addRow(new String[]{"",""})); buttons.add(add);
    JButton remove=new JButton("Remove"); remove.addActionListener(e -> { int[] rows=table.getSelectedRows(); for(int i=rows.length-1;i>=0;i--) model.removeRow(rows[i]); }); buttons.add(remove);
    bottom.add(buttons,BorderLayout.NORTH);
    bottom.add(new JLabel("<html>Use __ for the selected task number placeholder.<br>Example: FIN-__-to-prod. Remote origin/master also matches master.</html>"),BorderLayout.SOUTH);
    panel.add(bottom,BorderLayout.SOUTH); reset(); return panel;
  }
  private void stopEditing() { if(table.isEditing()) table.getCellEditor().stopCellEditing(); }
  public boolean isModified() {
    stopEditing(); var data=TemplateSettings.get().getState();
    if(enabled.isSelected()!=data.enabled || model.getRowCount()!=data.rules.size()) return true;
    for(int i=0;i<data.rules.size();i++) if(!data.rules.get(i).branch.equals(model.getValueAt(i,0)) || !data.rules.get(i).template.equals(model.getValueAt(i,1))) return true;
    return false;
  }
  public void apply() throws ConfigurationException {
    stopEditing(); var data=new TemplateSettings.Data(); data.enabled=enabled.isSelected(); data.rules.clear();
    Set<String> seen=new HashSet<>();
    for(int i=0;i<model.getRowCount();i++) {
      String branch=Objects.toString(model.getValueAt(i,0),"").trim(), template=Objects.toString(model.getValueAt(i,1),"");
      if(branch.isEmpty() || template.isBlank()) throw new ConfigurationException("Source branch and template must not be empty (row "+(i+1)+").");
      if(!seen.add(branch)) throw new ConfigurationException("Duplicate source branch: "+branch);
      if(template.indexOf("__")!=template.lastIndexOf("__")) throw new ConfigurationException("Use at most one __ placeholder per template.");
      if(!git4idea.validators.GitRefNameValidator.getInstance().checkInput(template)) throw new ConfigurationException("Invalid Git branch template: "+template);
      data.rules.add(new TemplateSettings.Rule(branch,template));
    }
    TemplateSettings.get().loadState(data);
  }
  public void reset() { var data=TemplateSettings.get().getState(); enabled.setSelected(data.enabled); model.setRowCount(0); for(var rule:data.rules) model.addRow(new String[]{rule.branch,rule.template}); }
  public void disposeUIResources() { panel=null; enabled=null; table=null; model=null; }
}
