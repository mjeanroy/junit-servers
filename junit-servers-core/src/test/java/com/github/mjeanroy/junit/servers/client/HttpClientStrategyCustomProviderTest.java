/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2014-2023 <mickael.jeanroy@gmail.com>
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

package com.github.mjeanroy.junit.servers.client;

import com.github.mjeanroy.junit.servers.servers.AbstractConfiguration;
import com.github.mjeanroy.junit.servers.servers.EmbeddedServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Proxy;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

/// Test [HttpClientStrategy#AUTO] when no HTTP client library is available on the classpath.
///
/// The test classpath contains every supported HTTP client library, so [HttpClientStrategy] is loaded
/// in an isolated classloader containing only the junit-servers classes (and, optionally, a custom
/// [HttpClientProvider] registered using the Service Provider Interface).
class HttpClientStrategyCustomProviderTest {

	@Test
	void it_should_not_support_auto_strategy_without_http_client_library_nor_custom_provider() throws Exception {
		URL[] classpath = new URL[]{
			locationOf(HttpClientStrategy.class),
		};

		assertThat(autoSupport(classpath)).isFalse();
	}

	@Test
	void it_should_support_auto_strategy_with_custom_provider_only(@TempDir Path tmp) throws Exception {
		Path services = Files.createDirectories(tmp.resolve("META-INF").resolve("services"));
		Files.write(
			services.resolve(HttpClientProvider.class.getName()),
			FakeHttpClientProvider.class.getName().getBytes(StandardCharsets.UTF_8)
		);

		URL[] classpath = new URL[]{
			locationOf(HttpClientStrategy.class),
			locationOf(FakeHttpClientProvider.class),
			tmp.toUri().toURL(),
		};

		assertThat(autoSupport(classpath)).isTrue();
		assertThat(autoBuild(classpath)).isEqualTo(FakeHttpClientProvider.class.getName());
	}

	/// Get `HttpClientStrategy.AUTO.support()` with given classpath.
	///
	/// @param classpath The classpath.
	/// @return The result of `HttpClientStrategy.AUTO.support()`.
	private static boolean autoSupport(URL[] classpath) throws Exception {
		return (Boolean) invokeAuto(classpath, "support");
	}

	/// Run `HttpClientStrategy.AUTO.build(null)` with given classpath, and return the string
	/// representation of the created HTTP client (or `null` if the created client is `null`).
	///
	/// @param classpath The classpath.
	/// @return The string representation of the created HTTP client.
	private static String autoBuild(URL[] classpath) throws Exception {
		return (String) invokeAuto(classpath, "build");
	}

	private static Object invokeAuto(URL[] classpath, String methodName) throws Exception {
		Thread thread = Thread.currentThread();
		ClassLoader contextClassLoader = thread.getContextClassLoader();

		// Use the bootstrap classloader as parent, so that no HTTP client library can be found.
		try (URLClassLoader classLoader = new URLClassLoader(classpath, null)) {
			thread.setContextClassLoader(classLoader);

			Class<?> strategyClass = Class.forName(HttpClientStrategy.class.getName(), true, classLoader);
			Object auto = strategyClass.getField("AUTO").get(null);

			if (methodName.equals("support")) {
				return strategyClass.getMethod("support").invoke(auto);
			}

			Class<?> serverClass = Class.forName(EmbeddedServer.class.getName(), false, classLoader);
			Object client = strategyClass.getMethod("build", serverClass).invoke(auto, (Object) null);
			return client == null ? null : client.toString();
		}
		finally {
			thread.setContextClassLoader(contextClassLoader);
		}
	}

	private static URL locationOf(Class<?> klass) {
		return klass.getProtectionDomain().getCodeSource().getLocation();
	}

	/// A custom [HttpClientProvider], registered using the Service Provider Interface in tests.
	///
	/// It does not create a real HTTP client: it returns a fake client, whose `toString()` returns the
	/// provider class name, so that the test can check that the provider has been used.
	public static class FakeHttpClientProvider implements HttpClientProvider {
		/// Create provider.
		public FakeHttpClientProvider() {
		}

		@Override
		public HttpClient instantiate(EmbeddedServer<? extends AbstractConfiguration> server) {
			return fakeHttpClient();
		}

		@Override
		public HttpClient instantiate(HttpClientConfiguration configuration, EmbeddedServer<? extends AbstractConfiguration> server) {
			return fakeHttpClient();
		}

		private static HttpClient fakeHttpClient() {
			return (HttpClient) Proxy.newProxyInstance(
				HttpClient.class.getClassLoader(),
				new Class<?>[]{HttpClient.class},
				(proxy, method, args) -> {
					if (method.getName().equals("toString")) {
						return FakeHttpClientProvider.class.getName();
					}

					throw new UnsupportedOperationException(method.getName());
				}
			);
		}
	}
}
