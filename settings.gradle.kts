pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)  // Hoặc FAIL_ON_PROJECT_REPOS nếu bạn muốn nghiêm ngặt hơn
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "lab7"  // Thay bằng tên dự án của bạn
include(":app")