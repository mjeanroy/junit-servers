##### 3.6.0

###### Features

- Add the `junit-servers-tomcat-11` module (Tomcat 11, `jakarta.servlet`, requires Java 17+).

###### Dependencies

- Tomcat 11: 11.0.30

##### 3.5.2

###### Fixes

- Fix the Java module name of the `junit-servers-jetty-12-ee11` module: it is now `com.github.mjeanroy.junit.servers.jetty12ee11` (it was `com.github.mjeanroy.junit.servers.jetty12ee10`, the same name as the `junit-servers-jetty-12-ee10` module).

##### 3.5.1

###### Features

- HTTP client: support repeated query and form parameters with the new `HttpRequest#appendQueryParam` and `HttpRequestBodyFormBuilder#append` methods.

###### Fixes

- Roll back a failed server start (hooks, system properties and server are cleaned up).
- JUnit Jupiter: clear annotated fields on the test instance after each test.
- Apply the `@TestHttpClient` configuration factory to injected fields.
- Support the `AUTO` HTTP client strategy when only a custom `HttpClientProvider` is registered.
- HTTP client: support an empty server path when building request URLs.
- HTTP client: only strip the server path when it matches whole path segments.
- HTTP client: compute cookie max-age in seconds from the `Expires` date.
- HTTP client: decode the Ning AsyncHttpClient response body as UTF-8 when no charset is given.
- Jetty: apply the WEB-INF JAR pattern instead of overwriting the container JAR pattern.
- Jetty: deprecation warnings of the `junit-servers-jetty` module now point to `junit-servers-jetty-9`.
- Tomcat: throw an `IllegalTomcatConfigurationException` when a non-Tomcat configuration is used.
- Stop annotation scanning on cyclic meta-annotations.
- Fix typos in log and exception messages, and in the Javadoc.

###### Dependencies

- Tomcat 9: 9.0.125
- Tomcat 10: 10.1.63

##### 3.5.0

###### Features

- Add the `junit-servers-jetty-12-ee10` module (Jetty 12, Jakarta EE 10).
- Add the `junit-servers-jetty-12-ee11` module (Jetty 12, Jakarta EE 11).

###### Dependencies

- Jetty 12: 12.1.6
- Tomcat 9: 9.0.115
- Tomcat 10: 10.1.52

##### 3.4.0

###### Features

- Jetty: add an option to configure the Jetty temp directory (`withTempDirectory` and `withRandomTempDirectory`).

###### Dependencies

- Jetty 10: 10.0.26
- Jetty 11: 11.0.26
- Jetty 12: 12.0.25
- Tomcat 9: 9.0.108
- Tomcat 10: 10.1.44
- Artifacts are now published to the new Maven Central repository.

##### 3.3.1

###### Fixes

- Jetty: make sure the Jetty base resource points to a valid resource.
- Explicitly declare the servlet API dependency.
- Fix the Java module names of the `junit-servers-jetty-11` and `junit-servers-jetty-12` modules.

###### Dependencies

- Jetty 10: 10.0.24
- Jetty 11: 11.0.24
- Jetty 12: 12.0.15
- Tomcat 9: 9.0.97
- Tomcat 10: 10.1.33

##### 3.3.0

###### Features

- JUnit Jupiter: add the server lifecycle option (`PER_CLASS`, `PER_METHOD` or `GLOBAL`), configurable with the `lifecycle` attribute of the `@JunitServerTest`, `@JettyTest` and `@TomcatTest` annotations, or with the extension constructors.

###### Fixes

- JUnit Jupiter: do not share the extension store namespace between different extension implementations.

###### Dependencies

- Jetty 10: 10.0.23
- Jetty 11: 11.0.23

##### 3.2.0

###### Fixes

- JUnit Jupiter: do not start a new embedded server for each `@Nested` test class.
- Jetty: ensure the Jetty base resource exists before setting it.

###### Dependencies

- Jetty 10: 10.0.22
- Jetty 11: 11.0.22
- Jetty 12: 12.0.12
- Tomcat 8: 8.5.100
- Tomcat 9: 9.0.93
- Tomcat 10: 10.1.28

##### 3.1.1

###### Fixes

- Fix the scope of a test dependency in the `junit-servers-jetty-11` module.

##### 3.1.0

###### Features

- Add the `junit-servers-jetty-12` module (Jetty 12).
- Jetty: add the `dirAllowed` configuration option (`withDirAllowed`).
- HTTP client: `HttpClient` is now `AutoCloseable`, so it can be used with try-with-resources.
- HTTP client: create a builder from an existing `HttpClientConfiguration` instance.

###### Fixes

- Jetty: do not set a `null` Jetty base resource.

###### Dependencies

- Jetty 9: 9.4.53.v20231009
- Jetty 10: 10.0.18
- Jetty 11: 11.0.18
- Tomcat 8: 8.5.96
- Tomcat 9: 9.0.83
- Tomcat 10: 10.1.16

##### 3.0.0

This release allows you to choose the major Jetty/Tomcat version: see the upgrade guides for [Jetty]({{ '/jetty/upgrade' | prepend: site.baseurl }}) and [Tomcat]({{ '/tomcat/upgrade' | prepend: site.baseurl }}).

###### Features

- Add the `junit-servers-jetty-9`, `junit-servers-jetty-10` and `junit-servers-jetty-11` modules.
- Add the `junit-servers-tomcat-8`, `junit-servers-tomcat-9` and `junit-servers-tomcat-10` modules.
- Support the `jakarta.servlet` API (Jetty 11 and Tomcat 10).
- The `junit-servers-jetty` and `junit-servers-tomcat` modules are now deprecated.

###### Breaking changes

- `EmbeddedServer#getServletContext()` now returns an `Object`.
- `Hook#onStarted` now receives the servlet context as an `Object`.

###### Fixes

- Tomcat: fix the default context path.
- Tomcat: redirect Tomcat logs to SLF4J.
- Remove the servlet API dependency from the core module.

##### 2.1.1

###### Fixes

- Tomcat: fix the default context path.

##### 2.1.0

###### Features

- HTTP client: allow a request body with `DELETE` requests.

##### 2.0.1

###### Fixes

- HTTP client: fix an OkHttp response leak.
- HTTP client: improve content-type detection (especially on macOS).
- `HttpRequestBodies` is now immutable.

##### 2.0.0

- Java 8 is now required (Java 7 support has been removed).
- Upgrade Jetty (9.4.21) and Tomcat (8.5.46).

##### 1.0.0

- Remove the deprecated APIs (see the 0.9.0 release notes below):
  - `com.github.mjeanroy.junit.servers.runner.JunitServerRunner`
  - `com.github.mjeanroy.junit.servers.rules.ServerRule`, `com.github.mjeanroy.junit.servers.rules.JettyServerRule` and `com.github.mjeanroy.junit.servers.rules.TomcatServerRule`
  - `com.github.mjeanroy.junit.servers.utils.AbstractJettyTest` and `com.github.mjeanroy.junit.servers.utils.AbstractTomcatTest`
  - The JUnit 4 classes previously available in the `com.github.mjeanroy.junit.servers.jetty` and `com.github.mjeanroy.junit.servers.tomcat` packages (moved to the `junit4` sub-packages).
  - Deprecated methods of the configuration and HTTP client APIs.

##### 0.13.0

###### Features

- HTTP client: add an option to provide a custom `HttpClient` implementation using the standard service provider interface (`HttpClientProvider`).
- HTTP client: add an option to customize the HTTP client with the `@TestHttpClient` annotation (`strategy` and `configuration` attributes).

##### 0.12.0

###### Features

- HTTP client: implement multipart requests, including file uploads.
- JUnit Jupiter: introduce the `@JettyTest` and `@TomcatTest` annotations.
- Introduce the `@JettyConfiguration` and `@TomcatConfiguration` annotations.
- Fail fast if several configurations are found when starting the server.
- Add some logs.

##### 0.11.0

- Add automatic module names (for Java 9 modules); the following module names are used:
  - For `junit-servers-core`: `com.github.mjeanroy.junit.servers.core`
  - For `junit-servers-jetty`: `com.github.mjeanroy.junit.servers.jetty`
  - For `junit-servers-tomcat`: `com.github.mjeanroy.junit.servers.tomcat`
- Fix a bug when the JUnit Jupiter extension was used with `@RegisterExtension` but was not declared as `static`.

##### 0.10.0

- Add JUnit Jupiter integration through the `JunitServerExtension`.

##### 0.9.0

- In order to prepare for the JUnit Jupiter extension, the JUnit 4 APIs have been moved
  to a dedicated package, and the old classes have been deprecated. You can continue to use them,
  but they will be removed in a future release (they have been removed in 1.0.0). The documentation is up to date, and the Javadoc
  explains what to use instead of the deprecated classes.

The following changes should be applied:
  - Replace `com.github.mjeanroy.junit.servers.runner.JunitServerRunner` with `com.github.mjeanroy.junit.servers.junit4.JunitServerRunner`.

  - Replace `com.github.mjeanroy.junit.servers.rules.JettyServerRule` with `com.github.mjeanroy.junit.servers.jetty.junit4.JettyServerJunit4Rule`.
  - Replace `com.github.mjeanroy.junit.servers.jetty.JettyServerJunit4Runner` with `com.github.mjeanroy.junit.servers.jetty.junit4.JettyServerJunit4Runner`.
  - Replace `com.github.mjeanroy.junit.servers.utils.AbstractJettyTest` with `com.github.mjeanroy.junit.servers.jetty.junit4.AbstractJettyJunit4Test`.

  - Replace `com.github.mjeanroy.junit.servers.rules.TomcatServerRule` with `com.github.mjeanroy.junit.servers.tomcat.junit4.TomcatServerJunit4Rule`.
  - Replace `com.github.mjeanroy.junit.servers.tomcat.TomcatServerJunit4Runner` with `com.github.mjeanroy.junit.servers.tomcat.junit4.TomcatServerJunit4Runner`.
  - Replace `com.github.mjeanroy.junit.servers.utils.AbstractTomcatTest` with `com.github.mjeanroy.junit.servers.tomcat.junit4.AbstractTomcatJunit4Test`.

##### 0.8.0

- The server implementation detection now uses the Service Provider API available in the JDK: it should now be
  easier for anyone to implement and use a custom implementation (instead of Jetty/Tomcat).
- Introduce `com.github.mjeanroy.junit.servers.jetty.JettyServerJunit4Runner` to be able to force
  jetty without using the service provider API.
- Introduce `com.github.mjeanroy.junit.servers.tomcat.TomcatServerJunit4Runner` to be able to force
  tomcat without using the service provider API.
- Some internal refactoring in order to prepare the future JUnit Jupiter extension.

##### 0.7.0

- Add compatibility with Java 9: some methods have been deprecated, as supporting them with Java 9 was
  impossible (due to changes in the classloader API).
- Various dependency updates, mainly used in unit tests.

##### 0.6.1

###### Core

- In version 0.6.0, visibility of method `EmbeddedTomcat#createContext` went from `protected` to `private`. This was a breaking change and it has been reverted (see [issue #7](https://github.com/mjeanroy/junit-servers/issues/7)). The method has been deprecated since visibility may be changed to private again (as it should have been at the beginning). If this is a problem, please [submit an issue](https://github.com/mjeanroy/junit-servers/issues) to discuss it.

- Method `AbstractConfigurationBuilder#withParentClasspath(Class<?> baseClass, FileFilter filter)` (introduced in 0.5.0) has been deprecated. With JDK9, the application classloader does not inherit from `URLClassLoader`, so it becomes (almost) impossible to derive a new `URLClassLoader` from it by filtering some classpath entries. This method has been deprecated as it will become useless once JDK9 compatibility is implemented. If this is a problem, please [submit an issue](https://github.com/mjeanroy/junit-servers/issues) to discuss it.

##### 0.6.0

###### Features

- Servers
  - [#ba89a9a](https://github.com/mjeanroy/junit-servers/commit/ba89a9a2ad94c9c5426485c656a25a1dfdc1ebfd) Allow preserving the tomcat base directory on server stop (thanks [@grzegorzt](https://github.com/grzegorzt)!).

- Http Client
  - [#b14749f](https://github.com/mjeanroy/junit-servers/commit/b14749f5fb4e7f8fa1d90b423b7887bc29d518b7) Support new [AsyncHttpClient](https://github.com/AsyncHttpClient/async-http-client) version.
  - [#5de640b](https://github.com/mjeanroy/junit-servers/commit/5de640b979aabeaea1950272e98fa39b5b7aebc1) Support [OkHttp](http://square.github.io/okhttp/).
  - [#f5afdd7](https://github.com/mjeanroy/junit-servers/commit/f5afdd7e7efc23f129dbf0533fb87f859b26fdc3) Support HTTP `PATCH` method.
  - [#13d68d3](https://github.com/mjeanroy/junit-servers/commit/13d68d3908d245dc9377f755b3665e5fcbe048ec) Support HTTP `HEAD` method.
  - [#7021d49](https://github.com/mjeanroy/junit-servers/commit/7021d49a7ed65d6bfa9a4ca90b0d5ba8a0c3c6ab) Rules can create HTTP client.

###### Fix

- Servers
  - [#114c17c](https://github.com/mjeanroy/junit-servers/commit/114c17ce8121d0e8ded39c95c1db33289a7e0708) Rules now inherit from JUnit `ExternalResource`.

- Http Client
  - [#d09f732](https://github.com/mjeanroy/junit-servers/commit/d09f732f86679f4103ca98904ddc3c4c1ba52995) Ensure HTTP parameters can have empty values.
  - [#e58e4c3](https://github.com/mjeanroy/junit-servers/commit/e58e4c3c4d3f768a89ccab11dc5d97edbbf2cd50) Ensure form parameters are URL encoded.
  - [#7b57536](https://github.com/mjeanroy/junit-servers/commit/7b57536937d27fa1ad18dfaa465e7016bc4aa900) Ensure URL path is URL encoded.
  - [#08f75e9](https://github.com/mjeanroy/junit-servers/commit/08f75e9e174bca0b0d52ae461dc3d37b3eac2193) Ensure URL query parameters are URL encoded.

###### Core

- Ensure JDK7 compatibility with `animal-sniffer-maven-plugin`.
- Various maven plugin updates.
- Improve Javadocs.

##### 0.5.0

###### Features

- Add new options to the server configuration builder (see [#6a9015e](https://github.com/mjeanroy/junit-servers/commit/6a9015ef17d3304e1f3a1a10e70a55670650ff46)).
  - Add `withOverrideDescriptor` to allow overriding the path to the `web.xml` file.
  - Add `withParentClasspath` to allow overriding the parent classpath of the deployed webapp (may be useful to add JARs from a directory).

###### Fix
- Add missing default configuration for embedded jetty (see [#8ec08d9](https://github.com/mjeanroy/junit-servers/commit/8ec08d910f99624f5b6c953c1898706e6ce337d7)).
  - Add `WebInfConfiguration`.
  - Add `MetaInfConfiguration`.

###### Core

- Various dependency updates:
  - Embedded tomcat: 8.0.17 to 8.0.44
  - Test dependencies (commons-lang3, spring).
  - Dev dependencies (apache http-client, ning async-http-client).
- Maven plugin updates.
- Add continuous integration on Travis CI.
