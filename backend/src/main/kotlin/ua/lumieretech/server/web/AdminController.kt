package ua.lumieretech.server.web

import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import ua.lumieretech.server.dto.OrderDto
import ua.lumieretech.server.dto.UpdateStatusRequest
import ua.lumieretech.server.service.OrderService
import java.security.MessageDigest

@RestController
@RequestMapping("/api/admin")
class AdminController(
    private val orders: OrderService,
    @Value("\${lumiere.admin-key}") private val adminKey: String,
) {
    @PutMapping("/orders/{id}/status")
    fun updateStatus(
        @RequestHeader("X-Admin-Key", required = false) key: String?,
        @PathVariable id: Long,
        @RequestBody req: UpdateStatusRequest,
    ): OrderDto {
        val ok = key != null && MessageDigest.isEqual(key.toByteArray(), adminKey.toByteArray())
        if (!ok) throw ApiException(HttpStatus.FORBIDDEN, "Невірний адміністративний ключ")
        return orders.updateStatus(id, req.status)
    }
}