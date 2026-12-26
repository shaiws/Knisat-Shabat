pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement { repositories { google(); mavenCentral() } }
rootProject.name = "shabbat-times"
include(":core")
if (System.getenv("CORE_ONLY") == null) include(":app", ":ui", ":wear", ":wearui")
