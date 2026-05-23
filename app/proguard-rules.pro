-keepclassmembers class com.sakina.app.data.user.User { *; }
-keepclassmembers class com.sakina.app.data.mosque.Mosque { *; }
-keepclassmembers class com.sakina.app.data.mosque.Announcement { *; }
-keepclassmembers class com.sakina.app.data.tasbeeh.TasbeehSession { *; }
-keepclassmembers class com.sakina.app.data.prayer.PrayerLog { *; }
-keepclassmembers class com.sakina.app.data.note.Note { *; }
-keepclassmembers class com.sakina.app.data.verification.ImamVerificationRequest { *; }
-keepclassmembers class com.sakina.app.data.admin.AdminAuditLog { *; }
-keep class com.sakina.app.data.user.UserRole { *; }
-keep class com.sakina.app.data.tasbeeh.DhikrType { *; }
-keep class com.sakina.app.data.prayer.PrayerStatus { *; }
-keep class com.sakina.app.data.prayer.Prayer { *; }
-keep class com.sakina.app.data.verification.VerificationStatus { *; }
-keep class com.sakina.app.data.api.** { *; }
-keepclassmembers class com.sakina.app.data.api.** { *; }

-keep class kotlin.Metadata { *; }

-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper
-keepnames class * extends dagger.hilt.android.lifecycle.HiltViewModel
