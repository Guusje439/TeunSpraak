# TeunSpraak ProGuard / R8 Rules
# Preserve kotlinx.serialization generated serializers and models for JSON persistence & Web API

-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.guusje.teun_spraak.model.**$$serializer { *; }
-keepclassmembers class com.guusje.teun_spraak.model.** {
    *** Companion;
}
-keepclasseswithmembers class com.guusje.teun_spraak.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.guusje.teun_spraak.data.**$$serializer { *; }
-keepclassmembers class com.guusje.teun_spraak.data.** {
    *** Companion;
}
-keepclasseswithmembers class com.guusje.teun_spraak.data.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.guusje.teun_spraak.web.**$$serializer { *; }
-keepclassmembers class com.guusje.teun_spraak.web.** {
    *** Companion;
}
-keepclasseswithmembers class com.guusje.teun_spraak.web.** {
    kotlinx.serialization.KSerializer serializer(...);
}
