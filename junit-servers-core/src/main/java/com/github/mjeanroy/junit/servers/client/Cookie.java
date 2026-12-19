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

package com.github.mjeanroy.junit.servers.client;

import com.github.mjeanroy.junit.servers.commons.lang.ToStringBuilder;

import java.util.Objects;

/// An HTTP cookie.
///
/// To build a cookie, use:
/// - The [Builder] API,
/// - Or one of the static factories in [Cookies] class.
///
/// Using the builder is easy:
///
/// ```
///  Cookie cookie = new Cookie.Builder("name", "value")
///    .domain("domain")
///    .path("path")
///    .secure(true) // Defaults to false.
///    .httpOnly(true) // Defaults to false.
///    .maxAge(3600)
///    .expires(tt.getTime())
///    .build();
/// ```
///
/// You can also use one of the static factories:
///
/// ```
///  Cookie c1 = Cookies.cookie("name", "value");
///  Cookie c2 = Cookies.cookie("name", "value", "domain", "path", expires, maxAge, true, true);
/// ```
public class Cookie {

	/// Cookie name.
	private final String name;

	/// Cookie value.
	private final String value;

	/// Cookie domain (may be `null`).
	private final String domain;

	/// Cookie path (may be `null`).
	private final String path;

	/// Cookie expires value (may be `null`).
	private final Long expires;

	/// Cookie max age (may be `null`).
	private final Long maxAge;

	/// Secure flag.
	private final boolean secure;

	/// HTTP-only flag.
	private final boolean httpOnly;

	// Use static factories
	private Cookie(String name, String value, String domain, String path, boolean secure, boolean httpOnly, Long expires, Long maxAge) {
		this.name = name;
		this.value = value;
		this.domain = domain;
		this.path = path;
		this.expires = expires;
		this.maxAge = maxAge;
		this.secure = secure;
		this.httpOnly = httpOnly;
	}

	/// Get cookie name.
	///
	/// @return Cookie name.
	public String getName() {
		return name;
	}

	/// Get cookie value.
	///
	/// @return Cookie value.
	public String getValue() {
		return value;
	}

	/// Get cookie domain.
	///
	/// @return Cookie domain, may be `null`.
	public String getDomain() {
		return domain;
	}

	/// Get cookie path.
	///
	/// @return Cookie path, may be `null`.
	public String getPath() {
		return path;
	}

	/// Get cookie expires value.
	/// The value is a timestamp (in milliseconds).
	///
	/// If value is `null` (or lower than zero), it means that expires
	/// value has not been set on cookie.
	///
	/// @return Expires value, may be `null`.
	public Long getExpires() {
		return expires;
	}

	/// Cookie max age.
	/// This is the max validity time in seconds.
	///
	/// @return Max age value, may be `null`.
	public Long getMaxAge() {
		return maxAge;
	}

	/// Cookie secure flag.
	///
	/// @return Secure flag.
	public boolean isSecure() {
		return secure;
	}

	/// Cookie HTTP-only flag.
	///
	/// @return HTTP-only flag.
	public boolean isHttpOnly() {
		return httpOnly;
	}

	@Override
	public boolean equals(Object o) {
		if (o == this) {
			return true;
		}

		if (o instanceof Cookie) {
			Cookie c = (Cookie) o;
			return Objects.equals(name, c.name) &&
				Objects.equals(value, c.value) &&
				Objects.equals(domain, c.domain) &&
				Objects.equals(path, c.path) &&
				Objects.equals(expires, c.expires) &&
				Objects.equals(maxAge, c.maxAge) &&
				secure == c.secure &&
				httpOnly == c.httpOnly;
		}

		return false;
	}

	@Override
	public int hashCode() {
		return Objects.hash(name, value, domain, path, expires, maxAge, secure, httpOnly);
	}

	@Override
	public String toString() {
		return ToStringBuilder.create(getClass())
			.append("name", name)
			.append("value", value)
			.append("domain", domain)
			.append("path", path)
			.append("expires", expires)
			.append("maxAge", maxAge)
			.append("secure", secure)
			.append("httpOnly", httpOnly)
			.build();
	}

	/// Builder to create [Cookie] instances.
	public static class Builder {
		/// The cookie name.
		/// @see Cookie#name
		private final String name;

		/// The cookie value.
		/// @see Cookie#value
		private final String value;

		/// The cookie domain.
		/// @see Cookie#domain
		private String domain;

		/// The cookie path.
		/// @see Cookie#path
		private String path;

		/// The cookie max-age.
		/// @see Cookie#maxAge
		private Long maxAge;

		/// The cookie expires value.
		/// @see Cookie#expires
		private Long expires;

		/// The cookie secure flag.
		/// @see Cookie#secure
		private boolean secure;

		/// The cookie HTTP-only flag.
		/// @see Cookie#httpOnly
		private boolean httpOnly;

		/// Create the builder with a cookie name and value.
		///
		/// @param name Cookie name.
		/// @param value Cookie value.
		public Builder(String name, String value) {
			this.name = name;
			this.value = value;
		}

		/// Update cookie domain.
		///
		/// @param domain Cookie domain.
		/// @return The builder (for chaining).
		public Builder domain(String domain) {
			this.domain = domain;
			return this;
		}

		/// Update cookie path.
		///
		/// @param path Cookie path.
		/// @return The builder (for chaining).
		public Builder path(String path) {
			this.path = path;
			return this;
		}

		/// Update cookie secure flag.
		///
		/// @param secure Cookie secure flag.
		/// @return The builder (for chaining).
		public Builder secure(boolean secure) {
			this.secure = secure;
			return this;
		}

		/// Update cookie HTTP-only flag.
		///
		/// @param httpOnly Cookie HTTP-only flag.
		/// @return The builder (for chaining).
		public Builder httpOnly(boolean httpOnly) {
			this.httpOnly = httpOnly;
			return this;
		}

		/// Update cookie max-age.
		///
		/// @param maxAge Cookie max-age (in seconds).
		/// @return The builder (for chaining).
		public Builder maxAge(long maxAge) {
			this.maxAge = maxAge;
			return this;
		}

		/// Update cookie expires value.
		///
		/// @param expires Cookie expires value (timestamp in milliseconds).
		/// @return The builder (for chaining).
		public Builder expires(long expires) {
			this.expires = expires;
			return this;
		}

		/// Create the cookie.
		///
		/// @return The cookie.
		public Cookie build() {
			return new Cookie(name, value, domain, path, secure, httpOnly, expires, maxAge);
		}
	}
}
