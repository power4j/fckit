/*
 * Copyright 2026. ChenJun (power4j@outlook.com & https://github.com/John-Chan)
 *
 * Licensed under the GNU LESSER GENERAL PUBLIC LICENSE 3.0;
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.gnu.org/licenses/lgpl.html
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.power4j.fist.auth.event;

import com.power4j.fist.support.spring.web.servlet.util.HttpServletRequestUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * 认证事件请求信息快照。
 * <p>
 * 在请求线程中由事件发布方创建，创建后不可变，可供异步监听器安全读取。快照只提取请求元数据， 不读取请求体，不访问会话对象，也不执行 DNS 解析或其他可能阻塞的操作。
 *
 * @author CJ (power4j@outlook.com)
 * @since 4.0.0
 */
@Slf4j
@Getter
public final class AuthRequestSnapshot {

	private final @Nullable String method;

	private final @Nullable String requestUri;

	private final @Nullable String contextPath;

	private final @Nullable String servletPath;

	private final @Nullable String pathInfo;

	private final @Nullable String queryString;

	private final @Nullable String protocol;

	private final @Nullable String scheme;

	private final boolean secure;

	private final @Nullable String serverName;

	private final int serverPort;

	private final @Nullable String remoteAddr;

	private final @Nullable String remoteIp;

	private final int remotePort;

	private final @Nullable String localAddr;

	private final int localPort;

	private final Map<String, List<String>> headers;

	private final Map<String, List<String>> parameters;

	private final List<CookieSnapshot> cookies;

	private final @Nullable String contentType;

	private final @Nullable String characterEncoding;

	private final long contentLength;

	private final List<Locale> locales;

	private final @Nullable String requestedSessionId;

	private final @Nullable String authType;

	private final @Nullable String remoteUser;

	private AuthRequestSnapshot(@Nullable String method, @Nullable String requestUri, @Nullable String contextPath,
			@Nullable String servletPath, @Nullable String pathInfo, @Nullable String queryString,
			@Nullable String protocol, @Nullable String scheme, boolean secure, @Nullable String serverName,
			int serverPort, @Nullable String remoteAddr, @Nullable String remoteIp, int remotePort,
			@Nullable String localAddr, int localPort, Map<String, List<String>> headers,
			Map<String, List<String>> parameters, List<CookieSnapshot> cookies, @Nullable String contentType,
			@Nullable String characterEncoding, long contentLength, List<Locale> locales,
			@Nullable String requestedSessionId, @Nullable String authType, @Nullable String remoteUser) {
		this.method = method;
		this.requestUri = requestUri;
		this.contextPath = contextPath;
		this.servletPath = servletPath;
		this.pathInfo = pathInfo;
		this.queryString = queryString;
		this.protocol = protocol;
		this.scheme = scheme;
		this.secure = secure;
		this.serverName = serverName;
		this.serverPort = serverPort;
		this.remoteAddr = remoteAddr;
		this.remoteIp = remoteIp;
		this.remotePort = remotePort;
		this.localAddr = localAddr;
		this.localPort = localPort;
		this.headers = headers;
		this.parameters = parameters;
		this.cookies = cookies;
		this.contentType = contentType;
		this.characterEncoding = characterEncoding;
		this.contentLength = contentLength;
		this.locales = locales;
		this.requestedSessionId = requestedSessionId;
		this.authType = authType;
		this.remoteUser = remoteUser;
	}

	/**
	 * 在请求线程中创建请求快照。
	 * <p>
	 * 该方法只读取请求元数据，不会调用 {@code getRemoteHost()}、{@code getLocalName()}、
	 * {@code getSession()}、{@code getInputStream()}、{@code getReader()} 或
	 * {@code getParts()}。 构建失败时返回空快照，不向认证主流程抛出异常。
	 * @param request 当前请求
	 * @return 请求快照
	 */
	public static AuthRequestSnapshot from(HttpServletRequest request) {
		try {
			String remoteAddr = request.getRemoteAddr();
			String remoteIp = HttpServletRequestUtil.getRemoteIp(request).orElse(remoteAddr);
			return new AuthRequestSnapshot(request.getMethod(), request.getRequestURI(), request.getContextPath(),
					request.getServletPath(), request.getPathInfo(), request.getQueryString(), request.getProtocol(),
					request.getScheme(), request.isSecure(), request.getServerName(), request.getServerPort(),
					remoteAddr, remoteIp, request.getRemotePort(), request.getLocalAddr(), request.getLocalPort(),
					copyHeaders(request), copyParameters(request), copyCookies(request), request.getContentType(),
					request.getCharacterEncoding(), request.getContentLengthLong(), copyLocales(request),
					request.getRequestedSessionId(), request.getAuthType(), request.getRemoteUser());
		}
		catch (RuntimeException e) {
			log.warn("构建认证请求快照失败", e);
			return empty();
		}
	}

	/**
	 * 构造只包含客户端地址信息的快照，供自定义事件发布方或测试使用。
	 * @param remoteIp 解析后的客户端 IP
	 * @param remoteAddr 原始连接地址
	 * @return 请求快照
	 */
	public static AuthRequestSnapshot of(@Nullable String remoteIp, @Nullable String remoteAddr) {
		return new AuthRequestSnapshot(null, null, null, null, null, null, null, null, false, null, -1, remoteAddr,
				remoteIp, -1, null, -1, Collections.emptyMap(), Collections.emptyMap(), Collections.emptyList(), null,
				null, -1L, Collections.emptyList(), null, null, null);
	}

	/**
	 * 返回空快照。
	 * @return 空快照
	 */
	public static AuthRequestSnapshot empty() {
		return of(null, null);
	}

	/**
	 * 获取指定请求头的第一个值。
	 * @param name 请求头名称，大小写不敏感
	 * @return 请求头值
	 */
	public Optional<String> getHeader(String name) {
		List<String> values = this.headers.get(name);
		return (values == null || values.isEmpty()) ? Optional.empty() : Optional.ofNullable(values.get(0));
	}

	/**
	 * 获取指定请求头的全部值。
	 * @param name 请求头名称，大小写不敏感
	 * @return 请求头值列表，不存在时返回空列表
	 */
	public List<String> getHeaderValues(String name) {
		List<String> values = this.headers.get(name);
		return values == null ? Collections.emptyList() : values;
	}

	/**
	 * 获取指定请求参数的第一个值。
	 * @param name 请求参数名称
	 * @return 请求参数值
	 */
	public Optional<String> getParameter(String name) {
		List<String> values = this.parameters.get(name);
		return (values == null || values.isEmpty()) ? Optional.empty() : Optional.ofNullable(values.get(0));
	}

	/**
	 * 获取指定请求参数的全部值。
	 * @param name 请求参数名称
	 * @return 请求参数值列表，不存在时返回空列表
	 */
	public List<String> getParameterValues(String name) {
		List<String> values = this.parameters.get(name);
		return values == null ? Collections.emptyList() : values;
	}

	private static Map<String, List<String>> copyHeaders(HttpServletRequest request) {
		Map<String, List<String>> result = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		Enumeration<String> names = request.getHeaderNames();
		if (names == null) {
			return Collections.emptyMap();
		}
		while (names.hasMoreElements()) {
			String name = names.nextElement();
			if (name == null) {
				continue;
			}
			List<String> values = new ArrayList<>();
			Enumeration<String> headerValues = request.getHeaders(name);
			if (headerValues != null) {
				while (headerValues.hasMoreElements()) {
					values.add(headerValues.nextElement());
				}
			}
			result.put(name, Collections.unmodifiableList(values));
		}
		return Collections.unmodifiableMap(result);
	}

	private static Map<String, List<String>> copyParameters(HttpServletRequest request) {
		Map<String, String[]> raw = request.getParameterMap();
		if (raw == null || raw.isEmpty()) {
			return Collections.emptyMap();
		}
		Map<String, List<String>> result = new LinkedHashMap<>(raw.size());
		raw.forEach((name, values) -> {
			List<String> list = new ArrayList<>();
			if (values != null) {
				Collections.addAll(list, values);
			}
			result.put(name, Collections.unmodifiableList(list));
		});
		return Collections.unmodifiableMap(result);
	}

	private static List<CookieSnapshot> copyCookies(HttpServletRequest request) {
		Cookie[] raw = request.getCookies();
		if (raw == null || raw.length == 0) {
			return Collections.emptyList();
		}
		List<CookieSnapshot> result = new ArrayList<>(raw.length);
		for (Cookie cookie : raw) {
			if (cookie != null) {
				result.add(CookieSnapshot.from(cookie));
			}
		}
		return Collections.unmodifiableList(result);
	}

	private static List<Locale> copyLocales(HttpServletRequest request) {
		Enumeration<Locale> raw = request.getLocales();
		if (raw == null) {
			return Collections.emptyList();
		}
		List<Locale> result = new ArrayList<>();
		while (raw.hasMoreElements()) {
			Locale locale = raw.nextElement();
			if (locale != null) {
				result.add(locale);
			}
		}
		return Collections.unmodifiableList(result);
	}

	/**
	 * Cookie 只读快照。
	 */
	@Getter
	public static final class CookieSnapshot {

		private final @Nullable String name;

		private final @Nullable String value;

		private final @Nullable String domain;

		private final @Nullable String path;

		private final int maxAge;

		private final boolean secure;

		private final boolean httpOnly;

		private final int version;

		private CookieSnapshot(@Nullable String name, @Nullable String value, @Nullable String domain,
				@Nullable String path, int maxAge, boolean secure, boolean httpOnly, int version) {
			this.name = name;
			this.value = value;
			this.domain = domain;
			this.path = path;
			this.maxAge = maxAge;
			this.secure = secure;
			this.httpOnly = httpOnly;
			this.version = version;
		}

		private static CookieSnapshot from(Cookie cookie) {
			return new CookieSnapshot(cookie.getName(), cookie.getValue(), cookie.getDomain(), cookie.getPath(),
					cookie.getMaxAge(), cookie.getSecure(), cookie.isHttpOnly(), cookie.getVersion());
		}

	}

}
