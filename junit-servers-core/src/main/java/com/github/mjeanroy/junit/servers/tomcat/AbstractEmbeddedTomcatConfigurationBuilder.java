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

import com.github.mjeanroy.junit.servers.servers.AbstractConfigurationBuilder;

import static com.github.mjeanroy.junit.servers.commons.lang.Preconditions.notNull;
import static com.github.mjeanroy.junit.servers.tomcat.AbstractEmbeddedTomcatConfiguration.DEFAULT_BASE_DIR;
import static com.github.mjeanroy.junit.servers.tomcat.AbstractEmbeddedTomcatConfiguration.DEFAULT_CLASSPATH;
import static com.github.mjeanroy.junit.servers.tomcat.AbstractEmbeddedTomcatConfiguration.DEFAULT_ENABLE_NAMING;
import static com.github.mjeanroy.junit.servers.tomcat.AbstractEmbeddedTomcatConfiguration.DEFAULT_FORCE_META_INF;
import static com.github.mjeanroy.junit.servers.tomcat.AbstractEmbeddedTomcatConfiguration.DEFAULT_KEEP_BASE_DIR;

/// Builder for Tomcat configuration settings.
///
/// @param <SELF> Type of extended builder.
/// @param <CONFIG> Type of configuration implementation.
abstract class AbstractEmbeddedTomcatConfigurationBuilder<
	SELF extends AbstractConfigurationBuilder<SELF, CONFIG>,
	CONFIG extends AbstractEmbeddedTomcatConfiguration
> extends AbstractConfigurationBuilder<SELF, CONFIG> {

	/// The tomcat baseDir configuration: this directory is where tomcat will store
	/// temporary files.
	///
	/// Default is [AbstractEmbeddedTomcatConfiguration#DEFAULT_BASE_DIR].
	///
	/// @see AbstractEmbeddedTomcatConfiguration#DEFAULT_BASE_DIR
	/// @see org.apache.catalina.startup.Tomcat#setBaseDir(String)
	private String baseDir;

	/// Keep tomcat base directory content on server stop.
	/// Default is [AbstractEmbeddedTomcatConfiguration#DEFAULT_KEEP_BASE_DIR].
	///
	/// @see AbstractEmbeddedTomcatConfiguration#DEFAULT_KEEP_BASE_DIR
	private boolean keepBaseDir = DEFAULT_KEEP_BASE_DIR;

	/// Enable/Disable naming: this is a flag to enable JNDI naming.
	/// Default is [AbstractEmbeddedTomcatConfiguration#DEFAULT_ENABLE_NAMING].
	///
	/// @see AbstractEmbeddedTomcatConfiguration#DEFAULT_ENABLE_NAMING
	/// @see org.apache.catalina.startup.Tomcat#enableNaming()
	private boolean enableNaming;

	/// Force the creation of the `META-INF` directory if it does not exist
	/// in the classpath.
	/// Default is [AbstractEmbeddedTomcatConfiguration#DEFAULT_FORCE_META_INF].
	private boolean forceMetaInf;

	/// Create builder initialized with default values.
	///
	/// Note that, unlike other embedded servers, the default classpath is
	/// [AbstractEmbeddedTomcatConfiguration#DEFAULT_CLASSPATH] (i.e. `./target/classes`).
	AbstractEmbeddedTomcatConfigurationBuilder() {
		baseDir = DEFAULT_BASE_DIR;
		enableNaming = DEFAULT_ENABLE_NAMING;
		forceMetaInf = DEFAULT_FORCE_META_INF;

		withClasspath(DEFAULT_CLASSPATH);
	}

	/// Get the tomcat base directory.
	///
	/// @return The tomcat base directory.
	public String getBaseDir() {
		return baseDir;
	}

	/// Keep tomcat base directory content on server stop.
	///
	/// @return `true` if tomcat base directory is preserved on server stop, `false` otherwise.
	public boolean isKeepBaseDir() {
		return keepBaseDir;
	}

	/// Flag to enable/disable JNDI naming.
	///
	/// @return `true` if JNDI naming is enabled, `false` otherwise.
	public boolean isEnableNaming() {
		return enableNaming;
	}

	/// Flag used to force the creation of the META-INF directory
	/// if it does not exist in the classpath.
	///
	/// @return `true` to force the creation of the META-INF directory, `false` otherwise.
	public boolean isForceMetaInf() {
		return forceMetaInf;
	}

	/// Change tomcat base directory.
	///
	/// @param baseDir Base directory.
	/// @return this.
	/// @throws NullPointerException If `baseDir` is `null`.
	public SELF withBaseDir(String baseDir) {
		this.baseDir = notNull(baseDir, "baseDir");
		return self();
	}

	/// Keep tomcat base directory content on server stop.
	///
	/// @return this.
	public SELF keepBaseDir() {
		this.keepBaseDir = true;
		return self();
	}

	/// Delete tomcat base directory on server stop.
	///
	/// @return this.
	public SELF deleteBaseDir() {
		this.keepBaseDir = false;
		return self();
	}

	/// Enable naming (i.e. enable JNDI) on tomcat server.
	///
	/// @return this.
	public SELF enableNaming() {
		return toggleNaming(true);
	}

	/// Disable naming (i.e. disable JNDI) on tomcat server.
	///
	/// @return this.
	public SELF disableNaming() {
		return toggleNaming(false);
	}

	/// Enable META-INF creation (in the additional classpath entry, if it does not exist).
	///
	/// @return this.
	public SELF enableForceMetaInf() {
		return toggleMetaInf(true);
	}

	/// Disable META-INF creation.
	///
	/// @return this.
	public SELF disableForceMetaInf() {
		return toggleMetaInf(false);
	}

	/// Update JNDI naming flag:
	/// - Use `true` to enable JNDI naming.
	/// - Use `false` to disable JNDI naming.
	///
	/// @param enableNaming The JNDI naming flag.
	/// @return this.
	private SELF toggleNaming(boolean enableNaming) {
		this.enableNaming = enableNaming;
		return self();
	}

	/// Update META-INF directory flag:
	/// - Use `true` to force the creation of the `META-INF` directory.
	/// - Use `false` to not do anything.
	///
	/// @param forceMetaInf The flag value.
	/// @return this.
	private SELF toggleMetaInf(boolean forceMetaInf) {
		this.forceMetaInf = forceMetaInf;
		return self();
	}
}
