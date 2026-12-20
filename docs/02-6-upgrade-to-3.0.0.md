##### Upgrade to version 3.0.0

###### Dependency upgrade

Starting with version 3.0.0, you can choose the major Jetty version used under the hood by importing the right module:
- Jetty 9: `junit-servers-jetty-9`
- Jetty 10: `junit-servers-jetty-10`
- Jetty 11: `junit-servers-jetty-11`
- Jetty 12: `junit-servers-jetty-12` (since version 3.1.0), `junit-servers-jetty-12-ee10` or `junit-servers-jetty-12-ee11` (since version 3.5.0), see the [installation guide]({{ '/jetty/installation' | prepend: site.baseurl }})

For backward compatibility reasons, the `junit-servers-jetty` module still exists, but it is now deprecated and will be removed in the next major release. To upgrade to version 3.0.0, just use `junit-servers-jetty-9` instead (`junit-servers-jetty` uses Jetty 9 under the hood).

###### Package upgrade

Some packages have been changed. Configuration classes (such as `com.github.mjeanroy.junit.servers.jetty.EmbeddedJettyConfiguration`) did not change, but you should now replace:

**`com.github.mjeanroy.junit.servers.jetty.EmbeddedJetty`**:
  - Jetty 9: `com.github.mjeanroy.junit.servers.jetty9.EmbeddedJetty`
  - Jetty 10: `com.github.mjeanroy.junit.servers.jetty10.EmbeddedJetty`
  - Jetty 11: `com.github.mjeanroy.junit.servers.jetty11.EmbeddedJetty`

**`com.github.mjeanroy.junit.servers.jetty.EmbeddedJettyFactory`**:
  - Jetty 9: `com.github.mjeanroy.junit.servers.jetty9.EmbeddedJettyFactory`
  - Jetty 10: `com.github.mjeanroy.junit.servers.jetty10.EmbeddedJettyFactory`
  - Jetty 11: `com.github.mjeanroy.junit.servers.jetty11.EmbeddedJettyFactory`

**`com.github.mjeanroy.junit.servers.jetty.EmbeddedJettyProvider`**:
  - Jetty 9: `com.github.mjeanroy.junit.servers.jetty9.EmbeddedJettyProvider`
  - Jetty 10: `com.github.mjeanroy.junit.servers.jetty10.EmbeddedJettyProvider`
  - Jetty 11: `com.github.mjeanroy.junit.servers.jetty11.EmbeddedJettyProvider`

**`com.github.mjeanroy.junit.servers.jetty.junit4.AbstractJettyJunit4Test`**:
  - Jetty 9: `com.github.mjeanroy.junit.servers.jetty9.junit4.AbstractJettyJunit4Test`
  - Jetty 10: `com.github.mjeanroy.junit.servers.jetty10.junit4.AbstractJettyJunit4Test`
  - Jetty 11: `com.github.mjeanroy.junit.servers.jetty11.junit4.AbstractJettyJunit4Test`

**`com.github.mjeanroy.junit.servers.jetty.junit4.JettyServerJunit4Rule`**:
  - Jetty 9: `com.github.mjeanroy.junit.servers.jetty9.junit4.JettyServerJunit4Rule`
  - Jetty 10: `com.github.mjeanroy.junit.servers.jetty10.junit4.JettyServerJunit4Rule`
  - Jetty 11: `com.github.mjeanroy.junit.servers.jetty11.junit4.JettyServerJunit4Rule`

**`com.github.mjeanroy.junit.servers.jetty.junit4.JettyServerJunit4Runner`**:
  - Jetty 9: `com.github.mjeanroy.junit.servers.jetty9.junit4.JettyServerJunit4Runner`
  - Jetty 10: `com.github.mjeanroy.junit.servers.jetty10.junit4.JettyServerJunit4Runner`
  - Jetty 11: `com.github.mjeanroy.junit.servers.jetty11.junit4.JettyServerJunit4Runner`

**`com.github.mjeanroy.junit.servers.jetty.jupiter.JettyServerExtension`**:
  - Jetty 9: `com.github.mjeanroy.junit.servers.jetty9.jupiter.JettyServerExtension`
  - Jetty 10: `com.github.mjeanroy.junit.servers.jetty10.jupiter.JettyServerExtension`
  - Jetty 11: `com.github.mjeanroy.junit.servers.jetty11.jupiter.JettyServerExtension`

**`com.github.mjeanroy.junit.servers.jetty.jupiter.JettyTest`**:
  - Jetty 9: `com.github.mjeanroy.junit.servers.jetty9.jupiter.JettyTest`
  - Jetty 10: `com.github.mjeanroy.junit.servers.jetty10.jupiter.JettyTest`
  - Jetty 11: `com.github.mjeanroy.junit.servers.jetty11.jupiter.JettyTest`

###### API changes

To support both the `javax.servlet` and the `jakarta.servlet` APIs, the servlet context is now declared as an `Object`:
- `EmbeddedServer#getServletContext()` now returns an `Object`.
- `Hook#onStarted(EmbeddedServer<?> server, ServletContext servletContext)` has been replaced with `Hook#onStarted(EmbeddedServer<?> server, Object servletContext)`.

If you need it, just cast the servlet context to `javax.servlet.ServletContext` (Jetty 9 and Jetty 10) or to `jakarta.servlet.ServletContext` (Jetty 11).
