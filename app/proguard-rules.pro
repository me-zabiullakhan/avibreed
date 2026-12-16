# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Preserve line numbers for Play Console deobfuscation while hiding original filenames.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve annotations and generic signatures used by Firebase Firestore models.
-keepattributes Signature,InnerClasses,EnclosingMethod,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,RuntimeVisibleTypeAnnotations
-keepclassmembers class * {
    @com.google.firebase.firestore.DocumentId <fields>;
    @com.google.firebase.firestore.ServerTimestamp <fields>;
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.Exclude <fields>;
}

# Preserve Firestore POJO/Kotlin data models, no-arg constructors, and fields for snapshot deserialization.
-keep class com.example.data.model.** { *; }
-keep @com.google.firebase.firestore.IgnoreExtraProperties class * { *; }

# Room generates *_Impl subclasses (e.g., WorkManager's WorkDatabase_Impl) instantiated via reflection
# during androidx.startup.InitializationProvider on app launch. Keep no-arg constructors intact.
-keep class * extends androidx.room.RoomDatabase {
    public <init>();
}

# Preserve gRPC & OkHttp service providers loaded reflectively / via ServiceLoader by Cloud Firestore.
-keep class * extends io.grpc.ManagedChannelProvider {
    public <init>();
    public *;
}
-keep class * extends io.grpc.NameResolverProvider {
    public <init>();
    public *;
}
-keep class * extends io.grpc.LoadBalancerProvider {
    public <init>();
    public *;
}
-keep class io.grpc.okhttp.OkHttpChannelProvider { *; }
-keep class io.grpc.internal.DnsNameResolverProvider { *; }
-keep class io.grpc.internal.PickFirstLoadBalancerProvider { *; }
-keepclassmembers class * extends io.grpc.ManagedChannelBuilder {
    public *;
}
-dontwarn io.grpc.**
-dontwarn javax.naming.**
-dontwarn javax.annotation.**
-dontwarn org.codehaus.mojo.animal_sniffer.**

# Preserve Firebase App Check public entry points and provider factories.
-keep class com.google.firebase.appcheck.FirebaseAppCheck { *; }
-keep class com.google.firebase.appcheck.AppCheckProviderFactory { *; }
-keep class com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory { *; }
-keep class com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory { *; }

# Credential Manager & Google Identity reflection and provider instantiation
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# WorkManager background runtime reflection (used by AdMob initialization)
-keep class androidx.work.impl.** { *; }
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Google Play In-App Updates
-keep class com.google.android.play.core.appupdate.** { *; }
-keep class com.google.android.play.core.install.** { *; }

# Google Play Billing Client
-keep class com.android.billingclient.api.** { *; }


