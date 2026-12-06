# Projektspezifische R8-Regeln. Hilt, Room und Compose bringen ihre Regeln selbst mit.

# ML Kit findet seine Komponenten per Reflexion über den parameterlosen Konstruktor der
# Registrare. Ohne diese Regel entfernt R8 die Konstruktoren und der Scanner startet nicht.
-keep class * implements com.google.firebase.components.ComponentRegistrar { <init>(); }
-keep class com.google.mlkit.**.*Registrar { <init>(); }
