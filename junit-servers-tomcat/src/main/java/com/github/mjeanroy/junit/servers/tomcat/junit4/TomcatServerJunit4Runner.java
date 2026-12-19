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

package com.github.mjeanroy.junit.servers.tomcat.junit4;

import com.github.mjeanroy.junit.servers.junit4.JunitServerRunner;
import com.github.mjeanroy.junit.servers.loggers.Logger;
import com.github.mjeanroy.junit.servers.loggers.LoggerFactory;
import com.github.mjeanroy.junit.servers.tomcat.EmbeddedTomcat;
import com.github.mjeanroy.junit.servers.tomcat.EmbeddedTomcatFactory;
import org.junit.runners.model.InitializationError;

/// Runner that can be used to start and stop embedded tomcat server.
///
/// Since this runner extends [JunitServerRunner], it has exactly the same features (field injections, etc.).
///
/// @deprecated Use `junit-servers-tomcat-8` instead.
@Deprecated
public class TomcatServerJunit4Runner extends JunitServerRunner {

	/// Class Logger.
	private static final Logger log = LoggerFactory.getLogger(TomcatServerJunit4Runner.class);

	/// Create runner.
	///
	/// @param klass Running class.
	/// @throws InitializationError If the test class is malformed.
	public TomcatServerJunit4Runner(Class<?> klass) throws InitializationError {
		super(klass, instantiate(klass));
		log.warn("{} is deprecated and will be removed in the next major release, use junit-servers-tomcat-8 instead, see https://mjeanroy.dev/junit-servers", TomcatServerJunit4Runner.class);
	}

	/// Instantiate embedded tomcat to be used in tests.
	///
	/// @param klass The tested class.
	/// @return The embedded tomcat.
	private static EmbeddedTomcat instantiate(Class<?> klass) {
		log.debug("Instantiating embedded tomcat for class: {}", klass);
		return EmbeddedTomcatFactory.createFrom(klass);
	}
}
