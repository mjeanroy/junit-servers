##### Configuration

The following options can be customized:

{:.table .table-bordered .table-sm}
|                  | Builder method                                    | Description                                                                                                | Default            |
|------------------|---------------------------------------------------|------------------------------------------------------------------------------------------------------------|--------------------|
| Port             | `withPort`                                        | The port used by the embedded server (`0` means a random port).                                            | Random.            |
| Path             | `withPath`                                        | The context path.                                                                                          | `/`                |
| Webapp           | `withWebapp`                                      | The webapp path (relative to the working directory).                                                       | `src/main/webapp`  |
| Classpath        | `withClasspath`                                   | Additional classpath entry, mounted as `/WEB-INF/classes`.                                                 | `./target/classes` |
| Hooks            | `withHook`                                        | Server lifecycle hooks (see [hooks]({{ '/tomcat/hooks' | prepend: site.baseurl }})).                       | Empty list.        |
| Properties       | `withProperty`                                    | System properties set before starting the server and restored after shutdown.                              | Empty list.        |
| Parent classpath | `withParentClassLoader`, `withParentClasspath`    | Override the parent classloader of the deployed application.                                               | `null`             |
| Descriptor       | `withOverrideDescriptor`                          | Path to a custom `web.xml`.                                                                                | `null`             |
| Base directory   | `withBaseDir`                                     | The base directory, where Tomcat stores temporary files.                                                   | `./tomcat-work`    |
| Keep base dir    | `keepBaseDir`, `deleteBaseDir`                    | Keep (or delete) the base directory content when the server is stopped.                                    | `false` (deleted)  |
| Naming           | `enableNaming`, `disableNaming`                   | Enable or disable [JNDI naming](https://tomcat.apache.org/tomcat-9.0-doc/jndi-resources-howto.html).       | `true`             |
| Force META-INF   | `enableForceMetaInf`, `disableForceMetaInf`       | Force creation of the `META-INF` directory in the additional classpath entry, if it does not exist.        | `true`             |

Here is an example (using the [JUnit Jupiter](https://junit.org/junit5/docs/current/user-guide/) API) that registers an extension using a configuration object:

```java
import com.github.mjeanroy.junit.servers.jupiter.JunitServerExtension;
import com.github.mjeanroy.junit.servers.tomcat.EmbeddedTomcatConfiguration;

import org.junit.jupiter.api.extension.RegisterExtension;

class MyTest {

  private static final EmbeddedTomcatConfiguration configuration = EmbeddedTomcatConfiguration.builder()
    .withPath("/app")
    .withPort(8080)
    .withWebapp("src/main/webapp")
    .withClasspath("target/classes")
    .withProperty("spring.profiles.active", "test")
    .withOverrideDescriptor("src/test/resources/WEB-INF/web.xml")
    .withParentClassLoader(MyTest.class)
    .withBaseDir("/tmp/tomcat")
    .keepBaseDir()
    .disableNaming()
    .disableForceMetaInf()
    .build();

  @RegisterExtension
  static final JunitServerExtension extension = new JunitServerExtension(configuration);

  // Test suite...
}
```

###### Sharing a configuration

If you use the dedicated `@TomcatTest` annotation (or the `TomcatServerExtension` extension), or the dedicated `TomcatServerJunit4Runner` runner, you can also use the `@TomcatConfiguration` annotation to reference a class that builds the configuration. This is useful to share a configuration between several test classes:

```java
import com.github.mjeanroy.junit.servers.tomcat.EmbeddedTomcatConfiguration;
import com.github.mjeanroy.junit.servers.tomcat.EmbeddedTomcatConfigurationProvider;
import com.github.mjeanroy.junit.servers.tomcat.TomcatConfiguration;

// If you're using `junit-servers-tomcat-8`
import com.github.mjeanroy.junit.servers.tomcat8.jupiter.TomcatTest;

@TomcatTest
@TomcatConfiguration(providedBy = MyTest.MyConfigurationProvider.class)
class MyTest {

  // Test suite...

  // Implementations must provide a no-argument constructor.
  public static class MyConfigurationProvider implements EmbeddedTomcatConfigurationProvider {
    @Override
    public EmbeddedTomcatConfiguration build(Class<?> testClass) {
      return EmbeddedTomcatConfiguration.builder()
        .withPath("/app")
        .build();
    }
  }
}
```
