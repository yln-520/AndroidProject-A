pluginManagement {
    repositories {
        // 阿里云镜像优先（加速插件下载）
        maven { url = uri("https://maven.aliyun.com/repository/gradle-plugin") }
        maven { url = uri("https://maven.aliyun.com/repository/public") }
        // 官方仓库兜底
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // 阿里云镜像优先（加速依赖下载）
        maven { url = uri("https://maven.aliyun.com/repository/google") }
        maven { url = uri("https://maven.aliyun.com/repository/central") }
        maven { url = uri("https://maven.aliyun.com/repository/public") }
        // 第三方库仓库（图片选择器等需要）
        maven { url = uri("https://jitpack.io") }
        // 官方仓库兜底
        google()
        mavenCentral()
    }
}
rootProject.name = "finance"
include(":app")