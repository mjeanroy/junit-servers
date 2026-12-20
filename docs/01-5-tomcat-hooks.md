##### Using hooks

Hooks are classes that can execute code during the server lifecycle:
- Before the server starts (`pre` method): note that system properties defined in the configuration are already set.
- When the server is fully started (`onStarted` method).
- Before the server stops (`post` method).

For example, this can be useful:
- To manage external resources (temporary directories, external storage, etc.).
- To populate a database before starting the server.
- To initialize an HTTP client.
- Etc.

The example below (using the [JUnit Jupiter](https://junit.org/junit5/docs/current/user-guide/) API) uses a hook to log server events:

```java
import com.github.mjeanroy.junit.servers.tomcat.EmbeddedTomcatConfiguration;
import com.github.mjeanroy.junit.servers.jupiter.JunitServerExtension;
import com.github.mjeanroy.junit.servers.servers.EmbeddedServer;
import com.github.mjeanroy.junit.servers.servers.Hook;

// If you're using `junit-servers-tomcat-8`
import com.github.mjeanroy.junit.servers.tomcat8.EmbeddedTomcat;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import java.io.IOException;

class MyTest {

  @RegisterExtension
  static final JunitServerExtension extension = new JunitServerExtension(
    EmbeddedTomcatConfiguration.builder()
      .withHook(new LogHook())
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

  private static class LogHook implements Hook {
    @Override
    public void pre(EmbeddedServer<?> server) {
      System.out.println("PRE");
    }

    @Override
    public void post(EmbeddedServer<?> server) {
      System.out.println("POST");
    }

    @Override
    public void onStarted(EmbeddedServer<?> server, Object servletContext) {
      System.out.println("ON STARTED");
    }
  }
}
```

Note that, since version 3.0.0, the servlet context given to the `onStarted` method is declared as an `Object`: depending on the module you use, it is an instance of `javax.servlet.ServletContext` or `jakarta.servlet.ServletContext`, so you can cast it if needed.
