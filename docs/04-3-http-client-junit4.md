##### Using the runner

If you use the `JunitServerRunner`, you can inject an HTTP client into your test class:

```java
import com.github.mjeanroy.junit.servers.annotations.TestHttpClient;
import com.github.mjeanroy.junit.servers.client.HttpClient;
import com.github.mjeanroy.junit.servers.client.HttpResponse;
import com.github.mjeanroy.junit.servers.junit4.JunitServerRunner;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(JunitServerRunner.class)
public class MyTest {

  // The client is automatically injected by the `JunitServerRunner` runner.
  @TestHttpClient
  HttpClient client;

  @Test
  public void should_have_index() {
    // Query the deployed application.
    HttpResponse response = client
      .prepareGet("/")
      .execute();

    Assert.assertEquals(200, response.status());
  }
}
```

What happens here:
1. An HTTP client is automatically instantiated: the "real" implementation is detected from the classpath.
2. A `GET` request is created (with the `prepareGet` method): the URL is automatically built using the embedded server URL (port and context path) started by the runner.
3. The request is executed, and the response is returned synchronously.
4. **The HTTP client is automatically closed** when it is no longer needed (at the latest, when the embedded server is stopped).

It is important to note that:
- If you want to **change the implementation** ([OkHttp](https://square.github.io/okhttp/), [AsyncHttpClient](https://github.com/AsyncHttpClient/async-http-client) or [Apache HttpComponents](https://hc.apache.org/)), you only have to update your dependencies: **the test code does not have to change**.
- The HTTP client is **automatically instantiated and closed**: you don't need to call the `close` (or `destroy`) method yourself.

##### Using the rule

You can also get an HTTP client from the class rule (the example below uses `junit-servers-jetty-9`, but this works the same way with all the Jetty and Tomcat modules):

```java
import com.github.mjeanroy.junit.servers.client.HttpResponse;
import com.github.mjeanroy.junit.servers.jetty9.junit4.JettyServerJunit4Rule;

import org.junit.Assert;
import org.junit.ClassRule;
import org.junit.Test;

public class MyTest {

  @ClassRule
  public static final JettyServerJunit4Rule jettyRule = new JettyServerJunit4Rule();

  @Test
  public void should_have_index() {
    // Query the deployed application.
    HttpResponse response = jettyRule.getClient()
      .prepareGet("/")
      .execute();

    Assert.assertEquals(200, response.status());
  }
}
```

You can get an HTTP client instance using the `getClient` method: **the client is automatically instantiated, and closed** when the server is stopped.
