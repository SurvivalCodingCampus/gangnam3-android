package com.suwonsmartapp.recipeapp.core.presentation.util

import com.suwonsmartapp.recipeapp.R
import com.suwonsmartapp.recipeapp.core.domain.DataError

// 여러 화면에서 공용으로 쓰는 오류 문구
fun DataError.toUiText(): UiText {
    val id = when (this) {
        DataError.Network.NO_INTERNET -> R.string.error_no_internet
        DataError.Network.REQUEST_TIMEOUT -> R.string.error_request_timeout
        DataError.Network.SERVER_ERROR,
        DataError.Network.SERVICE_UNAVAILABLE -> R.string.error_server
        DataError.Network.UNAUTHORIZED -> R.string.error_unauthorized
        DataError.Network.NOT_FOUND,
        DataError.Local.NOT_FOUND -> R.string.error_not_found
        DataError.Network.TOO_MANY_REQUESTS -> R.string.error_too_many_requests
        DataError.Network.SERIALIZATION -> R.string.error_serialization
        DataError.Network.BAD_REQUEST,
        DataError.Network.FORBIDDEN,
        DataError.Network.CONFLICT,
        DataError.Network.PAYLOAD_TOO_LARGE -> R.string.error_bad_request
        DataError.Local.DISK_FULL -> R.string.error_disk_full
        DataError.Network.UNKNOWN,
        DataError.Local.UNKNOWN -> R.string.error_unknown
    }
    return UiText.StringResource(id)
}
