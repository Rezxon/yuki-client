#!/bin/bash
# Compiles final/src against the libraries-only jar; prints error statistics. usage: tool/compile_source.sh [srcdir]
SRC="${1:-final/src}"
J8="/c/Program Files/Eclipse Adoptium/jdk-8.0.432.6-hotspot/bin"
find "$SRC" -name '*.java' > final/files.txt
rm -rf final/cbin && mkdir -p final/cbin
"$J8/javac" -J-Xmx6g -nowarn -encoding UTF-8 -source 8 -target 8 -proc:none -Xmaxerrs 100000 -cp "$(cygpath -w compileonly/authlib-1.5.21.jar);$(cygpath -w final/libs/libs-only.jar);$(cygpath -w compileonly/javafx-stub.jar);$(cygpath -w deps/unimixins-mixin-0.3.2.jar);$(cygpath -w deps/asm-9.7.jar);$(cygpath -w deps/asm-tree-9.7.jar)" -d final/cbin @final/files.txt > final/javac.log 2>&1
echo "javac exit $?"
echo "errors: $(grep -c ': error:' final/javac.log)  files with errors: $(grep ': error:' final/javac.log | sed 's/^\(.*\.java\):.*/\1/' | sort -u | wc -l)  / $(wc -l < final/files.txt)"
grep -o 'error: .*' final/javac.log | sed -E 's/(symbol|type|method|variable|class)[: ].*/\1/' | sort | uniq -c | sort -rn | head -15
