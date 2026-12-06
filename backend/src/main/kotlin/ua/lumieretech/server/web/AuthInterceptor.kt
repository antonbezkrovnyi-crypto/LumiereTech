package ua.lumieretech.server.web

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import org.springframework.web.servlet.HandlerInterceptor
import org.springframework.web.servlet.config.annotation.InterceptorRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer
import ua.lumieretech.server.repo.AuthTokenRepository
import ua.lumieretech.server.service.TokenHasher

@Component
class AuthInterceptor(private val tokens: AuthTokenRepository) : HandlerInterceptor {

    override fun preHandle(request: HttpServletRequest, response: HttpServletResponse, handler: Any): Boolean {
        if (request.method == "OPTIONS") return true
        val header = request.getHeader("Authorization")
        if (header == null || !header.startsWith("Bearer ")) {
            throw ApiException(HttpStatus.UNAUTHORIZED, "Потрібна автентифікація")
        }
        val raw = header.removePrefix("Bearer ").trim()
        val token = tokens.findByTokenHash(TokenHasher.sha256(raw))
            ?: throw ApiException(HttpStatus.UNAUTHORIZED, "Недійсний токен")
        request.setAttribute(USER_ID, token.userId)
        return true
    }

    companion object {
        const val USER_ID = "lumiere.userId"
    }
}

@Configuration
class WebConfig(private val authInterceptor: AuthInterceptor) : WebMvcConfigurer {
    override fun addInterceptors(registry: InterceptorRegistry) {
        registry.addInterceptor(authInterceptor)
            .addPathPatterns("/api/auth/me", "/api/orders", "/api/orders/**", "/api/devices", "/api/devices/**")
    }
}