package com.brn.licensing_portal.security

import io.jsonwebtoken.Claims
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.SignatureAlgorithm
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Service
import java.security.Key
import java.util.Date

@Service
class JwtService(

    @Value("\${jwt.secret}")
    private val jwtSecret: String,

    @Value("\${jwt.expiration}")
    private val jwtExpiration: Long
) {

    private fun getSigningKey(): Key {

        return Keys.hmacShaKeyFor(
            jwtSecret.toByteArray()
        )
    }

    fun generateToken(
        userDetails: UserDetails
    ): String {

        return Jwts.builder()
            .setSubject(userDetails.username)
            .setIssuedAt(Date())
            .setExpiration(
                Date(System.currentTimeMillis() + jwtExpiration)
            )
            .signWith(
                getSigningKey(),
                SignatureAlgorithm.HS256
            )
            .compact()
    }

    fun extractUsername(
        token: String
    ): String {

        return extractAllClaims(token).subject
    }

    fun validateToken(
        token: String,
        userDetails: UserDetails
    ): Boolean {

        val username = extractUsername(token)

        return username == userDetails.username &&
                !isTokenExpired(token)
    }

    private fun isTokenExpired(
        token: String
    ): Boolean {

        return extractAllClaims(token)
            .expiration
            .before(Date())
    }

    fun extractAllClaims(
        token: String
    ): Claims {

        return Jwts.parser()
            .setSigningKey(getSigningKey())
            .build()
            .parseClaimsJws(token)
            .body
    }
}