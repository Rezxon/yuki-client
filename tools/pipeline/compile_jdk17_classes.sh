#!/bin/bash
# The original build compiled these classes with a JDK 9+ javac (-target 8): their calls to ByteBuffer/IntBuffer.flip()
# etc. use the covariant JDK 9 descriptors (()Ljava/nio/ByteBuffer;). Recompile them the same way so the rebuilt
# bytecode matches. (On a Java 8 runtime those descriptors would throw NoSuchMethodError - same as the original jar.)
J17="/c/Program Files/Java/jdk-17/bin/javac"
CPW="$(cygpath -w final/cbin);$(cygpath -w compileonly/authlib-1.5.21.jar);$(cygpath -w final/libs/libs-only.jar);$(cygpath -w compileonly/javafx-stub.jar);$(cygpath -w deps/unimixins-mixin-0.3.2.jar)"
"$J17" -nowarn -encoding UTF-8 -source 8 -target 8 -proc:none -Xlint:-options -cp "$CPW" -d final/cbin \
  final/src/com/cheatbreaker/client/custom/FPIcon.java final/src/com/cheatbreaker/client/custom/HudCache.java
echo "jdk17 recompile exit $?"
