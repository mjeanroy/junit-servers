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

package com.github.mjeanroy.junit.servers.servers;

/// Specification of embedded server.
///
/// An embedded server:
/// - Can be started, stopped or restarted.
/// - Must provide the port (and URL) that can be used to query resources.
///
/// @param <CONFIGURATION> The type of configuration used by the embedded server implementation.
public interface EmbeddedServer<CONFIGURATION extends AbstractConfiguration> {

	/// Start embedded server.
	/// If server is already started, this method should do nothing.
	///
	/// If the server fails to start, the failure is rethrown and the server is left stopped: implementations
	/// extending [AbstractEmbeddedServer] stop the partially started server, execute the `post` hooks
	/// and restore the system properties before rethrowing.
	void start();

	/// Stop embedded server.
	/// If server is already stopped, this method should do nothing.
	void stop();

	/// Restart embedded server (i.e. stop it, then start it again).
	void restart();

	/// Return server configuration.
	///
	/// @return Configuration.
	CONFIGURATION getConfiguration();

	/// Check if embedded server is started.
	///
	/// @return `true` if embedded server is started, `false` otherwise.
	boolean isStarted();

	/// Get the protocol scheme (`"http"`, `"https"`).
	///
	/// @return Protocol scheme.
	String getScheme();

	/// Get the host, should be `"localhost"`, unless specifically configured.
	///
	/// @return The server hostname.
	String getHost();

	/// Get port used by embedded server.
	///
	/// Note that:
	/// - If the server is not started, the returned port should be the one set in the configuration.
	/// - Otherwise, the "real" port should be returned (the port used by the embedded server).
	///
	/// @return Port.
	int getPort();

	/// Get server context path.
	///
	/// @return Server context path.
	String getPath();

	/// Get URL to query embedded server (i.e. `{scheme}://{host}:{port}{path}`).
	///
	/// @return URL.
	String getUrl();

	/// Get servlet context used within container.
	/// If container is not a servlet container, this method should return `null`.
	///
	/// @return Servlet Context from container.
	Object getServletContext();
}
