##### Installation

[![Maven Central](https://img.shields.io/maven-central/v/com.github.mjeanroy/junit-servers-core)](https://central.sonatype.com/namespace/com.github.mjeanroy)

First of all, you need to add the JUnit-Servers dependency, which is available on [Maven Central](https://central.sonatype.com/search?q=g:com.github.mjeanroy%20junit-servers-tomcat).

Starting with version **3.0.0**, you can choose the major Tomcat version: just import the right dependency:

{:.table .table-bordered .table-sm}
| Module                    | Container                         | Minimum Java |
|---------------------------|-----------------------------------|--------------|
| `junit-servers-tomcat-8`  | Tomcat 8.5 (`javax.servlet`)      | 8            |
| `junit-servers-tomcat-9`  | Tomcat 9 (`javax.servlet`)        | 8            |
| `junit-servers-tomcat-10` | Tomcat 10.1 (`jakarta.servlet`)   | 11           |
| `junit-servers-tomcat-11` | Tomcat 11 (`jakarta.servlet`)     | 17           |

The `junit-servers-tomcat-11` module has been available since version 3.6.0.

The `junit-servers-tomcat` dependency still exists for backward compatibility and provides Tomcat 8 under the hood, but it is deprecated and will be removed in the next major release: use `junit-servers-tomcat-8` instead.

If you are using JUnit-Servers **< 3.0.0**, just import `junit-servers-tomcat` (it uses Tomcat 8 under the hood).

**Maven**

```xml
<dependency>
  <groupId>com.github.mjeanroy</groupId>
  <artifactId>junit-servers-tomcat-8</artifactId>
  <!-- <artifactId>junit-servers-tomcat-9</artifactId> -->
  <!-- <artifactId>junit-servers-tomcat-10</artifactId> -->
  <!-- <artifactId>junit-servers-tomcat-11</artifactId> -->
  <version>3.6.0</version>
  <scope>test</scope>
</dependency>
```

**Gradle**

```groovy
testImplementation 'com.github.mjeanroy:junit-servers-tomcat-8:3.6.0'
// testImplementation 'com.github.mjeanroy:junit-servers-tomcat-9:3.6.0'
// testImplementation 'com.github.mjeanroy:junit-servers-tomcat-10:3.6.0'
// testImplementation 'com.github.mjeanroy:junit-servers-tomcat-11:3.6.0'
```

Note that:
- JUnit itself is not brought in by JUnit-Servers: add `junit:junit` (JUnit 4) or `org.junit.jupiter:junit-jupiter` (JUnit Jupiter) to your test dependencies, as usual.
- If you want to use the JUnit-Servers [HTTP client]({{ '/httpclient' | prepend: site.baseurl }}), you also need to add an HTTP client library (such as OkHttp) to your test dependencies.

The Javadoc is available on [javadoc.io](https://javadoc.io/): see, for example, [junit-servers-tomcat-9](https://javadoc.io/doc/com.github.mjeanroy/junit-servers-tomcat-9), and [junit-servers-core](https://javadoc.io/doc/com.github.mjeanroy/junit-servers-core) for the core library.

Once installed, let's see how to use it:
- [JUnit Jupiter]({{ '/tomcat/jupiter' | prepend: site.baseurl }})
- [JUnit 4]({{ '/tomcat/junit4' | prepend: site.baseurl }})
