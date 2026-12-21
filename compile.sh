#!/bin/bash
export PROJ=`pwd`
export AI="$ANDROID_HOME/platforms/android-22/android.jar"

echo "aapt package -f -m -J $PROJ/src -M $PROJ/AndroidManifest.xml -S $PROJ/res -I $AI"
aapt package -f -m -J $PROJ/src -M $PROJ/AndroidManifest.xml -S $PROJ/res -I $AI
echo "aapt package -f -m -J $PROJ/src -M $PROJ/AndroidManifest.xml -S $PROJ/res -I $AI"
aapt package -f -m -F $PROJ/bin/AFTV-XM.unaligned.apk -M $PROJ/AndroidManifest.xml -S $PROJ/res -A $PROJ/assets -I $AI

rm -rf obj && mkdir -p obj
# javac -d obj -classpath "src:provided/XposedBridgeApi-82.jar" -bootclasspath $AI src/tsynik/xposed/mod/aftv/*.java
javac -source 8 -target 8 -d obj \
  -classpath "src:provided/XposedBridgeApi-82.jar" \
  -bootclasspath $AI \
  src/tsynik/xposed/mod/aftv/*.java

# pack for r8.D8
cd $PROJ/obj && jar cf $PROJ/bin/classes.jar .

cd $PROJ && mkdir -p bin
# dx --dex --output=$PROJ/bin/classes.dex $PROJ/obj
java -cp "$PROJ/provided/r8lib-8.3.21.jar" com.android.tools.r8.D8 \
  --output $PROJ/bin \
  --lib "$PROJ/provided/XposedBridgeApi-82.jar" \
  --lib $AI \
  $PROJ/bin/classes.jar

( cd "$PROJ/bin" && aapt add AFTV-XM.unaligned.apk classes.dex )

zipalign -f 4 $PROJ/bin/AFTV-XM.unaligned.apk $PROJ/bin/AFTV-XM.133t.apk

# SIGN HERE
./sign.sh
