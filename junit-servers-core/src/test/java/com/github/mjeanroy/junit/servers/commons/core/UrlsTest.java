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

package com.github.mjeanroy.junit.servers.commons.core;

import com.github.mjeanroy.junit.servers.exceptions.UrlException;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.URISyntaxException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.failBecauseExceptionWasNotThrown;

class UrlsTest {

	@Test
	void it_should_ensure_absolute_path() {
		assertThat(Urls.ensureAbsolutePath(null)).isEqualTo("/");
		assertThat(Urls.ensureAbsolutePath("")).isEqualTo("/");
		assertThat(Urls.ensureAbsolutePath("/")).isEqualTo("/");
		assertThat(Urls.ensureAbsolutePath("/foo")).isEqualTo("/foo");
		assertThat(Urls.ensureAbsolutePath("foo")).isEqualTo("/foo");
	}

	@Test
	void it_should_create_uri_object() {
		String scheme = "http";
		String host = "localhost";
		int port = 80;
		String path = "/foo";

		URI uri = Urls.createUri(scheme, host, port, path);

		assertThat(uri).isNotNull();
		assertThat(uri.getScheme()).isEqualTo(scheme);
		assertThat(uri.getHost()).isEqualTo(host);
		assertThat(uri.getPort()).isEqualTo(port);
		assertThat(uri.getPath()).isEqualTo(path);

		assertThat(uri.getUserInfo()).isNull();
		assertThat(uri.getQuery()).isNull();
		assertThat(uri.getFragment()).isNull();
	}

	@Test
	void it_should_fail_to_create_malformed_uri() {
		String scheme = "http";
		String host = "localhost";
		int port = 80;
		String path = "foo";

		try {
			Urls.createUri(scheme, host, port, path);
			failBecauseExceptionWasNotThrown(UrlException.class);
		}
		catch (UrlException ex) {
			assertThat(ex.getCause()).isNotNull();
			assertThat(ex.getCause()).isExactlyInstanceOf(URISyntaxException.class);

			assertThat(ex.getScheme()).isEqualTo(scheme);
			assertThat(ex.getHost()).isEqualTo(host);
			assertThat(ex.getPort()).isEqualTo(port);
			assertThat(ex.getPath()).isEqualTo(path);
		}
	}

	@Test
	void it_should_remove_path_prefix() {
		assertThat(Urls.removePathPrefix("/app/users", "/app")).isEqualTo("/users");
		assertThat(Urls.removePathPrefix("/app", "/app")).isEmpty();
		assertThat(Urls.removePathPrefix("/app?q=1", "/app")).isEqualTo("?q=1");
		assertThat(Urls.removePathPrefix("/app#top", "/app")).isEqualTo("#top");
		assertThat(Urls.removePathPrefix("/app/users", "/app/")).isEqualTo("users");
		assertThat(Urls.removePathPrefix("/users", "/")).isEqualTo("users");
	}

	@Test
	void it_should_not_remove_partial_path_prefix() {
		assertThat(Urls.removePathPrefix("/application/users", "/app")).isEqualTo("/application/users");
		assertThat(Urls.removePathPrefix("/apples", "/app")).isEqualTo("/apples");
		assertThat(Urls.removePathPrefix("/users", "/app")).isEqualTo("/users");
		assertThat(Urls.removePathPrefix("/users", "")).isEqualTo("/users");
		assertThat(Urls.removePathPrefix("/users", null)).isEqualTo("/users");
		assertThat(Urls.removePathPrefix(null, "/app")).isNull();
	}

	@Test
	void it_should_concatenate_path() {
		assertThat(Urls.concatenatePath(null, null)).isEqualTo("/");
		assertThat(Urls.concatenatePath("", "")).isEqualTo("/");
		assertThat(Urls.concatenatePath("/", null)).isEqualTo("/");
		assertThat(Urls.concatenatePath("/", "")).isEqualTo("/");

		assertThat(Urls.concatenatePath("/", "/foo")).isEqualTo("/foo");
		assertThat(Urls.concatenatePath("/foo", "/bar")).isEqualTo("/foo/bar");
		assertThat(Urls.concatenatePath("/foo/", "/bar")).isEqualTo("/foo/bar");
		assertThat(Urls.concatenatePath("foo", "bar")).isEqualTo("/foo/bar");

		assertThat(Urls.concatenatePath("", "/foo")).isEqualTo("/foo");
		assertThat(Urls.concatenatePath("", "foo")).isEqualTo("/foo");
		assertThat(Urls.concatenatePath(null, "/foo")).isEqualTo("/foo");
		assertThat(Urls.concatenatePath(null, "foo")).isEqualTo("/foo");
	}

	@Test
	void it_should_ensure_that_url_starts_with_http_scheme() {
		assertThat(Urls.startsWithHttpScheme("http://localhost")).isTrue();
		assertThat(Urls.startsWithHttpScheme("HTTP://LOCALHOST")).isTrue();
		assertThat(Urls.startsWithHttpScheme("https://localhost")).isTrue();
		assertThat(Urls.startsWithHttpScheme("HTTPS://LOCALHOST")).isTrue();

		assertThat(Urls.startsWithHttpScheme(null)).isFalse();
		assertThat(Urls.startsWithHttpScheme("")).isFalse();
		assertThat(Urls.startsWithHttpScheme("ftp://localhost")).isFalse();
	}
}
