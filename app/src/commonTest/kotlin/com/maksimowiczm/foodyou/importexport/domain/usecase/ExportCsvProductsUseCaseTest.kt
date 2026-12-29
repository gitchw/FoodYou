package com.maksimowiczm.foodyou.importexport.domain.usecase

import com.maksimowiczm.foodyou.common.domain.database.TransactionProvider
import com.maksimowiczm.foodyou.common.domain.database.TransactionScope
import com.maksimowiczm.foodyou.common.domain.food.FoodSource
import com.maksimowiczm.foodyou.common.domain.food.NutritionFacts
import com.maksimowiczm.foodyou.food.domain.entity.FoodId
import com.maksimowiczm.foodyou.food.domain.entity.Product
import com.maksimowiczm.foodyou.food.domain.repository.ProductRepository
import com.maksimowiczm.foodyou.importexport.domain.entity.ProductField
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExportCsvProductsUseCaseTest {
    @Test
    fun exportWithNoProductsStillEmitsCsvHeader() = runBlocking {
        val useCase =
            ExportCsvProductsUseCaseImpl(
                productRepository = FakeProductRepository(emptyList()),
                transactionProvider = NoOpTransactionProvider,
            )

        val lines = useCase.export(listOf(ProductField.Name)).toList()

        assertEquals(listOf("\"Name\""), lines)
        assertTrue(lines.single().isNotEmpty())
    }
}

private object NoOpTransactionProvider : TransactionProvider {
    override suspend fun <T> withTransaction(block: suspend TransactionScope<T>.() -> T): T {
        val scope = object : TransactionScope<T> {
            override suspend fun rollback(result: T) = Unit
        }
        return scope.block()
    }
}

private class FakeProductRepository(private val products: List<Product>) : ProductRepository {
    override fun observeProduct(id: FoodId.Product): Flow<Product?> = flowOf(null)

    override fun observeProducts(limit: Int, offset: Int): Flow<List<Product>> = flowOf(products)

    override suspend fun insertProduct(
        name: String,
        brand: String?,
        barcode: String?,
        note: String?,
        isLiquid: Boolean,
        packageWeight: Double?,
        servingWeight: Double?,
        source: FoodSource,
        nutritionFacts: NutritionFacts,
    ): FoodId.Product = error("Unused in export test")

    override suspend fun insertUniqueProduct(
        name: String,
        brand: String?,
        barcode: String?,
        note: String?,
        isLiquid: Boolean,
        packageWeight: Double?,
        servingWeight: Double?,
        source: FoodSource,
        nutritionFacts: NutritionFacts,
    ): FoodId.Product? = error("Unused in export test")

    override suspend fun updateProduct(product: Product) = error("Unused in export test")

    override suspend fun deleteProduct(product: Product) = error("Unused in export test")
}
