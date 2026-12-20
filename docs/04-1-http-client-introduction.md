##### Introduction

Now that you have an embedded server running with your JUnit tests, chances are that you need to query it.
The embedded server exposes useful methods (especially `getPort()`, `getPath()` and `getUrl()`) that you can use with your favorite HTTP client library (such as [OkHttp](https://square.github.io/okhttp/), [AsyncHttpClient](https://github.com/AsyncHttpClient/async-http-client) or [Apache HttpComponents](https://hc.apache.org/)).

For example, using [AsyncHttpClient](https://github.com/AsyncHttpClient/async-http-client):

```java
import com.github.mjeanroy.junit.servers.jetty9.EmbeddedJetty;
import com.github.mjeanroy.junit.servers.jupiter.JunitServerExtension;

import org.asynchttpclient.AsyncHttpClient;
import org.asynchttpclient.DefaultAsyncHttpClient;
import org.asynchttpclient.Response;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(JunitServerExtension.class)
class MyTest {

  private static AsyncHttpClient client;

  @BeforeAll
  static void beforeAll() {
    client = new DefaultAsyncHttpClient();
  }

  @AfterAll
  static void afterAll() throws Exception {
    client.close();
  }

  @Test
  void should_have_index(EmbeddedJetty jetty) throws Exception {
    Response response = client
      .prepareGet(jetty.getUrl())
      .execute()
      .get();

    Assertions.assertEquals(200, response.getStatusCode());
  }
}
```

Note that, depending on your HTTP client library, you may have to close the client after running your test suite (the `client.close()` call in the `afterAll` static method).

This is a lot of boilerplate code, so let's see how we can **do better**!

##### Installation

First of all, `junit-servers` does not embed an HTTP client written from scratch, so you need to add a dependency on your favorite HTTP client library. Currently, four libraries are supported (feel free to open an issue if your favorite library is not supported):

- [OkHttp](https://square.github.io/okhttp/) (`com.squareup.okhttp3:okhttp-jvm`, or `com.squareup.okhttp3:okhttp` for OkHttp 4)
- [AsyncHttpClient](https://github.com/AsyncHttpClient/async-http-client) (`org.asynchttpclient:async-http-client`)
- Ning AsyncHttpClient (`com.ning:async-http-client`)
- [Apache HttpClient 4](https://hc.apache.org/httpcomponents-client-4.5.x/) (`org.apache.httpcomponents:httpclient`)

If none of these libraries is available, an `UnsupportedOperationException` is thrown when the client is created.

**OkHttp**

```xml
<dependency>
  <groupId>com.squareup.okhttp3</groupId>
  <artifactId>okhttp-jvm</artifactId>
  <version>5.5.1</version>
  <scope>test</scope>
</dependency>
```

**AsyncHttpClient**

```xml
<dependency>
  <groupId>org.asynchttpclient</groupId>
  <artifactId>async-http-client</artifactId>
  <version>2.16.1</version>
  <scope>test</scope>
</dependency>
```

**Apache HttpClient**

```xml
<dependency>
  <groupId>org.apache.httpcomponents</groupId>
  <artifactId>httpclient</artifactId>
  <version>4.5.14</version>
  <scope>test</scope>
</dependency>
```

When several libraries are available, the first one found in this order is used:

1. OkHttp
2. AsyncHttpClient
3. Ning AsyncHttpClient
4. Apache HttpClient

You can also force a specific library, or register your own implementation: see the [HTTP client API]({{ '/httpclient/api' | prepend: site.baseurl }}).

Let's see how to use it!
