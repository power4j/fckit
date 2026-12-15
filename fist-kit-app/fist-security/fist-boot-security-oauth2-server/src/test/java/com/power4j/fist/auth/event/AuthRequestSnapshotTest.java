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

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockHttpServletRequest;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Locale;

/**
 * @author CJ (power4j@outlook.com)
 * @since 4.0.0
 */
class AuthRequestSnapshotTest {

	@Test
	void shouldCopyRequestMetadataAndResolveRemoteIp() throws Exception {
		MockHttpServletRequest request = Mockito.spy(new MockHttpServletRequest());
		request.setMethod("POST");
		request.setRequestURI("/oauth2/token");
		request.setContextPath("/auth");
		request.setServletPath("/oauth2/token");
		request.setQueryString("grant_type=password");
		request.setProtocol("HTTP/1.1");
		request.setScheme("https");
		request.setSecure(true);
		request.setServerName("auth.example.com");
		request.setServerPort(8443);
		request.setRemoteAddr("10.0.0.2");
		request.setRemotePort(54321);
		request.setLocalAddr("10.0.0.1");
		request.setLocalPort(8443);
		request.addHeader("X-Forwarded-For", "203.0.113.7, 10.0.0.2");
		request.addHeader("User-Agent", "fist-test");
		request.addHeader("X-Trace", "t1");
		request.addHeader("X-Trace", "t2");
		request.addParameter("username", "alice");
		request.addParameter("username", "bob");
		request.setContentType("application/x-www-form-urlencoded");
		request.setCharacterEncoding("UTF-8");
		request.setCookies(new Cookie("sid", "abc"));
		request.addPreferredLocale(Locale.CHINA);

		AuthRequestSnapshot snapshot = AuthRequestSnapshot.from(request);

		Assertions.assertEquals("POST", snapshot.getMethod());
		Assertions.assertEquals("/oauth2/token", snapshot.getRequestUri());
		Assertions.assertEquals("/auth", snapshot.getContextPath());
		Assertions.assertEquals("grant_type=password", snapshot.getQueryString());
		Assertions.assertTrue(snapshot.isSecure());
		Assertions.assertEquals("auth.example.com", snapshot.getServerName());
		Assertions.assertEquals(8443, snapshot.getServerPort());
		Assertions.assertEquals("10.0.0.2", snapshot.getRemoteAddr());
		Assertions.assertEquals("203.0.113.7", snapshot.getRemoteIp());
		Assertions.assertEquals(54321, snapshot.getRemotePort());
		Assertions.assertEquals("10.0.0.1", snapshot.getLocalAddr());
		Assertions.assertEquals(8443, snapshot.getLocalPort());
		Assertions.assertEquals("fist-test", snapshot.getHeader("user-agent").orElse(null));
		Assertions.assertEquals(Arrays.asList("t1", "t2"), snapshot.getHeaderValues("x-trace"));
		Assertions.assertEquals("alice", snapshot.getParameter("username").orElse(null));
		Assertions.assertEquals(Arrays.asList("alice", "bob"), snapshot.getParameterValues("username"));
		Assertions.assertEquals("application/x-www-form-urlencoded", snapshot.getContentType());
		Assertions.assertEquals("UTF-8", snapshot.getCharacterEncoding());
		Assertions.assertEquals(1, snapshot.getCookies().size());
		Assertions.assertEquals("sid", snapshot.getCookies().get(0).getName());
		Assertions.assertEquals("abc", snapshot.getCookies().get(0).getValue());
		Assertions.assertEquals(Locale.CHINA, snapshot.getLocales().get(0));

		Mockito.verify(request, Mockito.never()).getRemoteHost();
		Mockito.verify(request, Mockito.never()).getLocalName();
		Mockito.verify(request, Mockito.never()).getSession();
		Mockito.verify(request, Mockito.never()).getSession(Mockito.anyBoolean());
		Mockito.verify(request, Mockito.never()).getInputStream();
		Mockito.verify(request, Mockito.never()).getReader();
		Mockito.verify(request, Mockito.never()).getParts();
	}

	@Test
	void shouldFallbackToRemoteAddrWhenProxyHeaderMissing() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.setRemoteAddr("192.0.2.10");

		AuthRequestSnapshot snapshot = AuthRequestSnapshot.from(request);

		Assertions.assertEquals("192.0.2.10", snapshot.getRemoteIp());
		Assertions.assertEquals("192.0.2.10", snapshot.getRemoteAddr());
	}

	@Test
	void snapshotCollectionsShouldBeImmutableAndDetachedFromRequest() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.addHeader("X-Test", "v1");
		request.addParameter("p", "v1");

		AuthRequestSnapshot snapshot = AuthRequestSnapshot.from(request);
		request.addHeader("X-Test", "v2");
		request.setParameter("p", "v2");

		Assertions.assertEquals(java.util.List.of("v1"), snapshot.getHeaderValues("X-Test"));
		Assertions.assertEquals("v1", snapshot.getParameter("p").orElse(null));
		Assertions.assertThrows(UnsupportedOperationException.class, () -> snapshot.getHeaders().clear());
		Assertions.assertThrows(UnsupportedOperationException.class, () -> snapshot.getParameterValues("p").add("v3"));
	}

	@Test
	void shouldNotHoldHttpServletRequestField() {
		for (Field field : AuthRequestSnapshot.class.getDeclaredFields()) {
			Assertions.assertNotEquals(jakarta.servlet.http.HttpServletRequest.class, field.getType(), field.getName());
		}
	}

}
