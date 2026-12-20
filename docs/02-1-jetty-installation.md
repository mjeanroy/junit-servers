##### Installation

[![Maven Central](https://img.shields.io/maven-central/v/com.github.mjeanroy/junit-servers-core)](https://central.sonatype.com/namespace/com.github.mjeanroy)

First of all, you need to add the JUnit-Servers dependency, which is available on [Maven Central](https://central.sonatype.com/search?q=g:com.github.mjeanroy%20junit-servers-jetty).

Starting with version **3.0.0**, you can choose the major Jetty version: just import the right dependency:

{:.table .table-bordered .table-sm}
| Module                        | Container                         | Package                                         | Minimum Java |
|-------------------------------|-----------------------------------|-------------------------------------------------|--------------|
| `junit-servers-jetty-9`       | Jetty 9.4 (`javax.servlet`)       | `com.github.mjeanroy.junit.servers.jetty9`      | 8            |
| `junit-servers-jetty-10`      | Jetty 10 (`javax.servlet`)        | `com.github.mjeanroy.junit.servers.jetty10`     | 11           |
| `junit-servers-jetty-11`      | Jetty 11 (`jakarta.servlet`)      | `com.github.mjeanroy.junit.servers.jetty11`     | 11           |
| `junit-servers-jetty-12`      | Jetty 12, Jakarta EE 10           | `com.github.mjeanroy.junit.servers.jetty12`     | 17           |
| `junit-servers-jetty-12-ee10` | Jetty 12, Jakarta EE 10           | `com.github.mjeanroy.junit.servers.jetty12ee10` | 17           |
| `junit-servers-jetty-12-ee11` | Jetty 12, Jakarta EE 11           | `com.github.mjeanroy.junit.servers.jetty12ee11` | 17           |

Notes:
- The `junit-servers-jetty-12` module has been available since version 3.1.0, and the `junit-servers-jetty-12-ee10` and `junit-servers-jetty-12-ee11` modules since version 3.5.0. `junit-servers-jetty-12` uses the Jakarta EE 10 environment, like `junit-servers-jetty-12-ee10`.
- The `junit-servers-jetty` dependency still exists for backward compatibility and provides Jetty 9 under the hood, but it is deprecated and will be removed in the next major release: use `junit-servers-jetty-9` instead.

If you are using JUnit-Servers **< 3.0.0**, just import `junit-servers-jetty` (it uses Jetty 9 under the hood).

**Maven**

```xml
<dependency>
  <groupId>com.github.mjeanroy</groupId>
  <artifactId>junit-servers-jetty-9</artifactId>
  <!-- <artifactId>junit-servers-jetty-10</artifactId> -->
  <!-- <artifactId>junit-servers-jetty-11</artifactId> -->
  <!-- <artifactId>junit-servers-jetty-12-ee10</artifactId> -->
  <!-- <artifactId>junit-servers-jetty-12-ee11</artifactId> -->
  <version>3.5.2</version>
  <scope>test</scope>
</dependency>
```

**Gradle**

```groovy
testImplementation 'com.github.mjeanroy:junit-servers-jetty-9:3.5.2'
// testImplementation 'com.github.mjeanroy:junit-servers-jetty-10:3.5.2'
// testImplementation 'com.github.mjeanroy:junit-servers-jetty-11:3.5.2'
// testImplementation 'com.github.mjeanroy:junit-servers-jetty-12-ee10:3.5.2'
// testImplementation 'com.github.mjeanroy:junit-servers-jetty-12-ee11:3.5.2'
```

Note that:
- JUnit itself is not brought in by JUnit-Servers: add `junit:junit` (JUnit 4) or `org.junit.jupiter:junit-jupiter` (JUnit Jupiter) to your test dependencies, as usual.
- If you want to use the JUnit-Servers [HTTP client]({{ '/httpclient' | prepend: site.baseurl }}), you also need to add an HTTP client library (such as OkHttp) to your test dependencies.

The Javadoc is available on [javadoc.io](https://javadoc.io/): see, for example, [junit-servers-jetty-12-ee10](https://javadoc.io/doc/com.github.mjeanroy/junit-servers-jetty-12-ee10), and [junit-servers-core](https://javadoc.io/doc/com.github.mjeanroy/junit-servers-core) for the core library.

Once installed, let's see how to use it with:
- [JUnit Jupiter]({{ '/jetty/jupiter' | prepend: site.baseurl }})
- [JUnit 4]({{ '/jetty/junit4' | prepend: site.baseurl }})
