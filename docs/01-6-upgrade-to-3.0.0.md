##### Upgrade to version 3.0.0

###### Dependency upgrade

Starting with version 3.0.0, you can choose the major Tomcat version used under the hood by importing the right module:
- Tomcat 8: `junit-servers-tomcat-8`
- Tomcat 9: `junit-servers-tomcat-9`
- Tomcat 10: `junit-servers-tomcat-10`
- Tomcat 11: `junit-servers-tomcat-11` (since version 3.6.0)

For backward compatibility reasons, the `junit-servers-tomcat` module still exists, but it is now deprecated and will be removed in the next major release. To upgrade to version 3.0.0, just use `junit-servers-tomcat-8` instead (`junit-servers-tomcat` uses Tomcat 8 under the hood).

###### Package upgrade

Some packages have been changed. Configuration classes (such as `com.github.mjeanroy.junit.servers.tomcat.EmbeddedTomcatConfiguration`) did not change, but you should now replace:

**`com.github.mjeanroy.junit.servers.tomcat.EmbeddedTomcat`**:
  - Tomcat 8: `com.github.mjeanroy.junit.servers.tomcat8.EmbeddedTomcat`
  - Tomcat 9: `com.github.mjeanroy.junit.servers.tomcat9.EmbeddedTomcat`
  - Tomcat 10: `com.github.mjeanroy.junit.servers.tomcat10.EmbeddedTomcat`
  - Tomcat 11: `com.github.mjeanroy.junit.servers.tomcat11.EmbeddedTomcat`

**`com.github.mjeanroy.junit.servers.tomcat.EmbeddedTomcatFactory`**:
  - Tomcat 8: `com.github.mjeanroy.junit.servers.tomcat8.EmbeddedTomcatFactory`
  - Tomcat 9: `com.github.mjeanroy.junit.servers.tomcat9.EmbeddedTomcatFactory`
  - Tomcat 10: `com.github.mjeanroy.junit.servers.tomcat10.EmbeddedTomcatFactory`
  - Tomcat 11: `com.github.mjeanroy.junit.servers.tomcat11.EmbeddedTomcatFactory`

**`com.github.mjeanroy.junit.servers.tomcat.EmbeddedTomcatProvider`**:
  - Tomcat 8: `com.github.mjeanroy.junit.servers.tomcat8.EmbeddedTomcatProvider`
  - Tomcat 9: `com.github.mjeanroy.junit.servers.tomcat9.EmbeddedTomcatProvider`
  - Tomcat 10: `com.github.mjeanroy.junit.servers.tomcat10.EmbeddedTomcatProvider`
  - Tomcat 11: `com.github.mjeanroy.junit.servers.tomcat11.EmbeddedTomcatProvider`

**`com.github.mjeanroy.junit.servers.tomcat.junit4.AbstractTomcatJunit4Test`**:
  - Tomcat 8: `com.github.mjeanroy.junit.servers.tomcat8.junit4.AbstractTomcatJunit4Test`
  - Tomcat 9: `com.github.mjeanroy.junit.servers.tomcat9.junit4.AbstractTomcatJunit4Test`
  - Tomcat 10: `com.github.mjeanroy.junit.servers.tomcat10.junit4.AbstractTomcatJunit4Test`
  - Tomcat 11: `com.github.mjeanroy.junit.servers.tomcat11.junit4.AbstractTomcatJunit4Test`

**`com.github.mjeanroy.junit.servers.tomcat.junit4.TomcatServerJunit4Rule`**:
  - Tomcat 8: `com.github.mjeanroy.junit.servers.tomcat8.junit4.TomcatServerJunit4Rule`
  - Tomcat 9: `com.github.mjeanroy.junit.servers.tomcat9.junit4.TomcatServerJunit4Rule`
  - Tomcat 10: `com.github.mjeanroy.junit.servers.tomcat10.junit4.TomcatServerJunit4Rule`
  - Tomcat 11: `com.github.mjeanroy.junit.servers.tomcat11.junit4.TomcatServerJunit4Rule`

**`com.github.mjeanroy.junit.servers.tomcat.junit4.TomcatServerJunit4Runner`**:
  - Tomcat 8: `com.github.mjeanroy.junit.servers.tomcat8.junit4.TomcatServerJunit4Runner`
  - Tomcat 9: `com.github.mjeanroy.junit.servers.tomcat9.junit4.TomcatServerJunit4Runner`
  - Tomcat 10: `com.github.mjeanroy.junit.servers.tomcat10.junit4.TomcatServerJunit4Runner`
  - Tomcat 11: `com.github.mjeanroy.junit.servers.tomcat11.junit4.TomcatServerJunit4Runner`

**`com.github.mjeanroy.junit.servers.tomcat.jupiter.TomcatServerExtension`**:
  - Tomcat 8: `com.github.mjeanroy.junit.servers.tomcat8.jupiter.TomcatServerExtension`
  - Tomcat 9: `com.github.mjeanroy.junit.servers.tomcat9.jupiter.TomcatServerExtension`
  - Tomcat 10: `com.github.mjeanroy.junit.servers.tomcat10.jupiter.TomcatServerExtension`
  - Tomcat 11: `com.github.mjeanroy.junit.servers.tomcat11.jupiter.TomcatServerExtension`

**`com.github.mjeanroy.junit.servers.tomcat.jupiter.TomcatTest`**:
  - Tomcat 8: `com.github.mjeanroy.junit.servers.tomcat8.jupiter.TomcatTest`
  - Tomcat 9: `com.github.mjeanroy.junit.servers.tomcat9.jupiter.TomcatTest`
  - Tomcat 10: `com.github.mjeanroy.junit.servers.tomcat10.jupiter.TomcatTest`
  - Tomcat 11: `com.github.mjeanroy.junit.servers.tomcat11.jupiter.TomcatTest`

###### API changes

To support both the `javax.servlet` and the `jakarta.servlet` APIs, the servlet context is now declared as an `Object`:
- `EmbeddedServer#getServletContext()` now returns an `Object`.
- `Hook#onStarted(EmbeddedServer<?> server, ServletContext servletContext)` has been replaced with `Hook#onStarted(EmbeddedServer<?> server, Object servletContext)`.

If you need it, just cast the servlet context to `javax.servlet.ServletContext` (Tomcat 8 and Tomcat 9) or to `jakarta.servlet.ServletContext` (Tomcat 10 and Tomcat 11).
