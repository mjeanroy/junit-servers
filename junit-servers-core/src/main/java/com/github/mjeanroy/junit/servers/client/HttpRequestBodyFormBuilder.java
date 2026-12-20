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
import java.util.Map;
import java.util.Objects;

import static com.github.mjeanroy.junit.servers.commons.lang.Preconditions.doesNotContainNull;
import static com.github.mjeanroy.junit.servers.commons.lang.Preconditions.notNull;
import static java.util.Collections.singleton;

/// A builder for [HttpRequestBodyForm].
public final class HttpRequestBodyFormBuilder {

	/// Request body parameters, in insertion order (several parameters may have the same name).
	private final List<HttpParameter> parameters;

	/// Create builder without any parameters.
	HttpRequestBodyFormBuilder() {
		this.parameters = new ArrayList<>();
	}

	/// Add parameter: if a parameter with the same name has already been added, it is replaced.
	///
	/// @param parameter The Parameter.
	/// @return The builder.
	/// @throws NullPointerException If `parameter` is `null`.
	public HttpRequestBodyFormBuilder add(HttpParameter parameter) {
		notNull(parameter, "HTTP Parameter must not be null");
		return doAddAll(
			singleton(parameter)
		);
	}

	/// Add parameter: if a parameter with the same name has already been added, it is replaced.
	///
	/// @param name Parameter name.
	/// @param value Parameter value.
	/// @return The builder.
	/// @throws NullPointerException If `name` is `null`.
	/// @throws IllegalArgumentException If `name` is empty or blank.
	public HttpRequestBodyFormBuilder add(String name, String value) {
		return add(
			HttpParameter.of(name, value)
		);
	}

	/// Append parameter: unlike [#add(String, String)], parameters with the same name that have already
	/// been added are kept, so this method can be used to send several values for the same parameter
	/// (for example, a group of checkboxes).
	///
	/// @param name Parameter name.
	/// @param value Parameter value.
	/// @return The builder.
	/// @throws NullPointerException If `name` is `null`.
	/// @throws IllegalArgumentException If `name` is empty or blank.
	public HttpRequestBodyFormBuilder append(String name, String value) {
		this.parameters.add(HttpParameter.of(name, value));
		return this;
	}

	/// Add all parameters: parameters with the same name as an already added parameter will replace it.
	///
	/// @param parameters Parameters (parameter names mapped to parameter values).
	/// @return The builder.
	/// @throws NullPointerException If `parameters` is `null`, or if one of given parameter names is `null`.
	/// @throws IllegalArgumentException If one of given parameters name is empty or blank.
	public HttpRequestBodyFormBuilder addAll(Map<String, String> parameters) {
		List<HttpParameter> params = new ArrayList<>(parameters.size());

		for (Map.Entry<String, String> parameter : parameters.entrySet()) {
			params.add(
				HttpParameter.of(parameter.getKey(), parameter.getValue())
			);
		}

		return doAddAll(params);
	}

	/// Add all parameters: parameters with the same name as an already added parameter will replace it.
	///
	/// @param parameters Parameters.
	/// @return The builder.
	/// @throws NullPointerException If `parameters` is `null`, or if one of given parameters is `null`.
	public HttpRequestBodyFormBuilder addAll(Collection<HttpParameter> parameters) {
		return doAddAll(parameters);
	}

	/// Add all parameters.
	///
	/// @param parameters Parameters.
	/// @return The builder.
	/// @throws NullPointerException If `parameters` is `null`, or if one of given parameters is `null`.
	private HttpRequestBodyFormBuilder doAddAll(Collection<HttpParameter> parameters) {
		doesNotContainNull(parameters, "parameters");

		for (HttpParameter parameter : parameters) {
			replace(parameter);
		}

		return this;
	}

	/// Add parameter, replacing all the parameters with the same name: the new parameter takes the
	/// position of the first replaced one (or is added at the end if there is none).
	///
	/// @param parameter The parameter.
	private void replace(HttpParameter parameter) {
		int position = -1;

		// Iterate backwards, so that removing an element does not shift the next indexes to check.
		for (int i = parameters.size() - 1; i >= 0; i--) {
			if (parameters.get(i).getName().equals(parameter.getName())) {
				parameters.remove(i);
				position = i;
			}
		}

		if (position < 0) {
			parameters.add(parameter);
		}
		else {
			parameters.add(position, parameter);
		}
	}

	/// Build request body.
	///
	/// @return The request body.
	public HttpRequestBody build() {
		return new HttpRequestBodyForm(parameters);
	}

	@Override
	public String toString() {
		return ToStringBuilder.create(getClass())
			.append("parameters", parameters)
			.build();
	}

	@Override
	public boolean equals(Object o) {
		if (o == this) {
			return true;
		}

		if (o instanceof HttpRequestBodyFormBuilder) {
			HttpRequestBodyFormBuilder b = (HttpRequestBodyFormBuilder) o;
			return Objects.equals(parameters, b.parameters);
		}

		return false;
	}

	@Override
	public int hashCode() {
		return Objects.hash(parameters);
	}
}
