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

package com.github.mjeanroy.junit.servers.annotations;

import com.github.mjeanroy.junit.servers.client.HttpClientConfiguration;
import com.github.mjeanroy.junit.servers.client.HttpClientConfigurationFactory;
import com.github.mjeanroy.junit.servers.client.HttpClientStrategy;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/// Annotation that can be used to inject an HTTP client that can be used to query the embedded server.
///
/// This annotation can be used on a field of the test class, or on a parameter of a test method (with
/// the JUnit Jupiter extension). Injected clients are automatically destroyed, there is no need to destroy
/// them manually.
@Retention(RetentionPolicy.RUNTIME)
@Target({
	ElementType.FIELD,
	ElementType.PARAMETER,
	ElementType.ANNOTATION_TYPE,
})
@Documented
@Inherited
public @interface TestHttpClient {

	/// Get the strategy to use to build the HTTP client.
	///
	/// Default is [HttpClientStrategy#AUTO]: classpath detection
	/// will be used to instantiate the appropriate client implementation.
	///
	/// @return Strategy, default is [HttpClientStrategy#AUTO].
	HttpClientStrategy strategy() default HttpClientStrategy.AUTO;

	/// The configuration factory used to create the configuration of the HTTP client.
	///
	/// The factory class must have a public no-argument constructor.
	///
	/// @return The HTTP Client configuration factory.
	Class<? extends HttpClientConfigurationFactory> configuration() default DefaultHttpClientConfigurationFactory.class;

	/// The default implementation, that just returns the default configuration.
	///
	/// @see HttpClientConfiguration#defaultConfiguration()
	class DefaultHttpClientConfigurationFactory implements HttpClientConfigurationFactory {
		/// Create factory.
		public DefaultHttpClientConfigurationFactory() {
		}

		@Override
		public HttpClientConfiguration build() {
			return HttpClientConfiguration.defaultConfiguration();
		}
	}
}
