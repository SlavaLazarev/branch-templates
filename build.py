#!/usr/bin/env python3
"""Build against a local JetBrains IDE. Usage: python3 build.py [IDE Contents path]."""
import os, pathlib, shutil, subprocess, sys, zipfile
root=pathlib.Path(__file__).resolve().parent
ide=pathlib.Path(sys.argv[1] if len(sys.argv)>1 else "/Applications/WebStorm.app/Contents")
javac=ide/"jbr/Contents/Home/bin/javac"
if not javac.exists(): javac=ide/"jbr/bin/javac"
if not javac.exists(): raise SystemExit("IDE JDK with javac required")
classpath=os.pathsep.join(str(p) for base in [ide/"lib",ide/"plugins/vcs-git/lib",ide/"plugins/platform-vcs-plugin/lib"] for p in base.rglob("*.jar"))
classes=root/"build/classes"
if classes.exists(): shutil.rmtree(classes)
classes.mkdir(parents=True)
result=subprocess.run([str(javac),"--release","21","-proc:none","-classpath",classpath,"-d",str(classes),*[str(p) for p in (root/"src/main/java").rglob("*.java")]])
if result.returncode: raise SystemExit(result.returncode)
shutil.copytree(root/"src/main/resources",classes,dirs_exist_ok=True)
dist=root/"dist"; dist.mkdir(exist_ok=True)
jar=root/"build/branch-templates.jar"
with zipfile.ZipFile(jar,"w",zipfile.ZIP_DEFLATED) as z:
 for p in classes.rglob("*"):
  if p.is_file(): z.write(p,p.relative_to(classes))
with zipfile.ZipFile(dist/"branch-templates-0.1.0.zip","w",zipfile.ZIP_DEFLATED) as z: z.write(jar,"branch-templates/lib/branch-templates.jar")
print(dist/"branch-templates-0.1.0.zip")
