plugins {
  id("standard-conventions")
  id("net.kyori.indra.publishing")
  id("net.kyori.indra.crossdoc")
}

indraCrossdoc {
  baseUrl().set(providers.gradleProperty("javadocPublishRoot"))
  nameBasedDocumentationUrlProvider {
    projectNamePrefix = "adventure-platform-"
  }
}

// The fork publishes to its own registry, without Kyori's signature.
publishing {
  repositories {
    maven {
      name = "fork"
      val base = providers.environmentVariable("PUBLISH_MAVEN_BASE_URL").orElse("https://registry.whereareiam.me/maven")
      val repository = providers.environmentVariable("PUBLISH_MAVEN_REPOSITORY").orElse("packages")
      url = uri("${base.get()}/${repository.get()}")
      credentials {
        username = providers.environmentVariable("PUBLISH_USER").orNull
        password = providers.environmentVariable("PUBLISH_TOKEN").orNull
      }
    }
  }
  publications.configureEach {
    val signature = "sign${name.replaceFirstChar(Char::uppercase)}Publication"
    tasks.withType<Sign>().matching { it.name == signature }.configureEach {
      enabled = false
      signatures.clear()
    }
  }
}

tasks {
  javadoc {
    val options = this.options as StandardJavadocDocletOptions
    exclude("net/kyori/adventure/platform/**/impl/**")
    val client = sourceSets.findByName("client")
    client?.let {
      source(client.allJava)
      classpath += client.output
    }
    val advVersion = libs.versions.adventure.get()
    if (!advVersion.contains("SNAPSHOT")) {
      options.links(
        "https://jd.advntr.dev/api/${advVersion}",
        "https://jd.advntr.dev/key/${advVersion}",
      )
    }
    options.links(
      "https://jd.advntr.dev/platform/api/${libs.versions.adventurePlatform.get()}",
    )
  }
}
