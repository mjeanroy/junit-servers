[![Build & Test](https://github.com/mjeanroy/junit-servers/actions/workflows/build.yml/badge.svg)](https://github.com/mjeanroy/junit-servers/actions/workflows/build.yml)
[![Maven Central](https://img.shields.io/maven-central/v/com.github.mjeanroy/junit-servers-core)](https://central.sonatype.com/namespace/com.github.mjeanroy)

JUnit-Servers is an easy-to-use library that allows you to test your web application inside an embedded servlet container (Jetty or Tomcat):
- If you use JUnit Jupiter (JUnit 5), it is as easy as using a custom extension.
- If you use JUnit 4, it is as easy as using a custom JUnit runner or a JUnit rule.

JUnit-Servers is simple and lightweight: just add the module matching your servlet container and you are ready to go. It is also open source: if you find a bug or think some features are missing, feel free to submit an issue or, even better, open a pull request!

The latest version is **3.6.0**.

#### Supported containers

Pick the module that matches your container (and your servlet API), and add it with the `test` scope:

{:.table .table-bordered .table-sm}
| Module                        | Container                         | Minimum Java |
|-------------------------------|-----------------------------------|--------------|
| `junit-servers-jetty-9`       | Jetty 9.4 (`javax.servlet`)       | 8            |
| `junit-servers-jetty-10`      | Jetty 10 (`javax.servlet`)        | 11           |
| `junit-servers-jetty-11`      | Jetty 11 (`jakarta.servlet`)      | 11           |
| `junit-servers-jetty-12-ee10` | Jetty 12, Jakarta EE 10           | 17           |
| `junit-servers-jetty-12-ee11` | Jetty 12, Jakarta EE 11           | 17           |
| `junit-servers-tomcat-8`      | Tomcat 8.5 (`javax.servlet`)      | 8            |
| `junit-servers-tomcat-9`      | Tomcat 9 (`javax.servlet`)        | 8            |
| `junit-servers-tomcat-10`     | Tomcat 10.1 (`jakarta.servlet`)   | 11           |
| `junit-servers-tomcat-11`     | Tomcat 11 (`jakarta.servlet`)     | 17           |

Notes:
- `junit-servers-jetty-12` uses the Jakarta EE 10 environment, like `junit-servers-jetty-12-ee10`.
- The `junit-servers-jetty` and `junit-servers-tomcat` modules are deprecated and will be removed in the next major release: use `junit-servers-jetty-9` and `junit-servers-tomcat-8` instead.
- JUnit itself is not brought in by JUnit-Servers: add `junit:junit` (JUnit 4) or `org.junit.jupiter:junit-jupiter` (JUnit Jupiter) to your test dependencies, as usual.

See the installation guides for [Jetty]({{ '/jetty/installation' | prepend: site.baseurl }}) and [Tomcat]({{ '/tomcat/installation' | prepend: site.baseurl }}) for more details.

#### Upgrading to version 3.0.0

Starting with version 3.0.0, you can choose the major Tomcat/Jetty version to use. Check our upgrade guides for more information:
- Tomcat: [upgrade to 3.0.0]({{ '/tomcat/upgrade' | prepend: site.baseurl }})
- Jetty: [upgrade to 3.0.0]({{ '/jetty/upgrade' | prepend: site.baseurl }})

#### JUnit Jupiter

Here is a simple example that demonstrates how easy it is to test your application (using `junit-servers-jetty-9` and the [OkHttp](https://square.github.io/okhttp/) library):

```java
import com.github.mjeanroy.junit.servers.jetty9.EmbeddedJetty;
import com.github.mjeanroy.junit.servers.jupiter.JunitServerExtension;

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
  void should_respond_to_index(EmbeddedJetty server) throws IOException {
    OkHttpClient client = new OkHttpClient();
    Request request = new Request.Builder()
      .url(server.getUrl())
      .build();

    try (Response response = client.newCall(request).execute()) {
      Assertions.assertEquals(200, response.code());
    }
  }
}
```

#### JUnit 4

Here is the same example, using JUnit 4:

```java
import com.github.mjeanroy.junit.servers.annotations.TestServer;
import com.github.mjeanroy.junit.servers.jetty9.EmbeddedJetty;
import com.github.mjeanroy.junit.servers.junit4.JunitServerRunner;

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
  private static EmbeddedJetty server;

  @Test
  public void should_respond_to_index() throws IOException {
    OkHttpClient client = new OkHttpClient();
    Request request = new Request.Builder()
      .url(server.getUrl())
      .build();

    try (Response response = client.newCall(request).execute()) {
      Assert.assertEquals(200, response.code());
    }
  }
}
```

Note that JUnit-Servers also provides its own [HTTP client API]({{ '/httpclient' | prepend: site.baseurl }}) to make these tests even simpler.
