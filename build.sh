#!/usr/bin/env sh
# Builds the FYP Management System, runs the test suite and packages a runnable JAR.
#
#   ./build.sh            -> dist/FYP-Management-System-1.0.0.jar
#   ./build.sh 1.2.0      -> dist/FYP-Management-System-1.2.0.jar
#   SKIP_TESTS=1 ./build.sh
#
# Needs a JDK 8 or newer (javac and jar on PATH).
set -eu

cd "$(dirname "$0")"
ROOT="$(pwd)"
VERSION="${1:-1.0.0}"
JAR="dist/FYP-Management-System-${VERSION}.jar"

# Target Java 8 bytecode. JDK 9+ supports --release; JDK 8 already produces it.
RELEASE=""
if javac --release 8 -version >/dev/null 2>&1; then
    RELEASE="--release 8"
fi

echo "==> Compiling application"
rm -rf build dist
mkdir -p build/classes build/test-classes dist
find src -name '*.java' ! -path 'src/test/*' > build/app-sources.txt
# shellcheck disable=SC2086
javac $RELEASE -nowarn -encoding UTF-8 -d build/classes @build/app-sources.txt

if [ "${SKIP_TESTS:-0}" != "1" ]; then
    echo "==> Compiling tests"
    find src/test -name '*.java' > build/test-sources.txt
    # shellcheck disable=SC2086
    javac $RELEASE -nowarn -encoding UTF-8 -cp build/classes -d build/test-classes @build/test-sources.txt

    echo "==> Running tests (in a scratch folder, so your data/ is never touched)"
    WORK="$(mktemp -d)"
    CP="$ROOT/build/classes:$ROOT/build/test-classes"
    FAILED=0
    for t in AuthControllerTest DashboardControllerTest IdeaBankControllerTest DocumentControllerTest UseCaseTestSuite; do
        if (cd "$WORK" && java -Djava.awt.headless=true -cp "$CP" "test.$t") > "build/$t.log" 2>&1 \
            && ! grep -q 'FAIL:' "build/$t.log" \
            && ! grep -Eq '[1-9][0-9]* FAILED' "build/$t.log"; then
            echo "    PASS  $t ($(grep -cE '^[[:space:]]*PASS(:| )' "build/$t.log") checks)"
        else
            echo "    FAIL  $t (see build/$t.log)"
            grep -E 'FAIL' "build/$t.log" | head -5 | sed 's/^/          /'
            FAILED=1
        fi
    done
    rm -rf "$WORK"
    [ "$FAILED" -eq 0 ] || { echo "Tests failed."; exit 1; }
fi

echo "==> Packaging $JAR"
cat > build/MANIFEST.MF <<EOF
Main-Class: Main
Implementation-Title: FYP Management System
Implementation-Version: ${VERSION}
EOF
cp LICENSE build/classes/LICENSE
jar cfm "$JAR" build/MANIFEST.MF -C build/classes .

echo "==> Done: $JAR"
echo "    Run it with: java -jar $JAR"
