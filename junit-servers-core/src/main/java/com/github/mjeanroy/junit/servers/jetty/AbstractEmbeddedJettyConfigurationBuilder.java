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

package com.github.mjeanroy.junit.servers.jetty;

import com.github.mjeanroy.junit.servers.servers.AbstractConfigurationBuilder;
import org.eclipse.jetty.util.resource.Resource;

import java.io.File;
import java.util.UUID;

import static com.github.mjeanroy.junit.servers.commons.lang.Preconditions.positive;
import static com.github.mjeanroy.junit.servers.jetty.AbstractEmbeddedJettyConfiguration.DEFAULT_STOP_AT_SHUTDOWN;
import static com.github.mjeanroy.junit.servers.jetty.AbstractEmbeddedJettyConfiguration.DEFAULT_STOP_TIMEOUT;

/// Builder for Jetty configuration settings.
///
/// @param <SELF> Type of extended builder.
/// @param <CONFIG> Type of configuration implementation.
abstract class AbstractEmbeddedJettyConfigurationBuilder<
	SELF extends AbstractEmbeddedJettyConfigurationBuilder<SELF, CONFIG>,
	CONFIG extends AbstractEmbeddedJettyConfiguration
> extends AbstractConfigurationBuilder<SELF, CONFIG> {

	/// Configure the stop timeout in milliseconds: set a graceful stop time.
	///
	/// @see AbstractEmbeddedJettyConfiguration#DEFAULT_STOP_TIMEOUT
	/// @see org.eclipse.jetty.server.Server#setStopTimeout(long)
	private int stopTimeout;

	/// Configure jetty embedded server to stop at shutdown.
	///
	/// If `true`, the server instance will be explicitly stopped when the
	/// JVM is shut down. Otherwise the JVM is stopped with the server running.
	///
	/// @see AbstractEmbeddedJettyConfiguration#DEFAULT_STOP_AT_SHUTDOWN
	/// @see org.eclipse.jetty.server.Server#setStopAtShutdown(boolean)
	private boolean stopAtShutdown;

	/// The base resource for the Jetty context that will be created.
	private Resource baseResource;

	/// The pattern to control which part of the container classpath will
	/// be processed.
	private String containerJarPattern;

	/// The pattern to control which part of the WEB-INF directory classpath will
	/// be processed.
	private String webInfJarPattern;

	/// If `true`, directory listings are returned if no welcome file is found.
	/// Otherwise, a 403 Forbidden response is returned.
	private boolean dirAllowed;

	/// The jetty temp directory.
	private String tempDirectory;

	/// Create builder initialized with default values.
	protected AbstractEmbeddedJettyConfigurationBuilder() {
		stopTimeout = DEFAULT_STOP_TIMEOUT;
		stopAtShutdown = DEFAULT_STOP_AT_SHUTDOWN;
		dirAllowed = true;

		// With jetty < 12.1.0, this was the default (i.e. a `jsp` directory inside the current working directory).
		// With jetty >= 12.1.0, it seems it needs to be explicitly set.
		tempDirectory = new File("jsp").getAbsolutePath();;
	}

	/// Get the Jetty stop timeout (in ms).
	///
	/// @return Stop timeout (in ms).
	public int getStopTimeout() {
		return stopTimeout;
	}

	/// Check if jetty embedded server is configured to stop at shutdown.
	///
	/// @return `true` if jetty is stopped when JVM shuts down, `false` otherwise.
	public boolean isStopAtShutdown() {
		return stopAtShutdown;
	}

	/// Jetty base resource.
	///
	/// @return The base resource for the Jetty context that will be created.
	public Resource getBaseResource() {
		return baseResource;
	}

	/// The pattern to control which part of the container classpath will be processed.
	///
	/// @return The pattern to control which part of the container classpath will be processed.
	public String getContainerJarPattern() {
		return containerJarPattern;
	}

	/// The pattern to control which part of the WEB-INF directory classpath will be processed.
	///
	/// @return The pattern to control which part of the WEB-INF directory classpath will be processed.
	public String getWebInfJarPattern() {
		return webInfJarPattern;
	}

	/// The directory listing flag:
	/// - When `true`, directory listing is enabled.
	/// - When `false`, directory listing is disabled.
	///
	/// @return `true` if directory listing is enabled, `false` otherwise.
	public boolean isDirAllowed() {
		return dirAllowed;
	}

	/// Get Jetty temp directory.
	///
	/// @return Jetty temp directory.
	public String getTempDirectory() {
		return tempDirectory;
	}

	/// Update `stopTimeout` value.
	///
	/// @param stopTimeout New stop timeout value (in milliseconds).
	/// @return this
	/// @throws IllegalArgumentException If `stopTimeout` is negative.
	public SELF withStopTimeout(int stopTimeout) {
		this.stopTimeout = positive(stopTimeout, "stopTimeout");
		return self();
	}

	/// Set `stopAtShutdown` to `false`.
	///
	/// @return this
	public SELF disableStopAtShutdown() {
		return toggleStopAtShutdown(false);
	}

	/// Set `stopAtShutdown` to `true`.
	///
	/// @return this
	public SELF enableStopAtShutdown() {
		return toggleStopAtShutdown(true);
	}

	/// Toggle `stopAtShutdown`.
	///
	/// @param stopAtShutdown New [#stopAtShutdown] value.
	/// @return this
	private SELF toggleStopAtShutdown(boolean stopAtShutdown) {
		this.stopAtShutdown = stopAtShutdown;
		return self();
	}

	/// Change `baseResource` value.
	///
	/// @param resource New jetty base resource (if `null`, the webapp path will be used).
	/// @return this
	public SELF withBaseResource(Resource resource) {
		this.baseResource = resource;
		return self();
	}

	/// Change `containerJarPattern` value.
	///
	/// @param containerJarPattern The container JAR pattern.
	/// @return this
	public SELF withContainerJarPattern(String containerJarPattern) {
		this.containerJarPattern = containerJarPattern;
		return self();
	}

	/// Change `webInfJarPattern` value.
	///
	/// @param webInfJarPattern The WEB-INF JAR pattern.
	/// @return this
	public SELF withWebInfJarPattern(String webInfJarPattern) {
		this.webInfJarPattern = webInfJarPattern;
		return self();
	}

	/// Change `dirAllowed` value.
	///
	/// @param dirAllowed Directory listing flag.
	/// @return this
	public SELF withDirAllowed(boolean dirAllowed) {
		this.dirAllowed = dirAllowed;
		return self();
	}

	/// Change `tempDirectory` value.
	///
	/// @param tempDirectory Jetty temp directory.
	/// @return this
	public SELF withTempDirectory(String tempDirectory) {
		this.tempDirectory = tempDirectory;
		return self();
	}

	/// Change `tempDirectory` value to use a random directory inside `java.io.tmpdir`.
	///
	/// @return this
	public SELF withRandomTempDirectory() {
		this.tempDirectory = System.getProperty("java.io.tmpdir") + "/" + UUID.randomUUID();
		return self();
	}
}
