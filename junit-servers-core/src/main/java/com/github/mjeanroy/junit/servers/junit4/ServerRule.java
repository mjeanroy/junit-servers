/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2014-2026 <mickael.jeanroy@gmail.com>
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 * THE SOFTWARE.
 */

package com.github.mjeanroy.junit.servers.junit4;

import com.github.mjeanroy.junit.servers.client.HttpClient;
import com.github.mjeanroy.junit.servers.commons.lang.ToStringBuilder;
import com.github.mjeanroy.junit.servers.engine.EmbeddedServerRunner;
import com.github.mjeanroy.junit.servers.servers.AbstractConfiguration;
import com.github.mjeanroy.junit.servers.servers.EmbeddedServer;

/// Rule that can be used to start and stop embedded server.
/// This rule is automatically used if the [JunitServerRunner] is used.
///
/// This rule should be used as a [org.junit.ClassRule] to start embedded container before all tests and shut it
/// down after all tests. Here is an example using automatic classpath detection:
///
/// ```
///   public class Test {
///     @ClassRule
///     public static ServerRule serverRule = new ServerRule();
///
///     @Test
///     public void it_should_have_a_port() {
///       assertTrue(serverRule.getPort() > 0);
///     }
///   }
/// ```
///
/// Note that, unlike [JunitServerRunner], this rule does not inject fields annotated with Junit-Servers
/// annotations.
public class ServerRule extends AbstractRule {

	/// The test engine.
	private final EmbeddedServerRunner adapter;

	/// Create rule with default embedded server.
	///
	/// Embedded server implementation is chosen using
	/// the service provider interface from the JDK.
	///
	/// The server will automatically use the default configuration,
	/// to specify a custom configuration, use [#ServerRule(AbstractConfiguration)] constructor.
	public ServerRule() {
		this.adapter = new EmbeddedServerRunner();
	}

	/// Create rule with embedded server configuration.
	///
	/// Embedded server implementation is chosen using
	/// the service provider interface from the JDK.
	///
	/// @param configuration Server configuration (may be `null` to use the default configuration).
	public ServerRule(AbstractConfiguration configuration) {
		this.adapter = new EmbeddedServerRunner(configuration);
	}

	/// Create rule with an embedded server.
	///
	/// @param server Embedded server, not null.
	/// @throws NullPointerException If `server` is `null`.
	public ServerRule(EmbeddedServer<?> server) {
		this.adapter = new EmbeddedServerRunner(server);
	}

	@Override
	protected void before() {
		adapter.beforeAll();
	}

	@Override
	protected void after() {
		adapter.afterAll();
	}

	/// Start embedded server.
	///
	/// @see EmbeddedServer#start()
	public void start() {
		adapter.start();
	}

	/// Stop embedded server (HTTP clients returned by [#getClient()] are also destroyed).
	///
	/// @see EmbeddedServer#stop()
	public void stop() {
		adapter.stop();
	}

	/// Restart embedded server.
	///
	/// @see EmbeddedServer#restart()
	public void restart() {
		adapter.restart();
	}

	/// Check if embedded server is started.
	///
	/// @return `true` if embedded server is started, `false` otherwise.
	/// @see EmbeddedServer#isStarted()
	public boolean isStarted() {
		return adapter.isStarted();
	}

	/// Get embedded server scheme (i.e. `"http"` or `"https"`).
	///
	/// @return Scheme.
	/// @see EmbeddedServer#getScheme()
	public String getScheme() {
		return adapter.getScheme();
	}

	/// Get embedded server host (should be `"localhost"`).
	///
	/// @return Host.
	/// @see EmbeddedServer#getHost()
	public String getHost() {
		return adapter.getHost();
	}

	/// Get port used by embedded server.
	///
	/// Note that:
	/// - If the server is not started, the returned port is the one set in the configuration.
	/// - Otherwise, the "real" port is returned (the port used by the embedded server).
	///
	/// @return The port.
	/// @see EmbeddedServer#getPort()
	public int getPort() {
		return adapter.getPort();
	}

	/// Get path defined on embedded server.
	///
	/// @return Path.
	/// @see EmbeddedServer#getPath()
	public String getPath() {
		return adapter.getPath();
	}

	/// Get URL used to query embedded server.
	///
	/// @return URL.
	/// @see EmbeddedServer#getUrl()
	public String getUrl() {
		return adapter.getUrl();
	}

	/// Get embedded server.
	///
	/// @return Server.
	public EmbeddedServer<?> getServer() {
		return adapter.getServer();
	}

	/// Returns HTTP client that can be used against embedded server (the client is automatically
	/// destroyed when the server is stopped).
	///
	/// @return The HTTP client.
	/// @throws UnsupportedOperationException If the client cannot be returned because of missing implementation.
	public HttpClient getClient() {
		return adapter.getClient();
	}

	@Override
	public String toString() {
		return ToStringBuilder.create(getClass())
			.append("adapter", adapter)
			.build();
	}
}
