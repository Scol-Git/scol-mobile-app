package com.getscol.feature.wishlist.domain.repository

import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result
import com.getscol.feature.home.domain.model.Course

interface WishlistRepository {
    suspend fun getWishlists(): Result<List<Course>, DataError.Remote>
    suspend fun addToWishlist(courseId: String): Result<Unit, DataError.Remote>
    suspend fun removeFromWishlist(courseId: String): Result<Unit, DataError.Remote>
}
