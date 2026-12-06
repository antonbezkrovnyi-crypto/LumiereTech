package ua.lumieretech.server.web

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestAttribute
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import ua.lumieretech.server.dto.RegisterDeviceRequest
import ua.lumieretech.server.service.DeviceService

@RestController
@RequestMapping("/api/devices")
class DeviceController(private val devices: DeviceService) {

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun register(
        @RequestAttribute(AuthInterceptor.USER_ID) userId: Long,
        @Valid @RequestBody req: RegisterDeviceRequest,
    ) = devices.register(userId, req)

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun unregister(
        @RequestAttribute(AuthInterceptor.USER_ID) userId: Long,
        @RequestParam token: String,
    ) = devices.unregister(userId, token)
}