package com.brn.licensing_portal.filters

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.MDC
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.util.*


@Component
class TraceIdFilter : OncePerRequestFilter(){

    companion object {
        const val X_TRACE_ID = "traceId"



    }

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val traceId= UUID.randomUUID().toString()

        MDC.put(X_TRACE_ID, traceId)
        response.addHeader(X_TRACE_ID, traceId)

        try {
            filterChain.doFilter(request, response)
        }finally{
            MDC.clear()
        }
    }


}