# Junit-Servers

[![Build & Test](https://github.com/mjeanroy/junit-servers/actions/workflows/build.yml/badge.svg)](https://github.com/mjeanroy/junit-servers/actions/workflows/build.yml)
[![Maven Central](https://img.shields.io/maven-central/v/com.github.mjeanroy/junit-servers-core)](https://central.sonatype.com/namespace/com.github.mjeanroy)

A simple library to start and stop an embedded servlet container (Jetty or Tomcat) in your JUnit tests,
with support for both JUnit 4 (runner and rule) and JUnit Jupiter (JUnit 5 extension).

[Documentation](https://mjeanroy.github.io/junit-servers/) -
[Javadoc](https://javadoc.io/doc/com.github.mjeanroy/junit-servers-core) -
[Changelog](https://mjeanroy.github.io/junit-servers/changelogs)

## Installation

Pick the module that matches your container and add it with the `test` scope:

| Module                        | Container                     | Minimum Java |
|-------------------------------|-------------------------------|--------------|
| `junit-servers-jetty-9`       | Jetty 9.4 (`javax.servlet`)   | 8            |
| `junit-servers-jetty-10`      | Jetty 10 (`javax.servlet`)    | 11           |
| `junit-servers-jetty-11`      | Jetty 11 (`jakarta.servlet`)  | 11           |
| `junit-servers-jetty-12-ee10` | Jetty 12, Jakarta EE 10       | 17           |
| `junit-servers-jetty-12-ee11` | Jetty 12, Jakarta EE 11       | 17           |
| `junit-servers-tomcat-8`      | Tomcat 8.5 (`javax.servlet`)  | 8            |
| `junit-servers-tomcat-9`      | Tomcat 9 (`javax.servlet`)    | 8            |
| `junit-servers-tomcat-10`     | Tomcat 10.1 (`jakarta.servlet`) | 11           |
| `junit-servers-tomcat-11`     | Tomcat 11 (`jakarta.servlet`) | 17           |

`junit-servers-jetty-12` uses the Jakarta EE 10 environment, like `junit-servers-jetty-12-ee10`.
The `junit-servers-jetty` and `junit-servers-tomcat` modules are deprecated and will be removed in the next major
release: use `junit-servers-jetty-9` and `junit-servers-tomcat-8` instead.

For example, with Maven:

```xml
<dependency>
  <groupId>com.github.mjeanroy</groupId>
  <artifactId>junit-servers-jetty-12-ee10</artifactId>
  <version>3.6.0</version>
  <scope>test</scope>
</dependency>
```

JUnit itself is not brought in by junit-servers: add `junit:junit` (JUnit 4) or `org.junit.jupiter:junit-jupiter`
(JUnit Jupiter) to your test dependencies, as usual.

### HTTP client

junit-servers provides an `HttpClient` to send requests to the embedded server, but it does not ship an HTTP library:
add **one** of the following to your test dependencies, otherwise an `UnsupportedOperationException` is thrown when
the client is created.

When several are available, the first one found in this order is used:

1. [OkHttp](https://square.github.io/okhttp/) (`com.squareup.okhttp3:okhttp-jvm`, or `com.squareup.okhttp3:okhttp` for OkHttp 4)
2. [AsyncHttpClient](https://github.com/AsyncHttpClient/async-http-client) (`org.asynchttpclient:async-http-client`)
3. Ning AsyncHttpClient (`com.ning:async-http-client`)
4. [Apache HttpClient 4](https://hc.apache.org/) (`org.apache.httpcomponents:httpclient`)

A custom `HttpClientProvider` registered with the standard `ServiceLoader` mechanism takes precedence over all of them.

```xml
<dependency>
  <groupId>com.squareup.okhttp3</groupId>
  <artifactId>okhttp-jvm</artifactId>
  <version>5.5.1</version>
  <scope>test</scope>
</dependency>
```

## Getting started

By default, the embedded server:

- starts on a random free port,
- serves the webapp located in `src/main/webapp` (relative to the working directory),
- uses `/` as context path.

The server is started once before the tests of the class run, and stopped once they are done.

### JUnit Jupiter

```java
import com.github.mjeanroy.junit.servers.client.HttpClient;
import com.github.mjeanroy.junit.servers.client.HttpResponse;
import com.github.mjeanroy.junit.servers.jetty12ee10.EmbeddedJetty;
import com.github.mjeanroy.junit.servers.jetty12ee10.jupiter.JettyTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@JettyTest
class IndexTest {

  @Test
  void it_should_have_an_index(HttpClient client, EmbeddedJetty jetty) {
    HttpResponse response = client.prepareGet("/").execute();
    assertEquals(200, response.status());
  }
}
```

Each module provides its own annotation and extension (for example `@TomcatTest` / `TomcatServerExtension` in
`junit-servers-tomcat-10`). The generic `@JunitServerTest` annotation (or `JunitServerExtension`) also works and
picks the container available on the classpath.

### JUnit 4

With a runner (or by extending `AbstractJettyJunit4Test` / `AbstractTomcatJunit4Test`):

```java
import com.github.mjeanroy.junit.servers.annotations.TestHttpClient;
import com.github.mjeanroy.junit.servers.annotations.TestServer;
import com.github.mjeanroy.junit.servers.client.HttpClient;
import com.github.mjeanroy.junit.servers.jetty9.EmbeddedJetty;
import com.github.mjeanroy.junit.servers.jetty9.junit4.JettyServerJunit4Runner;
import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertEquals;

@RunWith(JettyServerJunit4Runner.class)
public class IndexTest {

  @TestServer
  private EmbeddedJetty jetty;

  @TestHttpClient
  private HttpClient client;

  @Test
  public void it_should_have_an_index() {
    assertEquals(200, client.prepareGet("/").execute().status());
  }
}
```

Or with a rule:

```java
import com.github.mjeanroy.junit.servers.jetty9.junit4.JettyServerJunit4Rule;
import org.junit.ClassRule;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class IndexTest {

  @ClassRule
  public static JettyServerJunit4Rule rule = new JettyServerJunit4Rule();

  @Test
  public void it_should_have_an_index() {
    assertEquals(200, rule.getClient().prepareGet("/").execute().status());
  }
}
```

### Custom configuration

Use `@TestServerConfiguration` on a static field (or static method) to customize the server:

```java
import com.github.mjeanroy.junit.servers.annotations.TestServerConfiguration;
import com.github.mjeanroy.junit.servers.jetty.EmbeddedJettyConfiguration;
import com.github.mjeanroy.junit.servers.jetty12ee10.jupiter.JettyTest;

@JettyTest
class IndexTest {

  @TestServerConfiguration
  static EmbeddedJettyConfiguration configuration = EmbeddedJettyConfiguration.builder()
    .withPort(8080)
    .withPath("/app")
    .withWebapp("src/main/webapp")
    .build();

  // ...
}
```

For Tomcat, use `EmbeddedTomcatConfiguration.builder()` instead.

More examples are available in the [samples](junit-servers-samples) and in the
[documentation](https://mjeanroy.github.io/junit-servers/).

## Building

The project is built with the Maven wrapper:

```sh
./mvnw clean install
```

The modules that are built depend on the JDK used: Jetty 10/11 and Tomcat 10 modules require JDK 11+, and
Jetty 12 and Tomcat 11 modules require JDK 17+.

## License

MIT License (MIT)

## Contributing

Thanks to [@skjolber](https://github.com/skjolber) for his [contribution](https://github.com/mjeanroy/junit-servers/pull/4)!

If you find a bug or think something is missing, feel free to open an issue or submit a pull request.
