package com.simpayx.platform.paymentservice.exception

import com.stripe.exception.*
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler

@ControllerAdvice
class ExceptionHandler {

    private val logger = LoggerFactory.getLogger(javaClass)

    @ExceptionHandler(CardException::class)
    fun handleCardException(exception: CardException): ResponseEntity<Any> {
        logger.error(exception.message, exception)
        return ResponseEntity(exception.message, HttpStatus.UNPROCESSABLE_ENTITY)
    }

    @ExceptionHandler(RateLimitException::class)
    fun handleRateLimitException(exception: RateLimitException): ResponseEntity<Any> {
        logger.error(exception.message, exception)
        return ResponseEntity(exception.message, HttpStatus.UNPROCESSABLE_ENTITY)
    }

    @ExceptionHandler(InvalidRequestException::class)
    fun handleInvalidRequestException(exception: InvalidRequestException): ResponseEntity<Any> {
        logger.error(exception.message, exception)
        return ResponseEntity(exception.message, HttpStatus.BAD_REQUEST)
    }

    @ExceptionHandler(AuthenticationException::class)
    fun handleAuthenticationException(exception: AuthenticationException): ResponseEntity<Any> {
        logger.error(exception.message, exception)
        return ResponseEntity(exception.message, HttpStatus.UNAUTHORIZED)
    }


    @ExceptionHandler(StripeException::class)
    fun handleStripeException(exception: StripeException): ResponseEntity<Any> {
        logger.error(exception.message, exception)
        return ResponseEntity(exception.message, HttpStatus.EXPECTATION_FAILED)
    }

    @ExceptionHandler(Exception::class)
    fun handleException(exception: Exception): ResponseEntity<Any> {
        logger.error(exception.message, exception)
        return ResponseEntity(exception.message, HttpStatus.INTERNAL_SERVER_ERROR)
    }

}