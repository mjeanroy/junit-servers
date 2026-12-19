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

import com.github.mjeanroy.junit.servers.commons.lang.ToStringBuilder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.github.mjeanroy.junit.servers.commons.io.Ios.toFilePath;
import static com.github.mjeanroy.junit.servers.commons.lang.Preconditions.notNull;
import static com.github.mjeanroy.junit.servers.commons.lang.Preconditions.positive;
import static java.util.Collections.emptyList;
import static java.util.Collections.emptyMap;
import static java.util.Collections.unmodifiableList;
import static java.util.Collections.unmodifiableMap;

/// Generic configuration that should be extended for
/// each custom embedded server.
public abstract class AbstractConfiguration {

	/// The default path.
	static final String DEFAULT_PATH = "/";

	/// The default webapp value.
	static final String DEFAULT_WEBAPP = toFilePath("src", "main", "webapp");

	/// The default classpath.
	static final String DEFAULT_CLASSPATH = ".";

	/// The default port: zero means that a random port will be assigned.
	static final int DEFAULT_PORT = 0;

	/// Server path (i.e. the context path).
	/// This path is "/" by default, but it can be customized (in which case, the path
	/// will have to be used as a prefix to query the application).
	private final String path;

	/// Webapp Path.
	///
	/// By default, the path follows the Maven convention and is
	/// set to "src/main/webapp".
	///
	/// Path should be customized if the project does not follow the Maven
	/// convention or if the webapp is located in a Maven sub-module.
	private final String webapp;

	/// Server port, default is to use a random port.
	///
	/// Use this configuration to define a specific port, otherwise
	/// a random port is used, to be sure that the application starts on an
	/// available port.
	private final int port;

	/// Additional classpath.
	///
	/// The path will be added to application classpath
	/// before server is started.
	///
	/// This additional classpath entry is useful to start an
	/// application configured with Java configuration instead
	/// of a "classic" web.xml file.
	private final String classpath;

	/// Additional classloader used to load the application classes (may be `null`).
	///
	/// When set, classes and resources are first looked up in this classloader, then in the current
	/// thread context classloader.
	private final ClassLoader parentClassLoader;

	/// Map of system properties to set before server starts.
	///
	/// These properties could also be set / unset using
	/// custom hooks but since it is a common task, this is
	/// supported under the hood.
	///
	/// Note that these properties will be set (using [System#setProperty(String, String)]) before the
	/// embedded server is started, and restored to their previous values (or cleared if they were not set)
	/// after the server is stopped.
	private final Map<String, String> envProperties;

	/// Execution hooks.
	///
	/// These hooks will be executed during server start and stop
	/// phases, in the order they were added.
	///
	/// Be careful: these hooks should be thread safe.
	private final List<Hook> hooks;

	/// The path to the custom descriptor file (a.k.a. web.xml), may be `null`.
	private final String overrideDescriptor;

	/// Initialize configuration with default values.
	protected AbstractConfiguration() {
		this.classpath = DEFAULT_CLASSPATH;
		this.path = DEFAULT_PATH;
		this.webapp = DEFAULT_WEBAPP;
		this.port = DEFAULT_PORT;
		this.envProperties = emptyMap();
		this.hooks = emptyList();
		this.parentClassLoader = null;
		this.overrideDescriptor = null;
	}

	/// Initialize configuration.
	///
	/// @param classpath New [#classpath] value.
	/// @param path New [#path] value.
	/// @param webapp New [#webapp] value.
	/// @param port New [#port] value.
	/// @param envProperties New [#envProperties] value.
	/// @param hooks New [#hooks] value.
	/// @param parentClassLoader New [#parentClassLoader] value.
	/// @param overrideDescriptor New [#overrideDescriptor] value.
	/// @throws NullPointerException If `classpath`, `path` or `webapp` is `null`.
	/// @throws IllegalArgumentException If `port` is strictly lower than zero.
	protected AbstractConfiguration(
		String classpath,
		String path,
		String webapp,
		int port,
		Map<String, String> envProperties,
		List<Hook> hooks,
		ClassLoader parentClassLoader,
		String overrideDescriptor) {

		this.classpath = notNull(classpath, "classpath");
		this.path = notNull(path, "path");
		this.webapp = notNull(webapp, "webapp");
		this.port = positive(port, "port");
		this.envProperties = new LinkedHashMap<>(envProperties);
		this.hooks = new ArrayList<>(hooks);
		this.parentClassLoader = parentClassLoader;
		this.overrideDescriptor = overrideDescriptor;
	}

	/// Get [#path].
	///
	/// @return Returns [#path]
	public String getPath() {
		return path;
	}

	/// Get [#webapp].
	///
	/// @return Returns [#webapp]
	public String getWebapp() {
		return webapp;
	}

	/// Get [#classpath].
	///
	/// @return Returns [#classpath]
	public String getClasspath() {
		return classpath;
	}

	/// Get [#parentClassLoader].
	///
	/// @return Returns [#parentClassLoader]
	public ClassLoader getParentClassLoader() {
		return parentClassLoader;
	}

	/// Get [#port].
	///
	/// @return Returns [#port]
	public int getPort() {
		return port;
	}

	/// Get [#overrideDescriptor].
	///
	/// @return Returns [#overrideDescriptor]
	public String getOverrideDescriptor() {
		return overrideDescriptor;
	}

	/// Get [#envProperties] as a non-modifiable map.
	///
	/// @return Returns [#envProperties]
	public Map<String, String> getEnvProperties() {
		return unmodifiableMap(envProperties);
	}

	/// Get [#hooks] as a non-modifiable list.
	///
	/// @return Returns [#hooks]
	public List<Hook> getHooks() {
		return unmodifiableList(hooks);
	}

	@Override
	public boolean equals(Object o) {
		if (o == this) {
			return true;
		}

		if (o instanceof AbstractConfiguration) {
			AbstractConfiguration c = (AbstractConfiguration) o;
			return c.canEqual(this) &&
				Objects.equals(port, c.port) &&
				Objects.equals(path, c.path) &&
				Objects.equals(webapp, c.webapp) &&
				Objects.equals(classpath, c.classpath) &&
				Objects.equals(envProperties, c.envProperties) &&
				Objects.equals(hooks, c.hooks) &&
				Objects.equals(overrideDescriptor, c.overrideDescriptor) &&
				Objects.equals(parentClassLoader, c.parentClassLoader);
		}

		return false;
	}

	/// Ensure that an object can be equal to the current instance.
	///
	/// @param o The tested object.
	/// @return `true` if `o` can be equal to `this`, `false` otherwise.
	protected boolean canEqual(Object o) {
		return getClass().isInstance(o);
	}

	@Override
	public int hashCode() {
		return Objects.hash(port, path, webapp, classpath, envProperties, hooks, overrideDescriptor, parentClassLoader);
	}

	@Override
	public String toString() {
		return ToStringBuilder.create(getClass())
			.append("port", port)
			.append("path", path)
			.append("webapp", webapp)
			.append("classpath", classpath)
			.append("overrideDescriptor", overrideDescriptor)
			.append("parentClassLoader", parentClassLoader)
			.build();
	}
}
