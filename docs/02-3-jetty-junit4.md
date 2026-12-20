##### JUnit Runner

Starting with version 3.0.0, you can choose the major Jetty version:
  - This means that the code samples below might be slightly different if you are using `junit-servers-jetty-9`, `junit-servers-jetty-10`, `junit-servers-jetty-11`, `junit-servers-jetty-12`, `junit-servers-jetty-12-ee10` or `junit-servers-jetty-12-ee11`.
  - The following examples assume that you are using `junit-servers-jetty-9`: check the commented code to adapt them.

The simplest way to start is to use the dedicated [JUnit runner](https://github.com/junit-team/junit4/wiki/Test-runners), see the example below:

```java
import com.github.mjeanroy.junit.servers.annotations.TestServer;
import com.github.mjeanroy.junit.servers.junit4.JunitServerRunner;

// If you're using `junit-servers-jetty-9`
import com.github.mjeanroy.junit.servers.jetty9.EmbeddedJetty;

// If you're using `junit-servers-jetty-10`
// import com.github.mjeanroy.junit.servers.jetty10.EmbeddedJetty;

// If you're using `junit-servers-jetty-11`
// import com.github.mjeanroy.junit.servers.jetty11.EmbeddedJetty;

// If you're using `junit-servers-jetty-12`
// import com.github.mjeanroy.junit.servers.jetty12.EmbeddedJetty;

// If you're using `junit-servers-jetty-12-ee10`
// import com.github.mjeanroy.junit.servers.jetty12ee10.EmbeddedJetty;

// If you're using `junit-servers-jetty-12-ee11`
// import com.github.mjeanroy.junit.servers.jetty12ee11.EmbeddedJetty;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;

@RunWith(JunitServerRunner.class)
public class MyTest {

  @TestServer
  static EmbeddedJetty jetty;

  @Test
  public void should_have_index() throws IOException {
    OkHttpClient client = new OkHttpClient();
    Request request = new Request.Builder()
      .url(jetty.getUrl())
      .build();

    try (Response response = client.newCall(request).execute()) {
      Assert.assertEquals(200, response.code());
    }
  }
}
```

What happens here:
- The `JunitServerRunner` runner automatically:
  - Starts the embedded server **before all** tests.
  - Shuts down the server **after all** tests.
- The runner injects the server instance into the field annotated with `@TestServer`. This can be useful to get the URL to query or the chosen port.
- The default configuration is used.
- Note that:
  - [OkHttp](https://square.github.io/okhttp/) is used as the HTTP client here, but you are free to use your favorite library.
  - You may want to try the HTTP client API documented [here]({{ '/httpclient/junit4' | prepend: site.baseurl }}).

The `JunitServerRunner` uses the embedded server found on the classpath. If several implementations are available (for example, if you have both a Tomcat and a Jetty module in your test dependencies), use the dedicated `JettyServerJunit4Runner` runner (in the `jetty9.junit4`, `jetty10.junit4`, `jetty11.junit4`, `jetty12.junit4`, `jetty12ee10.junit4` or `jetty12ee11.junit4` package) to force the use of Jetty. You can also extend the `AbstractJettyJunit4Test` class (in the same package): it is run with the `JettyServerJunit4Runner` and exposes the started server in a static `server` field.

The previous example uses the default configuration, but you can also provide the server configuration using the `@TestServerConfiguration` annotation.
The runner will scan the test class to see if this annotation is present and:
- If the annotation is present on a static method, the method is executed and the result is used as the configuration.
- If the annotation is present on a static field, the field value is used as the configuration.

See the example below:

```java
import com.github.mjeanroy.junit.servers.annotations.TestServer;
import com.github.mjeanroy.junit.servers.annotations.TestServerConfiguration;
import com.github.mjeanroy.junit.servers.junit4.JunitServerRunner;
import com.github.mjeanroy.junit.servers.jetty.EmbeddedJettyConfiguration;

// If you're using `junit-servers-jetty-9`
import com.github.mjeanroy.junit.servers.jetty9.EmbeddedJetty;

// If you're using `junit-servers-jetty-10`
// import com.github.mjeanroy.junit.servers.jetty10.EmbeddedJetty;

// If you're using `junit-servers-jetty-11`
// import com.github.mjeanroy.junit.servers.jetty11.EmbeddedJetty;

// If you're using `junit-servers-jetty-12`
// import com.github.mjeanroy.junit.servers.jetty12.EmbeddedJetty;

// If you're using `junit-servers-jetty-12-ee10`
// import com.github.mjeanroy.junit.servers.jetty12ee10.EmbeddedJetty;

// If you're using `junit-servers-jetty-12-ee11`
// import com.github.mjeanroy.junit.servers.jetty12ee11.EmbeddedJetty;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;

@RunWith(JunitServerRunner.class)
public class MyTest {

  // The server configuration that will be used.
  @TestServerConfiguration
  static EmbeddedJettyConfiguration configuration = EmbeddedJettyConfiguration.builder()
    .withPath("/app")
    .withPort(8080)
    .withProperty("spring.profiles.active", "test")
    .build();

  @TestServer
  static EmbeddedJetty jetty;

  @Test
  public void should_have_index() throws IOException {
    OkHttpClient client = new OkHttpClient();
    Request request = new Request.Builder()
      .url(jetty.getUrl())
      .build();

    try (Response response = client.newCall(request).execute()) {
      Assert.assertEquals(200, response.code());
    }
  }
}
```

*Note: available options are documented [here]({{ '/jetty/configuration' | prepend: site.baseurl }}).*

*We recommend using the JUnit runner since it is easy to use and a "classic way" to extend JUnit. But, since JUnit does not allow more than one runner, you may need to use the class rule described in the next section: this will allow you to use another runner (`Parameterized`, `MockitoJUnitRunner`, etc.).*

##### JUnit Rule

Using the [JUnit rule](https://github.com/junit-team/junit4/wiki/Rules) is relatively easy:

```java
// If you're using `junit-servers-jetty-9`
import com.github.mjeanroy.junit.servers.jetty9.junit4.JettyServerJunit4Rule;

// If you're using `junit-servers-jetty-10`
// import com.github.mjeanroy.junit.servers.jetty10.junit4.JettyServerJunit4Rule;

// If you're using `junit-servers-jetty-11`
// import com.github.mjeanroy.junit.servers.jetty11.junit4.JettyServerJunit4Rule;

// If you're using `junit-servers-jetty-12`
// import com.github.mjeanroy.junit.servers.jetty12.junit4.JettyServerJunit4Rule;

// If you're using `junit-servers-jetty-12-ee10`
// import com.github.mjeanroy.junit.servers.jetty12ee10.junit4.JettyServerJunit4Rule;

// If you're using `junit-servers-jetty-12-ee11`
// import com.github.mjeanroy.junit.servers.jetty12ee11.junit4.JettyServerJunit4Rule;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Test;

import java.io.IOException;

public class MyTest {

  @ClassRule
  public static final JettyServerJunit4Rule jettyRule = new JettyServerJunit4Rule();

  @Test
  public void should_have_index() throws IOException {
    OkHttpClient client = new OkHttpClient();
    Request request = new Request.Builder()
      .url(jettyRule.getUrl())
      .build();

    try (Response response = client.newCall(request).execute()) {
      Assert.assertEquals(200, response.code());
    }
  }
}
```

What happens here:
- The `JettyServerJunit4Rule` is used as a **class rule**:
  - The server is started **before all** tests.
  - The server is stopped **after all** tests.
  - If you want to start/stop the server before/after each test, you can use the rule as a "simple" rule (i.e. `@Rule`), but we don't recommend it.
- The default configuration is used.
- The rule gives access to the server (`getServer()`), its URL (`getUrl()`) and an [HTTP client]({{ '/httpclient/junit4' | prepend: site.baseurl }}) (`getClient()`).

Sometimes, you will have to change some configuration options; this is possible using the dedicated builder:

```java
import com.github.mjeanroy.junit.servers.jetty.EmbeddedJettyConfiguration;

// If you're using `junit-servers-jetty-9`
import com.github.mjeanroy.junit.servers.jetty9.junit4.JettyServerJunit4Rule;

// If you're using `junit-servers-jetty-10`
// import com.github.mjeanroy.junit.servers.jetty10.junit4.JettyServerJunit4Rule;

// If you're using `junit-servers-jetty-11`
// import com.github.mjeanroy.junit.servers.jetty11.junit4.JettyServerJunit4Rule;

// If you're using `junit-servers-jetty-12`
// import com.github.mjeanroy.junit.servers.jetty12.junit4.JettyServerJunit4Rule;

// If you're using `junit-servers-jetty-12-ee10`
// import com.github.mjeanroy.junit.servers.jetty12ee10.junit4.JettyServerJunit4Rule;

// If you're using `junit-servers-jetty-12-ee11`
// import com.github.mjeanroy.junit.servers.jetty12ee11.junit4.JettyServerJunit4Rule;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Test;

import java.io.IOException;

public class MyTest {

  @ClassRule
  public static final JettyServerJunit4Rule jettyRule = new JettyServerJunit4Rule(
    EmbeddedJettyConfiguration.builder()
      .withPath("/app")
      .withPort(8080)
      .withProperty("spring.profiles.active", "test")
      .build()
  );

  @Test
  public void should_have_index() throws IOException {
    OkHttpClient client = new OkHttpClient();
    Request request = new Request.Builder()
      .url(jettyRule.getUrl())
      .build();

    try (Response response = client.newCall(request).execute()) {
      Assert.assertEquals(200, response.code());
    }
  }
}
```

*Note: available options are documented [here]({{ '/jetty/configuration' | prepend: site.baseurl }}).*
