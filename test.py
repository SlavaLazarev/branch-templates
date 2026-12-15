#!/usr/bin/env python3
import os, pathlib, subprocess, sys
root=pathlib.Path(__file__).resolve().parent
ide=pathlib.Path(sys.argv[1] if len(sys.argv)>1 else "/Applications/WebStorm.app/Contents")
subprocess.run([sys.executable,str(root/"build.py"),str(ide)],check=True)
java=ide/"jbr/Contents/Home/bin"
if not java.exists(): java=ide/"jbr/bin"
cp=os.pathsep.join([str(root/"build/classes")]+[str(j) for base in [ide/"lib",ide/"plugins/vcs-git/lib",ide/"plugins/platform-vcs-plugin/lib"] for j in base.rglob("*.jar")])
result=subprocess.run([str(java/"javac"),"--release","21","-proc:none","-cp",cp,"-d",str(root/"build/classes"),str(root/"tests/TemplateMatcherTest.java")])
if result.returncode: raise SystemExit(result.returncode)
subprocess.run([str(java/"java"),"-cp",cp,"dev.branchtemplates.TemplateMatcherTest"],check=True)
