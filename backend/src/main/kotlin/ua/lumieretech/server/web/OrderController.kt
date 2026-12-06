package ua.lumieretech.server.web

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestAttribute
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import ua.lumieretech.server.dto.CreateOrderRequest
import ua.lumieretech.server.dto.OrderDto
import ua.lumieretech.server.service.OrderService

@RestController
@RequestMapping("/api/orders")
class OrderController(private val orders: OrderService) {

    @PostMapping
    fun create(
        @RequestAttribute(AuthInterceptor.USER_ID) userId: Long,
        @Valid @RequestBody req: CreateOrderRequest,
    ): ResponseEntity<OrderDto> {
        val result = orders.create(userId, req)
        val status = if (result.created) HttpStatus.CREATED else HttpStatus.OK
        return ResponseEntity.status(status).body(result.order)
    }

    @GetMapping
    fun history(@RequestAttribute(AuthInterceptor.USER_ID) userId: Long): List<OrderDto> =
        orders.history(userId)

    @GetMapping("/{id}")
    fun get(
        @RequestAttribute(AuthInterceptor.USER_ID) userId: Long,
        @PathVariable id: Long,
    ): OrderDto = orders.get(userId, id)
}