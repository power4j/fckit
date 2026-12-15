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

package com.power4j.fist.auth.handler;

import com.power4j.fist.auth.event.AuthFailureEvent;
import com.power4j.fist.support.spring.util.ApplicationContextHolder;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.context.ApplicationContext;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;

/**
 * @author CJ (power4j@outlook.com)
 * @since 4.0.0
 */
class DefaultFormAuthenticationFailureHandlerTest {

	@Test
	void shouldPublishEventWithRequestSnapshotAndLegacyRequest() throws Exception {
		ApplicationContext context = Mockito.mock(ApplicationContext.class);
		ApplicationContextHolder holder = new ApplicationContextHolder();
		holder.setApplicationContext(context);
		try {
			MockHttpServletRequest request = new MockHttpServletRequest();
			request.addParameter("username", "alice");
			request.addHeader("X-Forwarded-For", "203.0.113.9");
			MockHttpServletResponse response = new MockHttpServletResponse();
			DefaultFormAuthenticationFailureHandler handler = new DefaultFormAuthenticationFailureHandler();

			handler.onAuthenticationFailure(request, response, new BadCredentialsException("bad credentials"));

			ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
			Mockito.verify(context).publishEvent(captor.capture());
			AuthFailureEvent event = Assertions.assertInstanceOf(AuthFailureEvent.class, captor.getValue());
			Assertions.assertNotNull(event.getRequestSnapshot());
			Assertions.assertEquals("203.0.113.9", event.getRequestSnapshot().getRemoteIp());
			Assertions.assertSame(request, event.getRequest());
		}
		finally {
			holder.destroy();
		}
	}

}
