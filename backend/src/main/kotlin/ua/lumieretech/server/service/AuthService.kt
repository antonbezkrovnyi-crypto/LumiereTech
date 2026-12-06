package ua.lumieretech.server.service

import org.springframework.http.HttpStatus
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ua.lumieretech.server.domain.AppUser
import ua.lumieretech.server.domain.AuthToken
import ua.lumieretech.server.dto.AuthResponse
import ua.lumieretech.server.dto.LoginRequest
import ua.lumieretech.server.dto.RegisterRequest
import ua.lumieretech.server.dto.UserDto
import ua.lumieretech.server.dto.toDto
import ua.lumieretech.server.repo.AppUserRepository
import ua.lumieretech.server.repo.AuthTokenRepository
import ua.lumieretech.server.web.ApiException
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

object TokenHasher {
    fun sha256(value: String): String =
        MessageDigest.getInstance("SHA-256").digest(value.toByteArray())
            .joinToString("") { "%02x".format(it) }
}

@Service
class AuthService(
    private val users: AppUserRepository,
    private val tokens: AuthTokenRepository,
) {
    private val encoder = BCryptPasswordEncoder()
    private val random = SecureRandom()

    @Transactional
    fun register(req: RegisterRequest): AuthResponse {
        val email = req.email.trim().lowercase()
        if (users.findByEmail(email) != null) {
            throw ApiException(HttpStatus.CONFLICT, "Користувач з таким email уже існує")
        }
        val user = users.save(
            AppUser(email = email, passwordHash = encoder.encode(req.password), name = req.name.trim()),
        )
        return AuthResponse(issueToken(user.id!!), user.toDto())
    }

    @Transactional
    fun login(req: LoginRequest): AuthResponse {
        val user = users.findByEmail(req.email.trim().lowercase())
        if (user == null || !encoder.matches(req.password, user.passwordHash)) {
            throw ApiException(HttpStatus.UNAUTHORIZED, "Невірний email або пароль")
        }
        return AuthResponse(issueToken(user.id!!), user.toDto())
    }

    @Transactional(readOnly = true)
    fun me(userId: Long): UserDto =
        users.findById(userId)
            .orElseThrow { ApiException(HttpStatus.UNAUTHORIZED, "Користувача не знайдено") }
            .toDto()

    private fun issueToken(userId: Long): String {
        val bytes = ByteArray(32).also { random.nextBytes(it) }
        val raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
        tokens.save(AuthToken(tokenHash = TokenHasher.sha256(raw), userId = userId))
        return raw
    }
}