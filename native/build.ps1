param($Sdk, $Work)
$ErrorActionPreference='Stop'
$ndk = if ($env:ANDROID_NDK_HOME) { $env:ANDROID_NDK_HOME } else { "$Sdk/ndk/android-ndk-r30" }
$clang="$ndk/toolchains/llvm/prebuilt/windows-x86_64/bin/clang.exe"
foreach ($pair in 'arm64-v8a aarch64-linux-android','armeabi-v7a armv7-linux-androideabi','x86 i686-linux-android','x86_64 x86_64-linux-android') {
    $abi,$target=$pair.Split(' ')
    $dir=New-Item -Type Directory "$Work/lib/$abi"
    $triple=$target.Replace('armv7-','armv7a-')
    & rustc native/core.rs --crate-type=lib --emit=obj --target $target -C panic=abort -C opt-level=s -C relocation-model=pic -o "$Work/core.o"
    if ($LASTEXITCODE) { throw "Rust failed for $target" }
    & $clang "--target=${triple}26" -fPIC -Os -shared native/bridge.c "$Work/core.o" '-Wl,--gc-sections,-z,max-page-size=16384,-z,defs,-soname,libamit.so,-s' -o "$dir/libamit.so"
    if ($LASTEXITCODE) { throw "Link failed for $target" }
}
