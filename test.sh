#!/bin/bash
# Builds the test plugin with Gradle against an IDE, and runs it there in each setup.
# Usage: ./test.sh <IntelliJ IDEA.app>
# It uses folders of its own in build/, not the settings and plugins of your IDE.
# The exit code is 0 if each setup has the expected result, the LinkageError in optional-depends included.
set -e
[ $# = 1 ] && [ -d "$1/Contents/lib" ] || { sed -n '2,5p' "$0"; exit 2; }
APP="$(cd "$1" && pwd)/Contents"
command -v python3 >/dev/null || { echo "python3 is not on the PATH, the test server needs it"; exit 2; }
cd "$(dirname "$0")"
ROOT="$PWD"

IDE=
trap '[ -z "$IDE" ] || kill -9 "$IDE" 2>/dev/null || true' EXIT
trap 'exit 130' INT TERM

rm -rf build

# The JDK must be able to read the classes of the IDE, so take the one of the IDE, if it has a compiler
[ -x "$APP/jbr/Contents/Home/bin/javac" ] && export JAVA_HOME="$APP/jbr/Contents/Home"

# The plugin and LSP4IJ, as Gradle puts them into the sandbox of an IDE
mkdir -p build/plugins
for setup in optional-depends content-modules; do
  ./gradlew -q prepareSandbox -Pide="${APP%/Contents}" -Psetup=$setup
  PLUGINS="$(find build/sandbox/$setup -type d -name plugins | head -1)"
  [ -d "$PLUGINS/test459" ] && [ -d "$PLUGINS/lsp4ij" ] || { echo "No sandbox found for $setup"; exit 1; }
  cp -R "$PLUGINS" build/plugins/$setup
done

# As content-modules, but without LSP4IJ
cp -R build/plugins/content-modules build/plugins/content-modules-without-lsp4ij
rm -r build/plugins/content-modules-without-lsp4ij/lsp4ij

SETUPS="optional-depends content-modules content-modules-without-lsp4ij"
# LSP4IJ can use the LSP4J of the IDE only since 2026.3, which has LSP4J 1.0.0
if ls "$APP"/lib/intellij.libraries.eclipse.lsp4j.jar >/dev/null 2>&1; then
  cp -R build/plugins/optional-depends build/plugins/optional-depends-without-lsp4j
  rm build/plugins/optional-depends-without-lsp4j/lsp4ij/lib/org.eclipse.lsp4j*.jar
  SETUPS="$SETUPS optional-depends-without-lsp4j"
else
  echo "=== optional-depends-without-lsp4j: skipped, this IDE has no LSP4J 1.0.0"
fi

UNEXPECTED=0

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
  TIMEOUT=
  if kill $IDE 2>/dev/null; then
    TIMEOUT=yes
    echo "TIMEOUT after 3 minutes"
    for _ in $(seq 10); do kill -0 $IDE 2>/dev/null || break; sleep 1; done
    kill -9 $IDE 2>/dev/null || true
  fi
  CODE=0; wait $IDE 2>/dev/null || CODE=$?
  IDE=

  RESULT="$RUN/result.txt"; LOG="$RUN/log/idea.log"
  touch "$RESULT"
  cat "$RESULT"
  EXPECTED=yes
  if [ -n "$TIMEOUT" ] || [ "$(tail -1 "$RESULT")" != done ]; then
    EXPECTED=
    echo "The test didn't finish, the exit code of the IDE is $CODE. The end of its output and its log:"
    tail -5 "$RUN/output.txt"
    grep -E ' (WARN|SEVERE|ERROR) ' "$LOG" 2>/dev/null | tail -10 || true
  elif [ $setup = optional-depends ]; then
    grep -q '^FAIL .*LinkageError' "$RESULT" || EXPECTED=
  else
    if grep -q '^FAIL' "$RESULT"; then
      EXPECTED=
      grep ' SEVERE ' "$LOG" | tail -10 || true
    fi
    # Also one which the checks above don't see
    if grep -q LinkageError "$LOG"; then EXPECTED=; echo "There is a LinkageError in $LOG"; fi
  fi
  if [ -n "$EXPECTED" ]; then echo "RESULT $setup: as expected"; else echo "RESULT $setup: NOT as expected"; UNEXPECTED=1; fi
  echo
done
exit $UNEXPECTED
