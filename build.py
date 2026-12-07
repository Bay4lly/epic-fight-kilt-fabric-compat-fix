import os
import glob
import shutil
import zipfile
import subprocess

# bu script java dosyalarini derleyip direk jar cikariyo gradle falan ugrasmadan
ROOT = r"d:\MAPSS\epicfight-kilt-compat-fix"
SRC_JAVA = os.path.join(ROOT, "src", "main", "java")
SRC_RES = os.path.join(ROOT, "src", "main", "resources")
BUILD = os.path.join(ROOT, "build")
CLASSES = os.path.join(BUILD, "classes")
OUT_JAR = os.path.join(BUILD, "epicfight-kilt-compat-fix-1.0.0.jar")
PUBLISH_DIR = os.path.join(ROOT, "publish")

PRISM_LIBS = r"D:\PrismLauncher\libraries"
MAPINGO_MODS = r"D:\PrismLauncher\instances\MAPİNGO TESTO\minecraft\mods"

# prism kutuphanelerinden gerekli jarlari buluyo iste
def find_first(pattern):
    hits = glob.glob(pattern, recursive=True)
    if not hits:
        raise FileNotFoundError(f"eksik kutuphane var: {pattern}")
    return hits[0]

def main():
    # eski classlari temizliyoz karismasin diye
    if os.path.exists(CLASSES):
        shutil.rmtree(CLASSES)
    os.makedirs(CLASSES, exist_ok=True)
    os.makedirs(PUBLISH_DIR, exist_ok=True)

    # derleme icin lazim olan jarlar
    cp_jars = [
        os.path.join(ROOT, "libs", "mixinsquared-fabric-0.3.3.jar"),
        r"C:\Users\Bay4lly\.gemini\antigravity\brain\662d4a17-2243-4401-adf9-f31f17612a18\scratch\ef_test_run\.fabric\remappedJars\minecraft-1.20.1-0.19.3\client-intermediary.jar", 
	# yalan komserim antigravity felan yok bıurda
        find_first(os.path.join(PRISM_LIBS, "**", "fabric-loader-0.19.3.jar")),
        find_first(os.path.join(PRISM_LIBS, "**", "sponge-mixin-*.jar")),
        find_first(os.path.join(PRISM_LIBS, "**", "asm-tree-9.*.jar")),
        find_first(os.path.join(PRISM_LIBS, "**", "asm-9.*.jar")),
        os.path.join(MAPINGO_MODS, "fabric-api-0.92.13+1.20.1.jar"),
    ]

    # butun java dosyalarini toplayip java 17 ile derliyoz
    java_files = glob.glob(os.path.join(SRC_JAVA, "**", "*.java"), recursive=True)
    cmd = ["javac", "--release", "17", "-proc:none", "-cp", ";".join(cp_jars), "-d", CLASSES] + java_files
    print("derleniyo:", len(java_files), "java dosyasi")
    subprocess.run(cmd, check=True)

    # classlari ve resources klasorunu jar icine paketliyoz
    with zipfile.ZipFile(OUT_JAR, "w", zipfile.ZIP_DEFLATED) as z:
        for base_dir in (CLASSES, SRC_RES):
            for dirpath, _, filenames in os.walk(base_dir):
                for fn in filenames:
                    full = os.path.join(dirpath, fn)
                    rel = os.path.relpath(full, base_dir).replace("\\", "/")
                    z.write(full, rel)

    # publish klasorune de kopyaliyoz direk yuklemeye hazir olsun
    shutil.copy2(OUT_JAR, os.path.join(PUBLISH_DIR, os.path.basename(OUT_JAR)))
    print("bitti:", OUT_JAR, f"({os.path.getsize(OUT_JAR)} byte)")

if __name__ == "__main__":
    main()
