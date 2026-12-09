#!/bin/bash
# Regenerates the decompiled source from out/Cheatbreaker-deobf.jar and compiles it against a libraries-only jar.
# usage: tool/build_source.sh   (run from the scratchpad root)
set -e
W="$(pwd)"
CP="$(sed 's#\.\./deps#deps#g; s#;bin#;tool/bin#' tool/cp2.txt)"
J8="/c/Program Files/Eclipse Adoptium/jdk-8.0.432.6-hotspot/bin"
J17="/c/Program Files/Java/jdk-17/bin/java"
rm -rf final && mkdir -p final/cls final/libs
( cd final/cls && "$J8/jar" xf ../../out/Cheatbreaker-deobf.jar net com cbloader jumpscare Start.class )
( cd final/cls && rm -rf com/google com/gtnewhorizon com/gtnewhorizons com/ibm com/jagrosh com/jcraft com/mcpacks com/mojang com/prupe com/sun net/coderbot net/irisshaders net/java cbloader/shaded com/cheatbreaker/shaded )
# classes that cannot be expressed in Java source stay binary (see work/binary_only.txt)
while read c; do [ -n "$c" ] && rm -f "final/cls/$c.class"; done < work/binary_only.txt
find final/cls -name '*.class' | sed 's#^final/cls/##' | sort > final/decompiled-classes.txt
# libraries-only jar: everything except the classes we decompile
python -I tool/libs_jar.py out/Cheatbreaker-deobf.jar final/decompiled-classes.txt final/libs/libs-only.jar
cp -r final/cls final/cls-orig
java -cp "$CP" AddLvt final/cls
java -cp "$CP" AddSig final/cls refbin work/matches5.tsv out/mappings/mappings.csv
java -cp "$CP" Renest final/cls work/switchmap_toplevel.txt
java -Xmx4g -cp "$CP" Dangling final/cls-orig final/libs/libs-only.jar compileonly/authlib-1.5.21.jar compileonly/javafx-stub.jar deps/unimixins-mixin-0.3.2.jar > final/dangling.txt
java -cp "$CP" AddStubs final/cls final/dangling.txt
( cd final && "$J17" -Xmx6g -jar ../tools/vineflower.jar -dgs=1 -log=ERROR -e="$(cygpath -w libs/libs-only.jar)" cls src > decomp.log 2>&1 )
python -I tool/cfr_fallback.py
python -I tool/castfix_loop.py
python -I tool/postfix.py
python -I tool/manual_fixes.py
python -I tool/postfix.py
python -I tool/throwsfix.py
echo "java files: $(find final/src -name '*.java' | wc -l)"
