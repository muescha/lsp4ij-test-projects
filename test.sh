#!/bin/bash
# Builds the test plugin against an IDE, and runs it there in each setup.
# Usage: ./test.sh <IntelliJ IDEA.app> <folder of the unzipped LSP4IJ plugin>
# It uses folders of its own in build/, not the settings and plugins of your IDE.
set -e
[ $# = 2 ] && [ -d "$1/Contents/lib" ] && [ -d "$2/lib" ] || { sed -n '2,4p' "$0"; exit 2; }
APP="$(cd "$1" && pwd)/Contents"
LSP4IJ="$(cd "$2" && pwd)"
cd "$(dirname "$0")"
ROOT="$PWD"
rm -rf build
mkdir -p build/classes/{main,nativeclient,lsp4ij}

# Each part is compiled against the LSP4J which it gets at runtime
JAVAC="$APP/jbr/Contents/Home/bin/javac"
[ -x "$JAVAC" ] || JAVAC=javac
# Without -sourcepath, javac also compiles the sources which some LSP4J jars contain, and the plugin gets a copy of LSP4J
mkdir -p build/no-sources
OPTIONS=(-nowarn -Xlint:none -proc:none --release 21 -implicit:none -sourcepath build/no-sources)
"$JAVAC" "${OPTIONS[@]}" -cp "$APP/lib/*" -d build/classes/main src/main/test459/*.java
"$JAVAC" "${OPTIONS[@]}" -cp "build/classes/main:$APP/lib/*" -d build/classes/nativeclient src/nativeclient/test459/nativeclient/*.java
"$JAVAC" "${OPTIONS[@]}" -cp "build/classes/main:$LSP4IJ/lib/*:$APP/lib/*" -d build/classes/lsp4ij src/lsp4ij/test459/lsp4ij/*.java

jar_of() { # <jar> <folder>...
  local jar="$ROOT/$1" folder; shift
  mkdir -p "$(dirname "$jar")"
  for folder in "$@"; do (cd "$folder" && zip -qr "$jar" . -x '*.DS_Store'); done
}

# One jar, and both clients in optional <depends>
jar_of build/plugins/optional-depends/test459/lib/test459.jar build/classes/main build/classes/nativeclient build/classes/lsp4ij descriptors/optional-depends

# A jar for the main module, and one for the content module of each client
CONTENT=build/plugins/content-modules/test459/lib
mkdir -p build/descriptors/{main,nativeclient,lsp4ij}
cp -R descriptors/content-modules/META-INF build/descriptors/main/
cp descriptors/content-modules/test459.nativeclient.xml build/descriptors/nativeclient/
cp descriptors/content-modules/test459.lsp4ij.xml build/descriptors/lsp4ij/
jar_of $CONTENT/test459.jar build/classes/main build/descriptors/main
jar_of $CONTENT/modules/test459.nativeclient.jar build/classes/nativeclient build/descriptors/nativeclient
jar_of $CONTENT/modules/test459.lsp4ij.jar build/classes/lsp4ij build/descriptors/lsp4ij

cp -R "$LSP4IJ" build/plugins/optional-depends/lsp4ij
cp -R "$LSP4IJ" build/plugins/content-modules/lsp4ij

# As content-modules, but without LSP4IJ
cp -R build/plugins/content-modules build/plugins/content-modules-without-lsp4ij
rm -r build/plugins/content-modules-without-lsp4ij/lsp4ij

SETUPS="optional-depends content-modules content-modules-without-lsp4ij"
# LSP4IJ can use the LSP4J of the IDE only since 2026.3, which has LSP4J 1.0.0
if ls "$APP"/lib/intellij.libraries.eclipse.lsp4j.jar >/dev/null 2>&1; then
  cp -R build/plugins/optional-depends build/plugins/optional-depends-without-lsp4j
  rm build/plugins/optional-depends-without-lsp4j/lsp4ij/lib/org.eclipse.lsp4j*.jar
  SETUPS="$SETUPS optional-depends-without-lsp4j"
fi

for setup in $SETUPS; do
  RUN="$ROOT/build/run/$setup"
  CLIENTS=2; [ $setup = content-modules-without-lsp4ij ] && CLIENTS=1
  mkdir -p "$RUN/project/.idea"
  cat > "$RUN/idea.properties" <<EOF
idea.config.path=$RUN/config
idea.system.path=$RUN/system
idea.log.path=$RUN/log
idea.plugins.path=$ROOT/build/plugins/$setup
EOF
  cat > "$RUN/idea.vmoptions" <<EOF
-Xmx700m
-Djava.awt.headless=true
-Didea.trust.all.projects=true
-Dtest459.result=$RUN/result.txt
-Dtest459.clients=$CLIENTS
-Dtest459.server=$ROOT/server/minimal_server.py
EOF
  echo "=== $setup"
  IDEA_PROPERTIES="$RUN/idea.properties" IDEA_VM_OPTIONS="$RUN/idea.vmoptions" \
    "$APP/MacOS/idea" test459 "$RUN/project" > "$RUN/output.txt" 2>&1 &
  IDE=$!
  for _ in $(seq 180); do kill -0 $IDE 2>/dev/null || break; sleep 1; done
  if kill $IDE 2>/dev/null; then echo "TIMEOUT after 3 minutes"; fi
  wait $IDE 2>/dev/null || true
  cat "$RUN/result.txt" 2>/dev/null || tail -5 "$RUN/output.txt"
  echo
done
