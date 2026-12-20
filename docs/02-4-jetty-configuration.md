##### Configuration

The following options can be customized:

{:.table .table-bordered .table-sm}
|                       | Builder method                                    | Description                                                                                                  | Default             |
|-----------------------|---------------------------------------------------|--------------------------------------------------------------------------------------------------------------|---------------------|
| Port                  | `withPort`                                        | The port used by the embedded server (`0` means a random port).                                              | Random.             |
| Path                  | `withPath`                                        | The context path.                                                                                            | `/`                 |
| Webapp                | `withWebapp`                                      | The webapp path (relative to the working directory).                                                         | `src/main/webapp`   |
| Classpath             | `withClasspath`                                   | Additional classpath entry (such as the compiled classes directory).                                         | `.`                 |
| Hooks                 | `withHook`                                        | Server lifecycle hooks (see [hooks]({{ '/jetty/hooks' | prepend: site.baseurl }})).                          | Empty list.         |
| Properties            | `withProperty`                                    | System properties set before starting the server and restored after shutdown.                                | Empty list.         |
| Parent classpath      | `withParentClassLoader`, `withParentClasspath`    | Override the parent classloader of the deployed application.                                                 | `null`              |
| Descriptor            | `withOverrideDescriptor`                          | Path to a custom `web.xml`.                                                                                  | `null`              |
| Stop timeout          | `withStopTimeout`                                 | The graceful stop timeout (in milliseconds).                                                                 | `30000`             |
| Stop at shutdown      | `enableStopAtShutdown`, `disableStopAtShutdown`   | Stop the server when the JVM shuts down.                                                                     | `true`              |
| Base resource         | `withBaseResource`                                | The Jetty base resource (contains the static resources). If `null`, the webapp path is used.                 | `null`              |
| Container JAR pattern | `withContainerJarPattern`                         | The pattern selecting which parts of the container classpath are scanned.                                    | `.*\.jar` (Java 9+) |
| WEB-INF JAR pattern   | `withWebInfJarPattern`                            | The pattern selecting which JARs of the `WEB-INF/lib` directory are scanned.                                 | `null`              |
| Directory listing     | `withDirAllowed`                                  | Return a directory listing when no welcome file is found (otherwise, a 403 response is returned).            | `true`              |
| Temp directory        | `withTempDirectory`, `withRandomTempDirectory`    | The Jetty temp directory (`withRandomTempDirectory` creates a random directory inside `java.io.tmpdir`).     | `./jsp`             |

Here is an example (using the [JUnit Jupiter](https://junit.org/junit5/docs/current/user-guide/) API) that registers an extension using a configuration object:

```java
import com.github.mjeanroy.junit.servers.jetty.EmbeddedJettyConfiguration;
import com.github.mjeanroy.junit.servers.jupiter.JunitServerExtension;

import org.junit.jupiter.api.extension.RegisterExtension;

class MyTest {

  private static final EmbeddedJettyConfiguration configuration = EmbeddedJettyConfiguration.builder()
    .withPath("/app")
    .withPort(8080)
    .withWebapp("src/main/webapp")
    .withProperty("spring.profiles.active", "test")
    .withOverrideDescriptor("src/test/resources/WEB-INF/web.xml")
    .withParentClassLoader(MyTest.class)
    .withStopTimeout(5000)
    .disableStopAtShutdown()
    .withDirAllowed(false)
    .withRandomTempDirectory()
    .build();

  @RegisterExtension
  static final JunitServerExtension extension = new JunitServerExtension(configuration);

  // Test suite...
}
```

###### Sharing a configuration

If you use the dedicated `@JettyTest` annotation (or the `JettyServerExtension` extension), or the dedicated `JettyServerJunit4Runner` runner, you can also use the `@JettyConfiguration` annotation to reference a class that builds the configuration. This is useful to share a configuration between several test classes:

```java
import com.github.mjeanroy.junit.servers.jetty.EmbeddedJettyConfiguration;
import com.github.mjeanroy.junit.servers.jetty.EmbeddedJettyConfigurationProvider;
import com.github.mjeanroy.junit.servers.jetty.JettyConfiguration;

// If you're using `junit-servers-jetty-9`
import com.github.mjeanroy.junit.servers.jetty9.jupiter.JettyTest;

@JettyTest
@JettyConfiguration(providedBy = MyTest.MyConfigurationProvider.class)
class MyTest {

  // Test suite...

  // Implementations must provide a no-argument constructor.
  public static class MyConfigurationProvider implements EmbeddedJettyConfigurationProvider {
    @Override
    public EmbeddedJettyConfiguration build(Class<?> testClass) {
      return EmbeddedJettyConfiguration.builder()
        .withPath("/app")
        .build();
    }
  }
}
```
