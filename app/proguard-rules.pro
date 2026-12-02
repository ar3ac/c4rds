# Keep generic type signatures and annotations (required by Gson for List<BackupCardDto>)
-keepattributes Signature
-keepattributes *Annotation*

# Keep backup DTO classes, fields, and constructors for Gson serialization/deserialization
-keep class io.github.ar3ac.c4rds.data.backup.BackupCardDto { *; }
-keep class io.github.ar3ac.c4rds.data.backup.BackupDataDto { *; }
