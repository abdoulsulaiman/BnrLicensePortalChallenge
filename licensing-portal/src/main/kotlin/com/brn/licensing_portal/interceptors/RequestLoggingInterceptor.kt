package com.brn.licensing_portal.interceptors

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.stereotype.Component
import org.springframework.web.servlet.HandlerInterceptor

@Component
class RequestLoggingInterceptor: HandlerInterceptor {

    private val log = org.slf4j.LoggerFactory.getLogger(this.javaClass)

    override fun preHandle(
        request: HttpServletRequest,
        response: HttpServletResponse,
        handler: Any
    ):Boolean{

        request.setAttribute("startTime", System.currentTimeMillis())

        log.info(
            """
                Incoming request: Method=${request.method} URI=${request.requestURL}
                IP=${request.remoteAddr}
            """.trimIndent()
        )
        return true
    }

    override fun afterCompletion(
        request: HttpServletRequest,
        response: HttpServletResponse,
        handler: Any,
        ex: Exception?
    ) {

        val startTime =
            request.getAttribute("startTime") as Long

        val duration =
            System.currentTimeMillis() - startTime

        log.info(
            """
            Completed Request:
            Method=${request.method}
            URI=${request.requestURI}
            Status=${response.status}
            Duration=${duration}ms
            """.trimIndent()
        )
    }


}