"""Build pfp_tool.dex (next to this script) from java/local/fgmp/*.java (Unity's JDK, android-34, d8):
PfpTool (player pictures) and, since 0.14.0, VoiceTool (the voice chat microphone).

    python -I build_pfp_dex.py

The mod loads the DEX at runtime with InMemoryDexClassLoader (see pfp.js): nothing is added to the APK.
"""
import os, pathlib, shutil, subprocess, sys, tempfile

HERE = pathlib.Path(__file__).resolve().parent
SRC = sorted((HERE / 'java' / 'local' / 'fgmp').glob('*.java'))
OUT = HERE / 'pfp_tool.dex'
U = pathlib.Path(r'C:\Program Files\Unity\Hub\Editor\6000.6.6f1\Editor\Data\PlaybackEngines\AndroidPlayer')
JAR = U / 'SDK' / 'platforms' / 'android-34' / 'android.jar'


def run(cmd):
    r = subprocess.run([str(x) for x in cmd], capture_output=True, text=True)
    if r.returncode: sys.exit(f'failed: {cmd[0]}\n{r.stdout}\n{r.stderr}')
    return r


with tempfile.TemporaryDirectory() as t:
    t = pathlib.Path(t); classes = t / 'classes'; dex = t / 'dex'; classes.mkdir(); dex.mkdir()
    run([U / 'OpenJDK' / 'bin' / 'javac.exe', '-source', '8', '-target', '8', '-Xlint:-options', '-Xlint:-deprecation', '-classpath', JAR, '-d', classes, *SRC])
    run([U / 'OpenJDK' / 'bin' / 'java.exe', '-cp', U / 'SDK' / 'build-tools' / '36.0.0' / 'lib' / 'd8.jar', 'com.android.tools.r8.D8', '--release',
         '--lib', JAR, '--min-api', '26', '--output', dex, *classes.rglob('*.class')])
    shutil.copyfile(dex / 'classes.dex', OUT)
print(f'wrote {OUT} ({OUT.stat().st_size} bytes)')
