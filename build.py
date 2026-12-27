"""Build against the selected Fabric installation with its own libraries."""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import json
import os
import subprocess
import sys
import tempfile

ROOT = Path(__file__).resolve().parent
INSTANCE = Path(os.environ.get("FABRIC_INSTANCE", ROOT.parent.parent / ".minecraft/versions/Cozycraft 26.1.2 Complete"))
GAME = INSTANCE / (INSTANCE.name + ".jar")
MC = INSTANCE.parents[1]
JDK = Path(os.environ.get("JAVA_HOME", ROOT.parent / "Mods/shared/tools/jdk/jdk-25")) / "bin"
PROFILE = json.loads(GAME.with_suffix(".json").read_text("utf-8-sig"))
DIST = ROOT / "dist/questlog-fabric-3.6.0+26.1.2.cozycraft.6.jar"


def libraries():
    for entry in PROFILE["libraries"]:
        rules = entry.get("rules", [])
        matches = [r for r in rules if r.get("os", {}).get("name", "windows") == "windows" and not r.get("features")]
        if rules and (not matches or matches[-1]["action"] != "allow"):
            continue
        rel = entry.get("downloads", {}).get("artifact", {}).get("path")
        if not rel:
            group, name, version, *classifier = entry["name"].split(":")
            filename = "-".join([name, version, *classifier]) + ".jar"
            rel = "/".join([group.replace(".", "/"), name, version, filename])
        yield MC / "libraries" / rel


def mod(pattern):
    path, = (INSTANCE / "mods").glob(pattern)
    return path


def argsfile(path, args):
    path.write_text("\n".join('"' + str(arg).replace("\\", "/") + '"' for arg in args), "utf-8")




def compile_jar(src, resources, target, extra=()):
    target.parent.mkdir(parents=True,exist_ok=True)
    work=ROOT/'build'
    work.mkdir(exist_ok=True)
    deps=[GAME,*libraries(),mod('cloth-config-*.jar'),mod('*modmenu-*.jar'),ROOT.parent/'Mods/shared/tools/gradle/gradle-9.5.0/lib/annotations-24.0.1.jar',*extra]
    for archive in [next(p for p in deps if p.name.startswith('fabric-loader-')), mod('fabric-api-*.jar')]:
        with ZipFile(archive) as z:
            deps.extend(Path(z.extract(n,work)) for n in z.namelist() if n.startswith('META-INF/jars/') and n.endswith('.jar'))
    with tempfile.TemporaryDirectory(dir=work) as tmp:
        classes=Path(tmp)
        argsfile(work/'compile.args',['--release','25','-encoding','UTF-8','-proc:none','-Xmaxerrs','2000','-cp',os.pathsep.join(map(str,deps)),'-d',classes,*sorted(src.rglob('*.java'))])
        if subprocess.call([JDK/'javac','-J-Duser.language=en','@'+str(work/'compile.args')]):sys.exit(1)
        with ZipFile(target,'w',ZIP_DEFLATED) as z:
            for tree in [classes,resources]:
                for f in sorted(tree.rglob('*')):
                    if f.is_file():z.write(f,f.relative_to(tree).as_posix())
    print(target)
if __name__=='__main__':compile_jar(ROOT/'port/java',ROOT/'port/resources',DIST)

