plugins {
    kotlin("multiplatform")
}

val webDistribution by configurations.creating {
    isCanBeConsumed = true
    isCanBeResolved = false
}

artifacts {
    add(webDistribution.name, layout.buildDirectory.dir("dist/js/productionExecutable")) {
        builtBy("jsBrowserDistribution")
    }
}

kotlin {
    js {
        browser {
            commonWebpackConfig {
                outputFileName = "web.js"
            }
        }
        binaries.executable()
    }
    sourceSets {
        jsMain.dependencies {
            implementation("org.jetbrains.kotlin:kotlin-dom-api-compat:2.5.0")
        }
    }
}
