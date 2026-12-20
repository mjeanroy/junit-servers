##### JUnit Runner

Starting with version 3.0.0, you can choose the major Tomcat version:
  - This means that the code samples below might be slightly different if you are using `junit-servers-tomcat-8`, `junit-servers-tomcat-9`, `junit-servers-tomcat-10` or `junit-servers-tomcat-11`.
  - The following examples assume that you are using `junit-servers-tomcat-8`: check the commented code to adapt them.

The simplest way to start is to use the dedicated [JUnit runner](https://github.com/junit-team/junit4/wiki/Test-runners), see the example below:

```java
import com.github.mjeanroy.junit.servers.annotations.TestServer;
import com.github.mjeanroy.junit.servers.junit4.JunitServerRunner;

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

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;

@RunWith(JunitServerRunner.class)
public class MyTest {

  @TestServer
  static EmbeddedTomcat tomcat;

  @Test
  public void should_have_index() throws IOException {
    OkHttpClient client = new OkHttpClient();
    Request request = new Request.Builder()
      .url(tomcat.getUrl())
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

The `JunitServerRunner` uses the embedded server found on the classpath. If several implementations are available (for example, if you have both a Jetty and a Tomcat module in your test dependencies), use the dedicated `TomcatServerJunit4Runner` runner (in the `tomcat8.junit4`, `tomcat9.junit4`, `tomcat10.junit4` or `tomcat11.junit4` package) to force the use of Tomcat. You can also extend the `AbstractTomcatJunit4Test` class (in the same package): it is run with the `TomcatServerJunit4Runner` and exposes the started server in a static `server` field.

The previous example uses the default configuration, but you can also provide the server configuration using the `@TestServerConfiguration` annotation.
The runner will scan the test class to see if this annotation is present and:
- If the annotation is present on a static method, the method is executed and the result is used as the configuration.
- If the annotation is present on a static field, the field value is used as the configuration.

See the example below:

```java
import com.github.mjeanroy.junit.servers.annotations.TestServer;
import com.github.mjeanroy.junit.servers.annotations.TestServerConfiguration;
import com.github.mjeanroy.junit.servers.junit4.JunitServerRunner;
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

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;

@RunWith(JunitServerRunner.class)
public class MyTest {

  // The server configuration that will be used.
  @TestServerConfiguration
  static EmbeddedTomcatConfiguration configuration = EmbeddedTomcatConfiguration.builder()
    .withPath("/app")
    .withPort(8080)
    .withProperty("spring.profiles.active", "test")
    .build();

  @TestServer
  static EmbeddedTomcat tomcat;

  @Test
  public void should_have_index() throws IOException {
    OkHttpClient client = new OkHttpClient();
    Request request = new Request.Builder()
      .url(tomcat.getUrl())
      .build();

    try (Response response = client.newCall(request).execute()) {
      Assert.assertEquals(200, response.code());
    }
  }
}
```

*Note: available options are documented [here]({{ '/tomcat/configuration' | prepend: site.baseurl }}).*

*We recommend using the JUnit runner since it is easy to use and a "classic way" to extend JUnit. But, since JUnit does not allow more than one runner, you may need to use the class rule described in the next section: this will allow you to use another runner (`Parameterized`, `MockitoJUnitRunner`, etc.).*

##### JUnit Rule

Using the [JUnit rule](https://github.com/junit-team/junit4/wiki/Rules) is relatively easy:

```java
// If you're using `junit-servers-tomcat-8`
import com.github.mjeanroy.junit.servers.tomcat8.junit4.TomcatServerJunit4Rule;

// If you're using `junit-servers-tomcat-9`
// import com.github.mjeanroy.junit.servers.tomcat9.junit4.TomcatServerJunit4Rule;

// If you're using `junit-servers-tomcat-10`
// import com.github.mjeanroy.junit.servers.tomcat10.junit4.TomcatServerJunit4Rule;

// If you're using `junit-servers-tomcat-11`
// import com.github.mjeanroy.junit.servers.tomcat11.junit4.TomcatServerJunit4Rule;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Test;

import java.io.IOException;

public class MyTest {

  @ClassRule
  public static final TomcatServerJunit4Rule tomcatRule = new TomcatServerJunit4Rule();

  @Test
  public void should_have_index() throws IOException {
    OkHttpClient client = new OkHttpClient();
    Request request = new Request.Builder()
      .url(tomcatRule.getUrl())
      .build();

    try (Response response = client.newCall(request).execute()) {
      Assert.assertEquals(200, response.code());
    }
  }
}
```

What happens here:
- The `TomcatServerJunit4Rule` is used as a **class rule**:
  - The server is started **before all** tests.
  - The server is stopped **after all** tests.
  - If you want to start/stop the server before/after each test, you can use the rule as a "simple" rule (i.e. `@Rule`), but we don't recommend it.
- The default configuration is used.
- The rule gives access to the server (`getServer()`), its URL (`getUrl()`) and an [HTTP client]({{ '/httpclient/junit4' | prepend: site.baseurl }}) (`getClient()`).

Sometimes, you will have to change some configuration options; this is possible using the dedicated builder:

```java
import com.github.mjeanroy.junit.servers.tomcat.EmbeddedTomcatConfiguration;

// If you're using `junit-servers-tomcat-8`
import com.github.mjeanroy.junit.servers.tomcat8.junit4.TomcatServerJunit4Rule;

// If you're using `junit-servers-tomcat-9`
// import com.github.mjeanroy.junit.servers.tomcat9.junit4.TomcatServerJunit4Rule;

// If you're using `junit-servers-tomcat-10`
// import com.github.mjeanroy.junit.servers.tomcat10.junit4.TomcatServerJunit4Rule;

// If you're using `junit-servers-tomcat-11`
// import com.github.mjeanroy.junit.servers.tomcat11.junit4.TomcatServerJunit4Rule;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Test;

import java.io.IOException;

public class MyTest {

  @ClassRule
  public static final TomcatServerJunit4Rule tomcatRule = new TomcatServerJunit4Rule(
    EmbeddedTomcatConfiguration.builder()
      .withPath("/app")
      .withPort(8080)
      .withProperty("spring.profiles.active", "test")
      .build()
  );

  @Test
  public void should_have_index() throws IOException {
    OkHttpClient client = new OkHttpClient();
    Request request = new Request.Builder()
      .url(tomcatRule.getUrl())
      .build();

    try (Response response = client.newCall(request).execute()) {
      Assert.assertEquals(200, response.code());
    }
  }
}
```

*Note: available options are documented [here]({{ '/tomcat/configuration' | prepend: site.baseurl }}).*
