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

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

import static com.github.mjeanroy.junit.servers.commons.lang.Preconditions.notBlank;
import static com.github.mjeanroy.junit.servers.commons.lang.Preconditions.notEmpty;
import static com.github.mjeanroy.junit.servers.commons.lang.Preconditions.notNull;
import static com.github.mjeanroy.junit.servers.commons.lang.Strings.toLowerCase;
import static java.util.Collections.singletonList;
import static java.util.Collections.unmodifiableList;

/// HTTP header representation.
///
/// A header is defined by:
/// - A (case-insensitive) name.
/// - A value, or a list of values.
public final class HttpHeader {

	/// The separator for header values.
	private static final String HEADER_SEPARATOR = ",";

	/// Create a header with a single value.
	///
	/// @param name Header name, must not be blank.
	/// @param value Header value.
	/// @return Header.
	/// @throws NullPointerException If `name` or `value` are `null`.
	/// @throws IllegalArgumentException If `name` is blank.
	public static HttpHeader header(String name, String value) {
		return HttpHeader.of(name, value);
	}

	/// Create a header with multiple values.
	///
	/// @param name Header name, must not be blank.
	/// @param values Header values, must not be empty.
	/// @return Header.
	/// @throws NullPointerException If `name`, `values` or one of `values` is `null`.
	/// @throws IllegalArgumentException If `name` is blank or `values` is empty.
	public static HttpHeader header(String name, Collection<String> values) {
		return HttpHeader.of(name, values);
	}

	/// Create a header with a single value.
	///
	/// @param name Header name, must not be blank.
	/// @param value Header value.
	/// @return Header.
	/// @throws NullPointerException If `name` or `value` are `null`.
	/// @throws IllegalArgumentException If `name` is blank.
	public static HttpHeader of(String name, String value) {
		return new HttpHeader(name, singletonList(value));
	}

	/// Create a header with multiple values.
	///
	/// @param name Header name, must not be blank.
	/// @param values Header values, must not be empty.
	/// @return Header.
	/// @throws NullPointerException If `name`, `values` or one of `values` is `null`.
	/// @throws IllegalArgumentException If `name` is blank or `values` is empty.
	public static HttpHeader of(String name, Collection<String> values) {
		return new HttpHeader(name, values);
	}

	/// Create builder for [HttpHeader].
	///
	/// @param name Header name.
	/// @return The builder.
	/// @throws NullPointerException If `name` is `null`.
	public static HttpHeader.Builder builder(String name) {
		return new Builder(name);
	}

	/// Header name.
	private final String name;

	/// Header values.
	private final List<String> values;

	// Use static factories
	private HttpHeader(String name, Collection<String> values) {
		this.name = notBlank(name, "name").trim();
		this.values = new ArrayList<>(values.size());

		for (String val : notEmpty(values, "values")) {
			this.values.add(notNull(val, "value"));
		}
	}

	/// Get header name (trimmed, original case is preserved).
	///
	/// @return Header name.
	public String getName() {
		return name;
	}

	/// Get header values (returned list is not modifiable).
	///
	/// @return Header values.
	public List<String> getValues() {
		return unmodifiableList(values);
	}

	/// Get first value of header.
	///
	/// @return First header value.
	public String getFirstValue() {
		return values.get(0);
	}

	/// Get last value of header.
	/// If header has only a single value, result will be the same as the
	/// result of [#getFirstValue()].
	///
	/// @return Last header value.
	public String getLastValue() {
		return values.get(values.size() - 1);
	}

	/// Serialize header values using the default separator (i.e. a comma). The result is a string value that
	/// can be added to any HTTP request.
	///
	/// @return Header values serialized as a string.
	public String serializeValues() {
		return String.join(HEADER_SEPARATOR, values);
	}

	/// Serialize header as it should appear in raw HTTP request (i.e. `name: value1,value2`).
	///
	/// @return The serialized header.
	public String serialize() {
		return name + ": " + serializeValues();
	}

	@Override
	public boolean equals(Object o) {
		if (o == this) {
			return true;
		}

		if (o instanceof HttpHeader) {
			HttpHeader h = (HttpHeader) o;
			return Objects.equals(toLowerCase(name), toLowerCase(h.name))
				&& Objects.equals(values, h.values);
		}

		return false;
	}

	@Override
	public int hashCode() {
		return Objects.hash(toLowerCase(name), values);
	}

	@Override
	public String toString() {
		return ToStringBuilder.create(getClass())
			.append("name", name)
			.append("values", values)
			.build();
	}

	/// Builder for [HttpHeader].
	public static class Builder {
		/// The header name.
		private final String name;

		/// Header values.
		private final List<String> values;

		private Builder(String name) {
			this.name = notNull(name, "Http Header name must be defined");
			this.values = new ArrayList<>();
		}

		/// Add value to HTTP header.
		///
		/// @param value Header value.
		/// @return The builder.
		public Builder addValue(String value) {
			this.values.add(value);
			return this;
		}

		/// Build HTTP header instance.
		///
		/// @return The created HTTP header.
		/// @throws NullPointerException If one of the added values is `null`.
		/// @throws IllegalArgumentException If header name is blank, or if no value has been added.
		public HttpHeader build() {
			return header(name, values);
		}
	}
}
