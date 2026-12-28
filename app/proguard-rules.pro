# The app's own code is kept whole and readable, so crash reports make sense. Shrinking removes unused library code.
-dontobfuscate
-keep class com.example.** { *; }
-keepattributes SourceFile,LineNumberTable
