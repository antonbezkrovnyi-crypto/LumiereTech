package ua.lumieretech.server.web

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import ua.lumieretech.server.dto.CategoryDto
import ua.lumieretech.server.dto.PageDto
import ua.lumieretech.server.dto.ProductDto
import ua.lumieretech.server.service.CatalogService

@RestController
@RequestMapping("/api")
class ProductController(private val catalog: CatalogService) {

    @GetMapping("/categories")
    fun categories(): List<CategoryDto> = catalog.categories()

    @GetMapping("/products")
    fun products(
        @RequestParam(required = false) q: String?,
        @RequestParam(required = false) categoryId: Long?,
        @RequestParam(required = false) sort: String?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
    ): PageDto<ProductDto> = catalog.search(q, categoryId, sort, page, size)

    @GetMapping("/products/{id}")
    fun product(@PathVariable id: Long): ProductDto = catalog.product(id)
}