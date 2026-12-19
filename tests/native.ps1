$ErrorActionPreference="Stop"
$PSNativeCommandUseErrorActionPreference=$true
Push-Location "$PSScriptRoot/.."
try {
    ./tests/check.ps1
    $id=[guid]::NewGuid().ToString("N")
    rustc native/core.rs --emit=obj --crate-type=lib -C panic=abort -C opt-level=s -o "out/$id.obj"
    & "$(rustc --print sysroot)/lib/rustlib/x86_64-pc-windows-msvc/bin/rust-lld.exe" -flavor link /dll /noentry /nodefaultlib /export:amit_basic "/out:out/$id.dll" "out/$id.obj"
    Add-Type -TypeDefinition @"
using System;
using System.Runtime.InteropServices;
public static class Test$id {
    [DllImport(@"$PWD/out/$id.dll")]
    static extern UIntPtr amit_basic(byte[] input, UIntPtr length, [Out] char[] output);
    public static void Compare(string[] lines) {
        if(lines.Length!=25000) throw new Exception("Missing fixtures");
        foreach(string line in lines) {
            var pair=line.Split(' ');
            var input=System.Text.Encoding.ASCII.GetBytes(pair[0]);
            var output=new char[192];
            var n=amit_basic(input,(UIntPtr)input.Length,output);
            if(new string(output,0,(int)n)!=pair[1]) throw new Exception("Mismatch "+pair[0]);
        }
    }
}
"@.Replace("[Out] char[]","[Out,MarshalAs(UnmanagedType.LPArray, ArraySubType=UnmanagedType.U2)] char[]")
    $type="Test$id" -as [type]
    $lines=& "$env:JAVA_HOME/bin/java" "-Dfile.encoding=UTF-8" -cp out amit.keyboard.NativeChecks
    $type::Compare($lines)
    "PASS 25000 Windows Rust/Java comparisons"
} finally {Pop-Location}
