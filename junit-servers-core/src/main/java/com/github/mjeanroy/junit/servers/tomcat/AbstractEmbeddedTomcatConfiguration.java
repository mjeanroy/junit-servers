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

package com.github.mjeanroy.junit.servers.tomcat;

import com.github.mjeanroy.junit.servers.commons.lang.ToStringBuilder;
import com.github.mjeanroy.junit.servers.servers.AbstractConfiguration;

import java.util.Objects;

/// Tomcat configuration settings.
abstract class AbstractEmbeddedTomcatConfiguration extends AbstractConfiguration {

	static final String DEFAULT_CLASSPATH = "./target/classes";
	static final String DEFAULT_BASE_DIR = "./tomcat-work";
	static final boolean DEFAULT_KEEP_BASE_DIR = false;
	static final boolean DEFAULT_ENABLE_NAMING = true;
	static final boolean DEFAULT_FORCE_META_INF = true;

	/// Tomcat Base Directory: this directory is where tomcat will store
	/// temporary files (default is `./tomcat-work`).
	///
	/// @see org.apache.catalina.startup.Tomcat#setBaseDir(String)
	private final String baseDir;

	/// Keep Tomcat Base Directory content on server stop (default is `false`, i.e. directory is deleted).
	private final boolean keepBaseDir;

	/// Flag used to enable / disable naming.
	/// This is a flag to enable JNDI naming (enabled by default).
	///
	/// @see org.apache.catalina.startup.Tomcat#enableNaming()
	private final boolean enableNaming;

	/// Flag used to force META-INF directory creation
	/// for additional classpath entries (enabled by default).
	private final boolean forceMetaInf;

	/// Build new tomcat configuration.
	///
	/// @param builder Builder object.
	AbstractEmbeddedTomcatConfiguration(
			AbstractEmbeddedTomcatConfigurationBuilder<?, ?> builder
	) {
		super(
			builder.getClasspath(),
			builder.getPath(),
			builder.getWebapp(),
			builder.getPort(),
			builder.getEnvProperties(),
			builder.getHooks(),
			builder.getParentClassLoader(),
			builder.getOverrideDescriptor()
		);

		this.baseDir = builder.getBaseDir();
		this.keepBaseDir = builder.isKeepBaseDir();
		this.enableNaming = builder.isEnableNaming();
		this.forceMetaInf = builder.isForceMetaInf();
	}

	/// Get tomcat base directory.
	///
	/// @return Tomcat base directory.
	public String getBaseDir() {
		return baseDir;
	}

	/// Get the base dir cleanup flag:
	/// - `true` if the tomcat base dir is kept when server stops.
	/// - `false` if the tomcat base dir is deleted when server stops (the default).
	///
	/// @return `true` if tomcat base dir is kept when server stops, `false` if it is deleted.
	public boolean isKeepBaseDir() {
		return keepBaseDir;
	}

	/// Get the JNDI flag:
	/// - `true` if JNDI naming is enabled.
	/// - `false` if JNDI naming is disabled.
	///
	/// @return `true` if JNDI naming is enabled, `false` otherwise.
	public boolean isEnableNaming() {
		return enableNaming;
	}

	/// Get the META-INF directory flag:
	/// - `true` if META-INF directory creation is enforced (in the additional classpath entry).
	/// - `false` otherwise.
	///
	/// @return `true` if the `META-INF` directory creation is enforced, `false` otherwise.
	public boolean isForceMetaInf() {
		return forceMetaInf;
	}

	@Override
	public String toString() {
		return ToStringBuilder.create(getClass())
			.append("port", getPort())
			.append("path", getPath())
			.append("webapp", getWebapp())
			.append("classpath", getClasspath())
			.append("overrideDescriptor", getOverrideDescriptor())
			.append("parentClassLoader", getParentClassLoader())
			.append("baseDir", baseDir)
			.append("keepBaseDir", keepBaseDir)
			.append("enableNaming", enableNaming)
			.append("forceMetaInf", forceMetaInf)
			.build();
	}

	@Override
	public boolean equals(Object o) {
		if (o == this) {
			return true;
		}

		if (o instanceof AbstractEmbeddedTomcatConfiguration) {
			AbstractEmbeddedTomcatConfiguration c = (AbstractEmbeddedTomcatConfiguration) o;
			return c.canEqual(this)
				&& super.equals(c)
				&& Objects.equals(baseDir, c.baseDir)
				&& Objects.equals(keepBaseDir, c.keepBaseDir)
				&& Objects.equals(enableNaming, c.enableNaming)
				&& Objects.equals(forceMetaInf, c.forceMetaInf);
		}

		return false;
	}

	@Override
	public int hashCode() {
		return Objects.hash(
				super.hashCode(),
				baseDir,
				keepBaseDir,
				enableNaming,
				forceMetaInf
		);
	}
}
