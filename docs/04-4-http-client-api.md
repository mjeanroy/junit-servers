##### The HTTP client

The HTTP client allows you to:
- Execute `GET`, `POST`, `PUT`, `DELETE`, `PATCH` and `HEAD` requests.
- Add query parameters (i.e. URL parameters following `?`).
- Send a body (with `POST`, `PUT`, `PATCH` and `DELETE` requests): plain text, JSON, XML, files, URL-encoded forms or multipart forms (including file uploads).
- Send headers and cookies.

Here is an example of a `POST` request sending a JSON body:

```java
import com.github.mjeanroy.junit.servers.client.HttpClient;
import com.github.mjeanroy.junit.servers.client.HttpRequestBodies;
import com.github.mjeanroy.junit.servers.client.HttpResponse;
import com.github.mjeanroy.junit.servers.jupiter.JunitServerExtension;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(JunitServerExtension.class)
class MyTest {

  private static final String TOKEN_VALUE = "my-token";

  @Test
  void should_create_person(HttpClient client) {
    HttpResponse response = client
      .preparePost("/people")
      .setBody(HttpRequestBodies.jsonBody("{\"firstName\": \"John\", \"lastName\": \"Doe\"}"))
      .acceptJson() // Automatically set the `Accept` header to `application/json`
      .addHeader("X-Auth-Token", TOKEN_VALUE)
      .addCookie("X-Auth-Token", TOKEN_VALUE)
      .execute();

    Assertions.assertEquals(204, response.status());
  }
}
```

###### Query parameters

Query parameters can be added with `addQueryParam`: if a parameter with the same name has already been added, it is replaced.
Since version 3.5.1, `appendQueryParam` can be used to send several values for the same parameter:

```java
HttpResponse response = client
  .prepareGet("/people")
  .addQueryParam("lastName", "Doe")
  .appendQueryParam("tag", "a")
  .appendQueryParam("tag", "b") // GET /people?lastName=Doe&tag=a&tag=b
  .execute();
```

###### Request bodies

The `HttpRequestBodies` class provides factories for the most common request bodies: `requestBody`, `textBody`, `jsonBody`, `xmlBody`, `fileBody` (as well as `jpeg`, `png` and `pdf`), `formUrlEncodedBody`, and builders for more complex bodies.

For example, here is how to send a URL-encoded form (since version 3.5.1, use `append` to send several values for the same parameter, such as a group of checkboxes):

```java
HttpResponse response = client
  .preparePost("/people")
  .setBody(HttpRequestBodies.formBuilder()
    .add("firstName", "John")
    .add("lastName", "Doe")
    .append("roles", "admin")
    .append("roles", "user")
    .build()
  )
  .execute();
```

And here is how to upload a file using a multipart form:

```java
HttpResponse response = client
  .preparePost("/upload")
  .setBody(HttpRequestBodies.multipartBuilder()
    .addFormDataPart("name", "John Doe")
    .addFormDataPart(new File("src/test/resources/avatar.png"), "avatar")
    .build()
  )
  .execute();
```

###### Responses

The `HttpResponse` object gives access to:
- The response status (`status()`) and body (`body()`).
- The response headers (`getHeaders()`, `getHeader(name)`, `containsHeader(name)`), and some shortcuts for common headers (`getContentType()`, `getLocation()`, `getETag()`, `getCacheControl()`, etc.).
- The response cookies (`getCookies()`, `getCookie(name)`).
- The request duration (`getRequestDuration()` in nanoseconds, or `getRequestDurationInMillis()`).

###### Choosing the HTTP library

By default, the HTTP library is detected from the classpath (see the [introduction]({{ '/httpclient/introduction' | prepend: site.baseurl }})). You can force a specific library, and customize the client configuration, using the `@TestHttpClient` annotation (on a field, or on a JUnit Jupiter test method parameter):

```java
import com.github.mjeanroy.junit.servers.annotations.TestHttpClient;
import com.github.mjeanroy.junit.servers.client.HttpClient;
import com.github.mjeanroy.junit.servers.client.HttpClientConfiguration;
import com.github.mjeanroy.junit.servers.client.HttpClientConfigurationFactory;
import com.github.mjeanroy.junit.servers.client.HttpClientStrategy;
import com.github.mjeanroy.junit.servers.client.HttpResponse;
import com.github.mjeanroy.junit.servers.jupiter.JunitServerExtension;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(JunitServerExtension.class)
class MyTest {

  @Test
  void should_have_index(
    @TestHttpClient(strategy = HttpClientStrategy.OK_HTTP3, configuration = MyHttpClientConfiguration.class) HttpClient client
  ) {
    HttpResponse response = client.prepareGet("/").execute();
    Assertions.assertEquals(200, response.status());
  }

  public static class MyHttpClientConfiguration implements HttpClientConfigurationFactory {
    @Override
    public HttpClientConfiguration build() {
      return new HttpClientConfiguration.Builder()
        .addDefaultHeader("X-Auth-Token", "my-token") // Sent with each request
        .addDefaultCookie("lang", "en")                // Sent with each request
        .disableFollowRedirect()                       // Redirects are followed by default
        .build();
    }
  }
}
```

The available strategies are `AUTO` (the default), `OK_HTTP3`, `ASYNC_HTTP_CLIENT`, `NING_ASYNC_HTTP_CLIENT` and `APACHE_HTTP_CLIENT`.

###### Custom HTTP client

You can also provide your own implementation of the `HttpClient` interface: implement the `HttpClientProvider` interface (in the `com.github.mjeanroy.junit.servers.client` package), and register it with the standard [service loader](https://docs.oracle.com/javase/8/docs/api/java/util/ServiceLoader.html) mechanism, i.e. a `META-INF/services/com.github.mjeanroy.junit.servers.client.HttpClientProvider` file containing the fully qualified name of your provider.

When a custom provider is registered, it takes precedence over all the libraries detected from the classpath (with the default `AUTO` strategy).
