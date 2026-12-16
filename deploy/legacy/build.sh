set -euo pipefail
AUTHOR="carunodev @stfu"
qt="$QT_ROOT_PATH/android_arm64_v8a"
temp=$(mktemp -d)
curl -fsSL --retry 3 https://repo.maven.apache.org/maven2/org/ow2/asm/asm/9.7.1/asm-9.7.1.jar -o "$temp/asm.jar"
echo "8cadd43ac5eb6d09de05faecca38b917a040bb9139c7edeb4cc81c740b713281  $temp/asm.jar" | sha256sum -c -
javac -cp "$temp/asm.jar" -d "$temp" deploy/legacy/LegacyQt.java
jar=$(find "$qt" -name Qt6Android.jar -print -quit)
java -cp "$temp:$temp/asm.jar" LegacyQt "$jar"
"$ANDROID_NDK_ROOT/toolchains/llvm/prebuilt/linux-x86_64/bin/aarch64-linux-android26-clang" -shared -fPIC deploy/legacy/entropy.c -o "$LEGACY_ENTROPY_LIB"
python deploy/legacy/qtcore.py "$qt/lib/libQt6Core_arm64-v8a.so"
bash deploy/build.sh -t android --abi arm64-v8a --apk
"$ANDROID_HOME/build-tools/36.0.0/aapt" dump badging deploy/build/client/android-build/AmneziaVPN.apk > "$temp/metadata"
grep -Fx "sdkVersion:'26'" "$temp/metadata"
