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

package com.github.mjeanroy.junit.servers.client.impl.ning;

import com.github.mjeanroy.junit.servers.client.HttpHeader;
import com.github.mjeanroy.junit.servers.client.HttpResponse;
import com.github.mjeanroy.junit.servers.client.impl.AbstractHttpResponse;
import com.github.mjeanroy.junit.servers.commons.lang.ToStringBuilder;
import com.ning.http.client.FluentCaseInsensitiveStringsMap;
import com.ning.http.client.Response;
import com.ning.http.util.AsyncHttpProviderUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.github.mjeanroy.junit.servers.commons.lang.Preconditions.notNull;

/// Implementation of [HttpResponse] delegating calls to original [Response]
/// instance.
final class NingAsyncHttpResponse extends AbstractHttpResponse {

	/// The original response.
	private final Response response;

	/// Create the response from (Ning) AsyncHttpClient.
	///
	/// @param response The original response.
	/// @param duration Request duration (in nanoseconds).
	NingAsyncHttpResponse(Response response, long duration) {
		super(duration);
		this.response = notNull(response, "Response");
	}

	@Override
	public int status() {
		return response.getStatusCode();
	}

	@Override
	protected String readResponseBody() throws IOException {
		// Ning decodes the body as ISO-8859-1 when the Content-Type has no charset: use UTF-8 instead, as the
		// other HTTP client implementations do. Note that a charset given to Ning takes precedence over the
		// Content-Type, so the Content-Type charset, when present, must be given explicitly.
		String contentType = response.getContentType();
		String charset = contentType == null ? null : AsyncHttpProviderUtils.parseCharset(contentType);
		return response.getResponseBody(charset == null ? StandardCharsets.UTF_8.name() : charset);
	}

	@Override
	public Collection<HttpHeader> getHeaders() {
		FluentCaseInsensitiveStringsMap headers = response.getHeaders();

		List<HttpHeader> results = new ArrayList<>(headers.size());
		for (Map.Entry<String, List<String>> entry : headers.entrySet()) {
			results.add(HttpHeader.header(entry.getKey(), entry.getValue()));
		}

		return results;
	}

	@Override
	public HttpHeader getHeader(String name) {
		List<String> values = response.getHeaders(name);
		if (values == null || values.isEmpty()) {
			return null;
		}

		return HttpHeader.header(name, values);
	}

	@Override
	public String toString() {
		return ToStringBuilder.create(getClass())
			.append("duration", getRequestDuration())
			.append("response", response)
			.build();
	}

	@Override
	public boolean equals(Object o) {
		if (o == this) {
			return true;
		}

		if (o instanceof NingAsyncHttpResponse) {
			NingAsyncHttpResponse r = (NingAsyncHttpResponse) o;
			return super.equals(r) && Objects.equals(response, r.response);
		}

		return false;
	}

	@Override
	public int hashCode() {
		return Objects.hash(super.hashCode(), response);
	}

	@Override
	protected boolean canEqual(AbstractHttpResponse o) {
		return o instanceof NingAsyncHttpResponse;
	}
}
