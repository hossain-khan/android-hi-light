# ==============================================================================
# Snippet — ProGuard / R8 Rules for Release Builds
# ==============================================================================

# --- Line numbers and stack trace preservation ---
# Preserve line number information and file attributes to enable symbolication
# of production crash reports using mapping.txt.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# --- Material / Compose ---
# Jetpack Compose and Material 3 supply consumer ProGuard rules via their AARs.
# Compose compiler handles runtime skipping and stability annotations at compile time.

# --- Metro Dependency Injection ---
# Metro operates via a Kotlin compiler plugin (FIR) and generates direct Kotlin code
# for graph bindings, factories, and providers without runtime reflection.
# Metro runtime rules (stripping @ComptimeOnly) are supplied via dev.zacsweers.metro:runtime-jvm.

# --- Slack Circuit ---
# Circuit UI and Presenters are wired via Metro compile-time code generation (@CircuitInject).
# Consumer rules from circuit-codegen-annotations-android and circuit-serialization-android
# preserve necessary annotation metadata.

# --- AndroidX Room ---
# Room database implementations and DAOs are generated at compile time.
# androidx.room:room-runtime automatically bundles rules to keep RoomDatabase subclasses.

# --- Kotlinx Serialization ---
# Consumer rules from org.jetbrains.kotlinx:kotlinx-serialization-core-jvm
# (kotlinx-serialization-r8.pro) retain generated serializers and companion methods.

# --- OkHttp & Networking ---
# okhttp3 and retrofit2 supply consumer ProGuard rules out of the box.