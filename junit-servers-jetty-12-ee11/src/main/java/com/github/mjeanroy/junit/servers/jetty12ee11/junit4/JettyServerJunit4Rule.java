/*
 * The MIT License (MIT)
 *
 * Copyright (c) 2014-2022 <mickael.jeanroy@gmail.com>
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

package com.github.mjeanroy.junit.servers.jetty12ee11.junit4;

import com.github.mjeanroy.junit.servers.jetty12ee11.EmbeddedJetty;
import com.github.mjeanroy.junit.servers.junit4.ServerRule;
import com.github.mjeanroy.junit.servers.jetty.EmbeddedJettyConfiguration;

/// Rule that can be used to start and stop embedded jetty server.
public class JettyServerJunit4Rule extends ServerRule {
	/// Create rule.
	///
	/// @param jetty Jetty Embedded Server.
	/// @throws NullPointerException If `jetty` is `null`.
	public JettyServerJunit4Rule(EmbeddedJetty jetty) {
		super(jetty);
	}

	/// Create rule using jetty as embedded server.
	public JettyServerJunit4Rule() {
		this(new EmbeddedJetty());
	}

	/// Create rule.
	///
	/// @param configuration Jetty Configuration.
	/// @throws NullPointerException If `configuration` is `null`.
	public JettyServerJunit4Rule(EmbeddedJettyConfiguration configuration) {
		this(new EmbeddedJetty(configuration));
	}
}
