package ua.lumieretech.server.service

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.persistence.criteria.Predicate
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.data.jpa.domain.Specification
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ua.lumieretech.server.domain.Category
import ua.lumieretech.server.domain.Product
import ua.lumieretech.server.dto.CategoryDto
import ua.lumieretech.server.dto.PageDto
import ua.lumieretech.server.dto.ProductDto
import ua.lumieretech.server.dto.toDto
import ua.lumieretech.server.repo.CategoryRepository
import ua.lumieretech.server.repo.ProductRepository
import ua.lumieretech.server.web.ApiException

@Service
@Transactional(readOnly = true)
class CatalogService(
    private val categories: CategoryRepository,
    private val products: ProductRepository,
    private val mapper: ObjectMapper,
) {
    fun categories(): List<CategoryDto> =
        categories.findAll(Sort.by("name")).map { it.toDto() }

    fun search(q: String?, categoryId: Long?, sort: String?, page: Int, size: Int): PageDto<ProductDto> {
        val sorting = when (sort) {
            "name" -> Sort.by("name")
            "price_asc" -> Sort.by("price").and(Sort.by("id"))
            "price_desc" -> Sort.by(Sort.Direction.DESC, "price").and(Sort.by("id"))
            else -> Sort.by("id")
        }
        val pageable = PageRequest.of(page.coerceAtLeast(0), size.coerceIn(1, 100), sorting)
        val result = products.findAll(spec(q, categoryId), pageable)
        return PageDto(
            items = result.content.map { it.toDto(mapper) },
            page = result.number,
            size = result.size,
            totalItems = result.totalElements,
            totalPages = result.totalPages,
        )
    }

    fun product(id: Long): ProductDto =
        products.findById(id)
            .orElseThrow { ApiException(HttpStatus.NOT_FOUND, "Товар не знайдено") }
            .toDto(mapper)

    private fun spec(q: String?, categoryId: Long?): Specification<Product> =
        Specification { root, _, cb ->
            val predicates = mutableListOf<Predicate>()
            if (!q.isNullOrBlank()) {
                predicates += cb.like(cb.lower(root.get<String>("name")), "%" + q.trim().lowercase() + "%")
            }
            if (categoryId != null) {
                predicates += cb.equal(root.get<Category>("category").get<Long>("id"), categoryId)
            }
            cb.and(*predicates.toTypedArray())
        }
}