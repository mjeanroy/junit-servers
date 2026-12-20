##### Introduction

Jetty (9, 10, 11 and 12) and Tomcat (8, 9 and 10) are supported out of the box (through the specific modules). But what if you want to provide a custom implementation for a specific
embedded server?

Starting with version 0.8.0, `junit-servers` uses the [service provider interface](https://docs.oracle.com/javase/8/docs/api/java/util/ServiceLoader.html) available in the JDK: this means that it is possible
to provide any custom implementation!

##### Example

###### 1- The custom implementation

Suppose this implementation of `EmbeddedServer`:

```java
package com.myapp;

import com.github.mjeanroy.junit.servers.servers.EmbeddedServer;

public class MyCustomEmbeddedServer implements EmbeddedServer<MyCustomConfiguration> {

  private final MyCustomConfiguration configuration;
  private boolean started;

  public MyCustomEmbeddedServer() {
    this(new MyCustomConfiguration());
  }

  public MyCustomEmbeddedServer(MyCustomConfiguration configuration) {
    this.configuration = configuration;
    this.started = false;
  }

  @Override
  public void start() {
    this.started = true;
    System.out.println("Starting Embedded Server");
  }

  @Override
  public void stop() {
    this.started = false;
    System.out.println("Stopping Embedded Server");
  }

  @Override
  public void restart() {
    stop();
    start();
  }

  @Override
  public MyCustomConfiguration getConfiguration() {
    return configuration;
  }

  @Override
  public boolean isStarted() {
    return started;
  }

  @Override
  public String getScheme() {
    return "http";
  }

  @Override
  public String getHost() {
    return "localhost";
  }

  @Override
  public int getPort() {
    return 80;
  }

  @Override
  public String getPath() {
    return "/";
  }

  @Override
  public String getUrl() {
    return getScheme() + "://" + getHost() + ":" + getPort() + getPath();
  }

  @Override
  public Object getServletContext() {
    throw new UnsupportedOperationException("ServletContext is not supported by this implementation");
  }
}
```

Here is the configuration class:

```java
package com.myapp;

import com.github.mjeanroy.junit.servers.servers.AbstractConfiguration;

public class MyCustomConfiguration extends AbstractConfiguration {
  public MyCustomConfiguration() {
    super();
  }
}
```

Note that this is not a "real" implementation, since it does not really start/stop an embedded server... but you get the idea ;)

If you implement a real server, you may want to extend the `AbstractEmbeddedServer` class (in the `com.github.mjeanroy.junit.servers.servers` package): it already implements the server lifecycle, including system properties and [hooks]({{ '/jetty/hooks' | prepend: site.baseurl }}) management.

###### 2- The test

Here is our unit test:

```java
package com.myapp;

import com.github.mjeanroy.junit.servers.annotations.TestServer;
import com.github.mjeanroy.junit.servers.junit4.JunitServerRunner;
import com.github.mjeanroy.junit.servers.servers.EmbeddedServer;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(JunitServerRunner.class)
public class MyTest {
  @TestServer
  public static EmbeddedServer<?> server;

  @Test
  public void should_be_started() {
    Assert.assertTrue(server.isStarted());
  }
}
```

###### 3- Register the custom implementation

So, how can we use our custom `MyCustomEmbeddedServer` in our unit test?

First of all, you need to implement an `EmbeddedServerProvider`:

```java
package com.myapp;

import com.github.mjeanroy.junit.servers.servers.EmbeddedServer;
import com.github.mjeanroy.junit.servers.servers.EmbeddedServerProvider;

public class MyCustomEmbeddedServerProvider implements EmbeddedServerProvider<MyCustomConfiguration> {

  @Override
  public EmbeddedServer<MyCustomConfiguration> instantiate() {
    return new MyCustomEmbeddedServer();
  }

  @Override
  public EmbeddedServer<MyCustomConfiguration> instantiate(MyCustomConfiguration configuration) {
    return new MyCustomEmbeddedServer(configuration);
  }
}
```

Once done, create a file named `com.github.mjeanroy.junit.servers.servers.EmbeddedServerProvider` in `META-INF/services` to register your custom implementation.
This file should contain a single line: the fully qualified name of your provider implementation.

```
com.myapp.MyCustomEmbeddedServerProvider
```

You're done! Now, the `JunitServerRunner` runner (and the `JunitServerExtension` extension, if you use JUnit Jupiter) will automatically detect your custom implementation and use it in your unit tests ;)

Note that:
- A custom implementation always takes precedence over the Jetty/Tomcat implementations provided by JUnit-Servers.
- Only one custom implementation can be registered: if several custom providers are found, an error is thrown.

The Jetty and Tomcat modules use the exact same API:
- You can find the provider implementations [here](https://github.com/mjeanroy/junit-servers/blob/junit-servers-3.5.1/junit-servers-jetty-9/src/main/java/com/github/mjeanroy/junit/servers/jetty9/EmbeddedJettyProvider.java) (Jetty 9) and [here](https://github.com/mjeanroy/junit-servers/blob/junit-servers-3.5.1/junit-servers-tomcat-9/src/main/java/com/github/mjeanroy/junit/servers/tomcat9/EmbeddedTomcatProvider.java) (Tomcat 9).
- You can also find the service loader configuration [here](https://github.com/mjeanroy/junit-servers/blob/junit-servers-3.5.1/junit-servers-jetty-9/src/main/resources/META-INF/services/com.github.mjeanroy.junit.servers.servers.EmbeddedServerProvider) (Jetty 9) and [here](https://github.com/mjeanroy/junit-servers/blob/junit-servers-3.5.1/junit-servers-tomcat-9/src/main/resources/META-INF/services/com.github.mjeanroy.junit.servers.servers.EmbeddedServerProvider) (Tomcat 9).
