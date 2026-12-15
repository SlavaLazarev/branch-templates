#!/usr/bin/env python3
import os, pathlib, subprocess, sys
root=pathlib.Path(__file__).resolve().parent
ide=pathlib.Path(sys.argv[1] if len(sys.argv)>1 else "/Applications/WebStorm.app/Contents")
subprocess.run([sys.executable,str(root/"build.py"),str(ide)],check=True)
java=ide/"jbr/Contents/Home/bin"
if not java.exists(): java=ide/"jbr/bin"
cp=os.pathsep.join([str(root/"build/classes")]+[str(j) for base in [ide/"lib",ide/"plugins/vcs-git/lib",ide/"plugins/platform-vcs-plugin/lib"] for j in base.rglob("*.jar")])
result=subprocess.run([str(java/"javac"),"--release","21","-proc:none","-cp",cp,"-d",str(root/"build/classes"),*[str(f) for f in (root/"tests").glob("*.java")]])
if result.returncode: raise SystemExit(result.returncode)
for test in ["TemplateMatcherTest", "LifecycleTest"]:
 result=subprocess.run([str(java/"java"),"-Djava.awt.headless=true","-cp",cp,"dev.branchtemplates."+test])
 if result.returncode: raise SystemExit(result.returncode)
