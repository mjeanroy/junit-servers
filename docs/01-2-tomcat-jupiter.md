##### JUnit Jupiter Extension

**Notes:**

The [JUnit Jupiter](https://junit.org/junit5/docs/current/user-guide/) extension is available since version `0.10.0`.

Starting with version 3.0.0, you can choose the major Tomcat version:
  - This means that the code samples below might be slightly different if you are using `junit-servers-tomcat-8`, `junit-servers-tomcat-9`, `junit-servers-tomcat-10` or `junit-servers-tomcat-11`.
  - The following examples assume that you are using `junit-servers-tomcat-8`: check the commented code to adapt them.

Here is a simple example using the JUnit Jupiter extension:

```java
import com.github.mjeanroy.junit.servers.jupiter.JunitServerExtension;
import com.github.mjeanroy.junit.servers.tomcat.EmbeddedTomcatConfiguration;

// If you're using `junit-servers-tomcat-8`
import com.github.mjeanroy.junit.servers.tomcat8.EmbeddedTomcat;

// If you're using `junit-servers-tomcat-9`
// import com.github.mjeanroy.junit.servers.tomcat9.EmbeddedTomcat;

// If you're using `junit-servers-tomcat-10`
// import com.github.mjeanroy.junit.servers.tomcat10.EmbeddedTomcat;

// If you're using `junit-servers-tomcat-11`
// import com.github.mjeanroy.junit.servers.tomcat11.EmbeddedTomcat;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;

@ExtendWith(JunitServerExtension.class)
class MyTest {

  @Test
  void should_have_index(EmbeddedTomcat tomcat, EmbeddedTomcatConfiguration configuration) throws IOException {
    // Note how the embedded Tomcat server has been injected as a parameter of the test method.
    // Note also how the configuration can be injected.

    OkHttpClient client = new OkHttpClient();
    Request request = new Request.Builder()
      .url(tomcat.getUrl())
      .build();

    try (Response response = client.newCall(request).execute()) {
      Assertions.assertNotNull(configuration);
      Assertions.assertEquals(200, response.code());
    }
  }
}
```

What happens here:

- The `JunitServerExtension` extension:
  - Automatically starts the embedded server **before all** tests and shuts it down **after all** tests.
  - Automatically injects the `EmbeddedTomcat` parameter into the test method (this also works with `@BeforeEach` methods, etc.). The extension can also inject
    the server instance into a field annotated with `@TestServer`, but parameter injection is recommended.
  - Can also inject the configuration into test methods, exactly like the `EmbeddedTomcat` parameter in the previous example.
- The default configuration is used.
- Note that:
  - [OkHttp](https://square.github.io/okhttp/) is used as the HTTP client here, but you are free to use your favorite library.
  - You may want to try the HTTP client API documented [here]({{ '/httpclient/jupiter' | prepend: site.baseurl }}).

The `JunitServerExtension` uses the embedded server found on the classpath. If, for some reason, several implementations are available (for example, if you have both a Jetty and a Tomcat module in your test dependencies), you can use the dedicated `TomcatServerExtension` extension, or the `@TomcatTest` annotation, to force the use of Tomcat:

```java
// If you're using `junit-servers-tomcat-8`
import com.github.mjeanroy.junit.servers.tomcat8.EmbeddedTomcat;
import com.github.mjeanroy.junit.servers.tomcat8.jupiter.TomcatTest;

// If you're using `junit-servers-tomcat-9`
// import com.github.mjeanroy.junit.servers.tomcat9.EmbeddedTomcat;
// import com.github.mjeanroy.junit.servers.tomcat9.jupiter.TomcatTest;

// If you're using `junit-servers-tomcat-10`
// import com.github.mjeanroy.junit.servers.tomcat10.EmbeddedTomcat;
// import com.github.mjeanroy.junit.servers.tomcat10.jupiter.TomcatTest;

// If you're using `junit-servers-tomcat-11`
// import com.github.mjeanroy.junit.servers.tomcat11.EmbeddedTomcat;
// import com.github.mjeanroy.junit.servers.tomcat11.jupiter.TomcatTest;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

@TomcatTest
class MyTest {

  @Test
  void should_have_started_server(EmbeddedTomcat tomcat) {
    Assertions.assertTrue(tomcat.isStarted());
  }
}
```

The generic `@JunitServerTest` annotation (in the `com.github.mjeanroy.junit.servers.jupiter` package) is also available: it is equivalent to `@ExtendWith(JunitServerExtension.class)`.

###### Server lifecycle

By default, the server is started before all tests of a test class and stopped after all tests of this class (note that the server is shared with `@Nested` test classes). Since version 3.3.0, this can be changed using the `lifecycle` attribute of the `@TomcatTest` or `@JunitServerTest` annotations (or with the extension constructor):

- `PER_CLASS` (the default): the server is started before all tests of the class and stopped after all tests of the class.
- `PER_METHOD`: the server is started before each test and stopped after each test.
- `GLOBAL`: the server is started once, before the first test class, and stopped after all test classes have been executed. The server is shared by all test classes using the same extension, so they should all use the same configuration. This is the recommended setting, and it will become the default in the next major release.

```java
import com.github.mjeanroy.junit.servers.jupiter.JunitServerExtensionLifecycle;
import com.github.mjeanroy.junit.servers.tomcat8.jupiter.TomcatTest;

@TomcatTest(lifecycle = JunitServerExtensionLifecycle.GLOBAL)
class MyTest {
  // ...
}
```

###### Custom configuration

The previous examples use the default configuration, but you can also provide the server configuration using the `@TestServerConfiguration` annotation. The extension will scan the test class to see if this annotation is present and:
- If the annotation is present on a static method, the method is executed and the result is used as the configuration.
- If the annotation is present on a static field, the field value is used as the configuration.

See the example below:

```java
import com.github.mjeanroy.junit.servers.annotations.TestServerConfiguration;
import com.github.mjeanroy.junit.servers.jupiter.JunitServerExtension;
import com.github.mjeanroy.junit.servers.tomcat.EmbeddedTomcatConfiguration;

// If you're using `junit-servers-tomcat-8`
import com.github.mjeanroy.junit.servers.tomcat8.EmbeddedTomcat;

// If you're using `junit-servers-tomcat-9`
// import com.github.mjeanroy.junit.servers.tomcat9.EmbeddedTomcat;

// If you're using `junit-servers-tomcat-10`
// import com.github.mjeanroy.junit.servers.tomcat10.EmbeddedTomcat;

// If you're using `junit-servers-tomcat-11`
// import com.github.mjeanroy.junit.servers.tomcat11.EmbeddedTomcat;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;

@ExtendWith(JunitServerExtension.class)
class MyTest {

  // The custom configuration that will be used to start the embedded Tomcat server.
  @TestServerConfiguration
  static EmbeddedTomcatConfiguration configuration = EmbeddedTomcatConfiguration.builder()
    .withPath("/app")
    .withPort(8080)
    .withProperty("spring.profiles.active", "test")
    .build();

  @Test
  void should_have_index(EmbeddedTomcat tomcat) throws IOException {
    OkHttpClient client = new OkHttpClient();
    Request request = new Request.Builder()
      .url(tomcat.getUrl())
      .build();

    try (Response response = client.newCall(request).execute()) {
      Assertions.assertEquals(200, response.code());
    }
  }
}
```

Alternatively, you can use the `@RegisterExtension` [API](https://junit.org/junit5/docs/current/user-guide/#extensions-registration) to provide a custom configuration.

Note that:
- If the extension field is `static`, the server is started before all tests and stopped after all tests (recommended).
- If the extension field is not `static`, the server is started before each test and stopped after each test.

```java
import com.github.mjeanroy.junit.servers.jupiter.JunitServerExtension;
import com.github.mjeanroy.junit.servers.tomcat.EmbeddedTomcatConfiguration;

// If you're using `junit-servers-tomcat-8`
import com.github.mjeanroy.junit.servers.tomcat8.EmbeddedTomcat;

// If you're using `junit-servers-tomcat-9`
// import com.github.mjeanroy.junit.servers.tomcat9.EmbeddedTomcat;

// If you're using `junit-servers-tomcat-10`
// import com.github.mjeanroy.junit.servers.tomcat10.EmbeddedTomcat;

// If you're using `junit-servers-tomcat-11`
// import com.github.mjeanroy.junit.servers.tomcat11.EmbeddedTomcat;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.io.IOException;

class MyTest {

  // The extension field is `static`.
  // Remove the `static` keyword to start/stop the server before/after each test (not recommended).
  @RegisterExtension
  static JunitServerExtension extension = new JunitServerExtension(
    EmbeddedTomcatConfiguration.builder()
      .withPath("/app")
      .withPort(8080)
      .withProperty("spring.profiles.active", "test")
      .build()
  );

  @Test
  void should_have_index(EmbeddedTomcat tomcat) throws IOException {
    OkHttpClient client = new OkHttpClient();
    Request request = new Request.Builder()
      .url(tomcat.getUrl())
      .build();

    try (Response response = client.newCall(request).execute()) {
      Assertions.assertEquals(200, response.code());
    }
  }
}
```

*Note: the dedicated `TomcatServerExtension` (in the `tomcat8.jupiter`, `tomcat9.jupiter`, `tomcat10.jupiter` or `tomcat11.jupiter` package) can be used exactly the same way.*

*Note: available options are documented [here]({{ '/tomcat/configuration' | prepend: site.baseurl }}).*
