package com.suwonsmartapp.recipeapp.auth.data.datasources

import com.suwonsmartapp.recipeapp.auth.data.models.SignInRequestDto
import com.suwonsmartapp.recipeapp.auth.data.models.SignInResponseDto
import com.suwonsmartapp.recipeapp.core.network.Response
import com.suwonsmartapp.recipeapp.core.network.StatusCode
import kotlinx.serialization.json.Json

// 서버 대신 qwer / 1234 계정 하나만 통과시키는 가짜 로그인
class FakeAuthDataSource(
    private val authJson: String = """
        {
            "accessToken": "fake-access-token"
        }
    """.trimIndent(),
    // true면 계정 검사 없이 무조건 로그인 성공 (개발 중 빠른 확인용)
    private val skipValidation: Boolean = false,
) : AuthDataSource {
    override suspend fun signIn(request: SignInRequestDto): Response<SignInResponseDto> {
        // 계정이 틀리면 401
        val isValid = request.email == VALID_EMAIL && request.password == VALID_PASSWORD
        if (!skipValidation && !isValid) {
            return Response(statusCode = StatusCode.Unauthorized, body = null)
        }

        return Response(
            statusCode = StatusCode.Ok,
            body = Json.decodeFromString<SignInResponseDto>(authJson),
        )
    }

    companion object {
        private const val VALID_EMAIL = "qwer"
        private const val VALID_PASSWORD = "1234"
    }
}
