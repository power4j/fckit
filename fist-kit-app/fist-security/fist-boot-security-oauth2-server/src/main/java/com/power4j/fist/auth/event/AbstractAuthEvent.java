/*
 * Copyright 2024. ChenJun (power4j@outlook.com & https://github.com/John-Chan)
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

import jakarta.servlet.http.HttpServletRequest;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.SuperBuilder;
import org.jspecify.annotations.Nullable;

import java.time.Instant;

/**
 * @author CJ (power4j@outlook.com)
 * @since 3.1
 */
@Getter
@SuperBuilder
public class AbstractAuthEvent {

	private final String username;

	@Builder.Default
	private final Instant time = Instant.now();

	/**
	 * 请求信息快照，由事件发布方在请求线程创建，可供异步监听器安全读取。
	 */
	@Nullable private final AuthRequestSnapshot requestSnapshot;

	/**
	 * 原始请求对象，只允许当前请求线程内的同步监听器使用。异步监听器请使用 {@link #getRequestSnapshot()}，否则请求回收后会抛出
	 * {@code IllegalStateException: The request object has been recycled}。
	 * @deprecated 请改用 {@link #getRequestSnapshot()}
	 */
	@Deprecated
	@Nullable
	@Getter(AccessLevel.NONE)
	private final HttpServletRequest request;

	/**
	 * 获取原始请求对象。
	 * @return 原始请求对象
	 * @deprecated 只允许请求线程内的同步监听器使用，异步监听器请改用 {@link #getRequestSnapshot()}
	 */
	@Deprecated
	@Nullable public HttpServletRequest getRequest() {
		return this.request;
	}

}
