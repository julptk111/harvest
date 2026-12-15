#!/usr/bin/env bash
set -eu

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
BUILD="$ROOT/build"
DEPS="$BUILD/deps"
CLASSES="$BUILD/classes"
API_VERSION="2.0.4"
PROGUARD_VERSION="7.4.2"
MAVEN="https://repo.maven.apache.org/maven2/org/microemu"

if [ -z "$JAVA_HOME" ]; then
    echo "JAVA_HOME must point to JDK 8." >&2
    exit 1
fi

JAVA="$JAVA_HOME/bin/java"
JAVAC="$JAVA_HOME/bin/javac"
JAR="$JAVA_HOME/bin/jar"
if [ ! -x "$JAVAC" ]; then
    echo "JDK compiler not found: $JAVAC" >&2
    exit 1
fi

mkdir -p "$DEPS" "$CLASSES" "$ROOT/dist"

fetch() {
    if [ ! -s "$2" ]; then
        echo "Downloading $1"
        curl -fL --retry 3 --retry-delay 2 "$1" -o "$2"
    fi
}

CLDC="$DEPS/cldcapi11-$API_VERSION.jar"
MIDP="$DEPS/midpapi20-$API_VERSION.jar"
PROGUARD_ZIP="$DEPS/proguard-$PROGUARD_VERSION.zip"
PROGUARD_DIR="$DEPS/proguard-$PROGUARD_VERSION"

fetch "$MAVEN/cldcapi11/$API_VERSION/cldcapi11-$API_VERSION.jar" "$CLDC"
fetch "$MAVEN/midpapi20/$API_VERSION/midpapi20-$API_VERSION.jar" "$MIDP"
fetch "https://github.com/Guardsquare/proguard/releases/download/v$PROGUARD_VERSION/proguard-$PROGUARD_VERSION.zip" "$PROGUARD_ZIP"

if [ ! -d "$PROGUARD_DIR" ]; then
    mkdir -p "$PROGUARD_DIR"
    unzip -q "$PROGUARD_ZIP" -d "$PROGUARD_DIR"
fi
PROGUARD_JAR="$PROGUARD_DIR/lib/proguard.jar"
if [ ! -s "$PROGUARD_JAR" ]; then
    PROGUARD_JAR="$(find "$PROGUARD_DIR" -name proguard.jar -type f | head -n 1)"
fi
if [ -z "$PROGUARD_JAR" ] || [ ! -s "$PROGUARD_JAR" ]; then
    echo "Could not locate the ProGuard command-line JAR." >&2
    exit 1
fi

rm -rf "$CLASSES"
mkdir -p "$CLASSES"
find "$ROOT/src/main/java" -name '*.java' -type f | sort > "$BUILD/sources.list"
if [ ! -s "$BUILD/sources.list" ]; then
    echo "No Java sources found." >&2
    exit 1
fi

echo "Compiling for CLDC 1.1 / MIDP 2.0..."
"$JAVAC" -source 1.3 -target 1.1 -Xlint:-options -encoding UTF-8 \
    -bootclasspath "$CLDC:$MIDP" -d "$CLASSES" @"$BUILD/sources.list"

RAW_JAR="$BUILD/HarvestChronicles-raw.jar"
PREVERIFIED_JAR="$BUILD/HarvestChronicles-preverified.jar"
MANIFEST="$ROOT/src/main/resources/META-INF/MANIFEST.MF"
"$JAR" cfm "$RAW_JAR" "$MANIFEST" -C "$CLASSES" .

cat > "$BUILD/proguard.pro" <<EOF
-injars $RAW_JAR
-outjars $PREVERIFIED_JAR
-libraryjars $JAVA_HOME/jre/lib/rt.jar
-libraryjars $CLDC
-libraryjars $MIDP
-dontshrink
-dontoptimize
-dontobfuscate
-microedition
-keep public class harvest.HarvestMIDlet extends javax.microedition.midlet.MIDlet {
    public <init>();
    public void startApp();
    public void pauseApp();
    public void destroyApp(boolean);
}
-keep class harvest.** {
    *;
}
EOF

echo "Preverifying MIDlet classes..."
"$JAVA" -jar "$PROGUARD_JAR" @"$BUILD/proguard.pro"

cp "$PREVERIFIED_JAR" "$ROOT/dist/HarvestChronicles.jar"
"$JAR" ufm "$ROOT/dist/HarvestChronicles.jar" "$MANIFEST"

JAR_SIZE="$(wc -c < "$ROOT/dist/HarvestChronicles.jar" | tr -d ' ')"
cat > "$ROOT/dist/HarvestChronicles.jad" <<EOF
MIDlet-Name: Harvest Chronicles
MIDlet-Vendor: Jul
MIDlet-Version: 0.1.0
MIDlet-1: Harvest Chronicles,,harvest.HarvestMIDlet
MicroEdition-Profile: MIDP-2.0
MicroEdition-Configuration: CLDC-1.1
MIDlet-Jar-URL: HarvestChronicles.jar
MIDlet-Jar-Size: $JAR_SIZE
EOF

python3 "$ROOT/tools/verify_jar.py" "$ROOT/dist/HarvestChronicles.jar" "$ROOT/dist/HarvestChronicles.jad"
echo "Build successful:"
ls -lh "$ROOT/dist/HarvestChronicles.jar" "$ROOT/dist/HarvestChronicles.jad"
