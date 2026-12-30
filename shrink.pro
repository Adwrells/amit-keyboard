# Android starts these two by name, and the Rust bridge looks up its method by name.
-keep class amit.keyboard.Keyboard { <init>(); }
-keep class amit.keyboard.Setup { <init>(); }
-keepclasseswithmembernames class * { native <methods>; }
