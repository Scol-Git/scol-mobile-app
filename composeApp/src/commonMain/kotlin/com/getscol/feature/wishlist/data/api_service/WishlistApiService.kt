package com.getscol.feature.wishlist.data.api_service

import com.getscol.core.domain.DataError
import com.getscol.core.domain.Result
import com.getscol.feature.wishlist.data.dto.WishlistMutationDto
import com.getscol.feature.wishlist.data.dto.WishlistsResponseDto

interface WishlistApiService {
    suspend fun getWishlists(): Result<WishlistsResponseDto, DataError.Remote>
    suspend fun addToWishlist(courseId: String): Result<WishlistMutationDto, DataError.Remote>
    suspend fun removeFromWishlist(courseId: String): Result<WishlistMutationDto, DataError.Remote>
}
