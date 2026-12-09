#!/bin/bash
# Full pipeline: remap -> verify -> decompile/fix source -> compile -> rebuild jar from source -> compare + link check.
# usage: bash tool/finalize.sh   (run from the scratchpad root)
set -e
CP="$(sed 's#\.\./deps#deps#g; s#;bin#;tool/bin#' tool/cp2.txt)"
J8="/c/Program Files/Eclipse Adoptium/jdk-8.0.432.6-hotspot/bin"
echo "== remap"
java -Xmx8g -cp "$CP" Remap in "work/matches5.tsv;work/matches6.tsv" "refbin;libref|mcpbin;refcb;libref" mcp out/Cheatbreaker-deobf.jar out/mappings "C:/Users/suisei/Desktop/Cheatbreaker.jar" mcpbin work/class_overrides.tsv work/source_names.tsv > out/remap.log 2>&1
tail -3 out/remap.log
echo "== verify"
( cd out && java -Xmx8g -cp "$(echo "$CP" | sed 's#\(^\|;\)\([^;:/][^;:]*\)#\1../\2#g')" Verify "C:/Users/suisei/Desktop/Cheatbreaker.jar" Cheatbreaker-deobf.jar mappings/mappings.csv cbloader/CBAgent 'cbloader/CBAgent$1' cbloader/hooks/HookTransformer FPNav FPDedupe HiddenUi 'com/sun/proxy/$Proxy1' 'com/sun/proxy/$Proxy2' > verify.txt 2>&1 ) || true
tail -4 out/verify.txt
echo "== source"
bash tool/build_source.sh > build.log 2>&1
grep -E "throwsfix:|java files" build.log
echo "== compile"
bash tool/compile_source.sh
bash tool/compile_jdk17_classes.sh
echo "== rebuild"
java -Xmx6g -cp "$CP" Rebuild out/Cheatbreaker-deobf.jar final/cbin final/decompiled-classes.txt final/Cheatbreaker-rebuilt.jar final/rebuild-report.txt
echo "== narrowing check (decompiler byte/short/char locals that were ints)"
java -cp "$CP" NarrowCheck out/Cheatbreaker-deobf.jar final/Cheatbreaker-rebuilt.jar final/decompiled-classes.txt > final/narrow-check.txt; tail -1 final/narrow-check.txt
rm -f final/narrowfix.log; python -I tool/narrowfix.py final/narrow-check.txt
bash tool/compile_source.sh
bash tool/compile_jdk17_classes.sh
java -Xmx6g -cp "$CP" Rebuild out/Cheatbreaker-deobf.jar final/cbin final/decompiled-classes.txt final/Cheatbreaker-rebuilt.jar final/rebuild-report.txt
java -cp "$CP" NarrowCheck out/Cheatbreaker-deobf.jar final/Cheatbreaker-rebuilt.jar final/decompiled-classes.txt > final/narrow-check-after.txt; tail -1 final/narrow-check-after.txt
echo "== varargs check (explicit typed arrays the decompiler collapsed into varargs)"
java -Xmx4g -cp "$CP" CallCheck out/Cheatbreaker-deobf.jar final/Cheatbreaker-rebuilt.jar final/decompiled-classes.txt final/call-check-before-varargs.txt
java -Xmx4g -cp "$CP" VarargScan out/Cheatbreaker-deobf.jar final/decompiled-classes.txt final/vararg-sites.tsv
rm -f final/varargfix.log; python -I tool/varargfix.py final/vararg-sites.tsv final/call-check-before-varargs.txt
bash tool/compile_source.sh
bash tool/compile_jdk17_classes.sh
java -Xmx6g -cp "$CP" Rebuild out/Cheatbreaker-deobf.jar final/cbin final/decompiled-classes.txt final/Cheatbreaker-rebuilt.jar final/rebuild-report.txt
java -cp "$CP" NarrowCheck out/Cheatbreaker-deobf.jar final/Cheatbreaker-rebuilt.jar final/decompiled-classes.txt > final/narrow-check-after.txt; tail -1 final/narrow-check-after.txt
echo "== call/field/constant check"
java -Xmx4g -cp "$CP" CallCheck out/Cheatbreaker-deobf.jar final/Cheatbreaker-rebuilt.jar final/decompiled-classes.txt final/call-check.txt
echo "== arithmetic check"
java -Xmx4g -cp "$CP" OpCheck out/Cheatbreaker-deobf.jar final/Cheatbreaker-rebuilt.jar final/decompiled-classes.txt final/op-check.txt
echo "== link check"
for j in deobf:out/Cheatbreaker-deobf.jar rebuilt:final/Cheatbreaker-rebuilt.jar; do "$J8/java" -Xmx6g -cp "$CP" LinkCheck final/link-${j%%:*}.txt ${j#*:}; done
diff final/link-deobf.txt final/link-rebuilt.txt > final/link-diff.txt || true
echo "link diff: only-in-deobf $(grep -c '^<' final/link-diff.txt), only-in-rebuilt $(grep -c '^>' final/link-diff.txt)"
sha1sum out/Cheatbreaker-deobf.jar final/Cheatbreaker-rebuilt.jar
