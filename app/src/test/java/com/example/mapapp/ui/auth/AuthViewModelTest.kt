package com.example.mapapp.ui.auth

import com.example.mapapp.testutil.FakeAuthRepository
import com.example.mapapp.testutil.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `invalid email shows validation error without calling repository`() = runTest {
        val authRepo = FakeAuthRepository()
        val viewModel = AuthViewModel(authRepo)

        viewModel.onEmailChanged("not-an-email")
        viewModel.onPasswordChanged("secret123")
        viewModel.submit()

        assertNotNull(viewModel.uiState.value.errorMessage)
        assertEquals(0, authRepo.signInCalls)
    }

    @Test
    fun `short password shows validation error`() = runTest {
        val authRepo = FakeAuthRepository()
        val viewModel = AuthViewModel(authRepo)

        viewModel.onEmailChanged("user@example.com")
        viewModel.onPasswordChanged("123")
        viewModel.submit()

        assertNotNull(viewModel.uiState.value.errorMessage)
        assertEquals(0, authRepo.signInCalls)
    }

    @Test
    fun `register mode validates matching confirm password`() = runTest {
        val authRepo = FakeAuthRepository()
        val viewModel = AuthViewModel(authRepo)

        viewModel.onModeChanged(true)
        viewModel.onEmailChanged("user@example.com")
        viewModel.onPasswordChanged("secret123")
        viewModel.onConfirmPasswordChanged("different")
        viewModel.submit()

        assertEquals("Passwords do not match.", viewModel.uiState.value.errorMessage)
        assertEquals(0, authRepo.registerCalls)
    }

    @Test
    fun `successful login clears sensitive fields`() = runTest {
        val authRepo = FakeAuthRepository()
        val viewModel = AuthViewModel(authRepo)

        viewModel.onEmailChanged("user@example.com")
        viewModel.onPasswordChanged("secret123")
        viewModel.submit()

        assertEquals(1, authRepo.signInCalls)
        assertFalse(viewModel.uiState.value.isLoading)
        assertNull(viewModel.uiState.value.errorMessage)
        assertEquals("", viewModel.uiState.value.password)
    }
}
