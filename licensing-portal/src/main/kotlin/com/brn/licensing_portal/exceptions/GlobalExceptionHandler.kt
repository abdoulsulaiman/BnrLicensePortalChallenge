package com.brn.licensing_portal.exceptions

import jakarta.servlet.http.HttpServletRequest
import org.apache.coyote.BadRequestException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(BadRequestExceptionHandler::class)
    fun handleBadRequestException(
        ex: BadRequestExceptionHandler,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {

        val response = ErrorResponse(
            status = HttpStatus.BAD_REQUEST.value(),
            error = "BAD_REQUEST",
            message = ex.message,
            path = request.requestURI
        )

        return ResponseEntity(response, HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(ForbiddenExceptionHandler::class)
    fun handleForbiddenException(
        ex: ForbiddenExceptionHandler,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {

        val response = ErrorResponse(
            status = HttpStatus.FORBIDDEN.value(),
            error = "FORBIDDEN",
            message = ex.message,
            path = request.requestURI
        )

        return ResponseEntity(response, HttpStatus.FORBIDDEN)
    }

    @ExceptionHandler(NotFoundExceptionHandler::class)
    fun handleNotFoundException(
        ex: NotFoundExceptionHandler,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {

        val response = ErrorResponse(
            status = HttpStatus.NOT_FOUND.value(),
            error = "NOT_FOUND",
            message = ex.message,
            path = request.requestURI
        )

        return ResponseEntity(response, HttpStatus.NOT_FOUND)
    }

    @ExceptionHandler(UnAuthorizedExceptionHandler::class)
    fun handleUnauthorizedException(
        ex: UnAuthorizedExceptionHandler,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {

        val response = ErrorResponse(
            status = HttpStatus.UNAUTHORIZED.value(),
            error = "UNAUTHORIZED",
            message = ex.message,
            path = request.requestURI
        )

        return ResponseEntity(response, HttpStatus.UNAUTHORIZED)
    }

    @ExceptionHandler(Exception::class)
    fun handleGeneralException(
        ex: Exception,
        request: HttpServletRequest
    ): ResponseEntity<ErrorResponse> {

        val response = ErrorResponse(
            status = HttpStatus.INTERNAL_SERVER_ERROR.value(),
            error = "INTERNAL_SERVER_ERROR",
            message = ex.localizedMessage,
            path = request.requestURI
        )

        return ResponseEntity(
            response,
            HttpStatus.INTERNAL_SERVER_ERROR
        )
    }

}