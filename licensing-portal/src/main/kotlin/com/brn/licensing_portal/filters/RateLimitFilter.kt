package com.brn.licensing_portal.filters

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

@Component
class RateLimitFilter: OncePerRequestFilter() {

    companion object
    {
        private const val MAX_REQUESTS_PER_MINUTE = 100
        private const val WINDOW_SECONDS = 60
    }

    private val requests= ConcurrentHashMap<String, MutableList<Long>>()
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val ip = request.remoteAddr
        val currentTime = Instant.now().epochSecond

        requests.putIfAbsent(ip, mutableListOf())

        val timeStamps = requests[ip]!!

        synchronized(timeStamps){
            timeStamps.removeIf{
                currentTime - it > WINDOW_SECONDS
            }

            if (timeStamps.size >= MAX_REQUESTS_PER_MINUTE){
                response.sendError(429, "Too Many Requests")
                return
            }
            timeStamps.add(currentTime)
            filterChain.doFilter(request, response)
        }
    }


}