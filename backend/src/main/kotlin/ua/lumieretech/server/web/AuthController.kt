package ua.lumieretech.server.web

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestAttribute
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import ua.lumieretech.server.dto.AuthResponse
import ua.lumieretech.server.dto.LoginRequest
import ua.lumieretech.server.dto.RegisterRequest
import ua.lumieretech.server.dto.UserDto
import ua.lumieretech.server.service.AuthService

@RestController
@RequestMapping("/api/auth")
class AuthController(private val auth: AuthService) {

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    fun register(@Valid @RequestBody req: RegisterRequest): AuthResponse = auth.register(req)

    @PostMapping("/login")
    fun login(@Valid @RequestBody req: LoginRequest): AuthResponse = auth.login(req)

    @GetMapping("/me")
    fun me(@RequestAttribute(AuthInterceptor.USER_ID) userId: Long): UserDto = auth.me(userId)
}