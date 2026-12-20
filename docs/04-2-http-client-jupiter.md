##### JUnit Jupiter

If you use the `JunitServerExtension` (or one of the dedicated extensions, such as `JettyServerExtension` or `TomcatServerExtension`), there are two ways to get an HTTP client:
- Inject the `HttpClient` into your test methods (recommended).
- Inject the HTTP client into a class field.

For example, here is how you can inject the HTTP client into your test methods:

```java
import com.github.mjeanroy.junit.servers.client.HttpClient;
import com.github.mjeanroy.junit.servers.client.HttpResponse;
import com.github.mjeanroy.junit.servers.jupiter.JunitServerExtension;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(JunitServerExtension.class)
class MyTest {

  @Test
  void should_have_index(HttpClient client) {
    HttpResponse response = client
      .prepareGet("/")
      .execute();

    Assertions.assertEquals(200, response.status());
  }
}
```

What happens here:
1. An HTTP client is automatically instantiated: the "real" implementation is detected from the classpath.
2. The HTTP client is automatically injected as a parameter of your test method.
3. A `GET` request is created (with the `prepareGet` method): the URL is automatically built using the embedded server URL (port and context path) started by the extension.
4. The request is executed, and the response is returned synchronously.
5. **The HTTP client is automatically closed** when it is no longer needed (at the latest, when the embedded server is stopped).

It is important to note that:
- If you want to **change the implementation** ([OkHttp](https://square.github.io/okhttp/), [AsyncHttpClient](https://github.com/AsyncHttpClient/async-http-client) or [Apache HttpComponents](https://hc.apache.org/)), you only have to update your dependencies: **the test code does not have to change**.
- The HTTP client is **automatically instantiated and closed**: you don't need to call the `close` (or `destroy`) method yourself.

You can also inject the HTTP client into a class field:

```java
import com.github.mjeanroy.junit.servers.annotations.TestHttpClient;
import com.github.mjeanroy.junit.servers.client.HttpClient;
import com.github.mjeanroy.junit.servers.client.HttpResponse;
import com.github.mjeanroy.junit.servers.jupiter.JunitServerExtension;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(JunitServerExtension.class)
class MyTest {

  @TestHttpClient
  HttpClient client;

  @Test
  void should_have_index() {
    HttpResponse response = client
      .prepareGet("/")
      .execute();

    Assertions.assertEquals(200, response.status());
  }
}
```

*Note: the `@TestHttpClient` annotation can also be used on a test method parameter to choose the HTTP client library, or to customize the client configuration: see the [HTTP client API]({{ '/httpclient/api' | prepend: site.baseurl }}).*
