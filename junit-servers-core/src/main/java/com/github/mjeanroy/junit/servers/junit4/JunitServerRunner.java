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

import com.github.mjeanroy.junit.servers.loggers.Logger;
import com.github.mjeanroy.junit.servers.loggers.LoggerFactory;
import com.github.mjeanroy.junit.servers.servers.AbstractConfiguration;
import com.github.mjeanroy.junit.servers.servers.EmbeddedServer;
import org.junit.rules.TestRule;
import org.junit.runners.BlockJUnit4ClassRunner;
import org.junit.runners.model.InitializationError;

import java.util.List;

import static com.github.mjeanroy.junit.servers.engine.Servers.instantiate;

/// Runner that will start embedded server before all tests, and stop it after all tests.
/// This runner will also add some custom rules to inject data to test classes (i.e. fields annotated with
/// [com.github.mjeanroy.junit.servers.annotations.TestServer],
/// [com.github.mjeanroy.junit.servers.annotations.TestServerConfiguration] or
/// [com.github.mjeanroy.junit.servers.annotations.TestHttpClient]).
///
/// ## How to use?
///
/// Simply set the [JunitServerRunner] class with the JUnit [org.junit.runner.RunWith] annotation:
///
/// ```
///   @RunWith(JunitServerRunner.class)
///   public class MyTest {
///
///     // Get the server
///     @TestServer
///     private EmbeddedServer<?> server;
///
///     // Get a client to query embedded server
///     @TestHttpClient
///     private HttpClient client;
///
///     @Test
///     public void testGET() {
///       HttpResponse rsp = client.prepareGet("/path")
///         .acceptJson()
///         .execute();
///
///       Assert.assertTrue(rsp.status() == 200);
///     }
///   }
/// ```
///
/// ## Should I use the [ServerRule] or the runner?
///
/// The runner should be used, but due to the limitation of JUnit (only one runner can be used), the rule can
/// be used if you need to use a custom runner.
///
/// Note that the [ServerRule] only starts and stops the embedded server: fields annotated with Junit-Servers
/// annotations are not injected.
///
/// @see ServerRule
public class JunitServerRunner extends BlockJUnit4ClassRunner {

	/// Class Logger.
	private static final Logger log = LoggerFactory.getLogger(JunitServerRunner.class);

	/// Embedded server defined before and after tests.
	private final EmbeddedServer<?> server;

	/// Server configuration.
	private final AbstractConfiguration configuration;

	/// Create runner starting an embedded server.
	///
	/// **The embedded server implementation is automatically detected using classpath
	/// detection, so one of the `junit-servers-jetty` or `junit-servers-tomcat` modules must
	/// be added to the classpath. In case of a conflict (i.e. if several implementations are available in the
	/// classpath), the first implementation found will be used.**
	///
	/// The server configuration is read from the static field or static method of the test class annotated with
	/// [com.github.mjeanroy.junit.servers.annotations.TestServerConfiguration] (if any).
	///
	/// @param klass Running class.
	/// @throws InitializationError If the test class is malformed.
	public JunitServerRunner(Class<?> klass) throws InitializationError {
		super(klass);
		this.server = instantiate(klass);
		this.configuration = this.server.getConfiguration();
	}

	/// Create runner with given embedded server.
	///
	/// @param klass Running class.
	/// @param server The embedded server to use.
	/// @throws InitializationError If the test class is malformed.
	protected JunitServerRunner(Class<?> klass, EmbeddedServer<?> server) throws InitializationError {
		super(klass);
		this.server = server;
		this.configuration = server.getConfiguration();
	}

	@Override
	protected List<TestRule> classRules() {
		ServerRule serverRule = new ServerRule(server);

		log.debug("Injecting {} to class rules", serverRule);
		List<TestRule> classRules = super.classRules();
		classRules.add(serverRule);
		return classRules;
	}

	@Override
	protected List<TestRule> getTestRules(Object target) {
		AnnotationsHandlerRule rule = new AnnotationsHandlerRule(target, server, configuration);

		log.debug("Injecting {} to test rules", rule);
		List<TestRule> testRules = super.getTestRules(target);
		testRules.add(rule);
		return testRules;
	}
}
