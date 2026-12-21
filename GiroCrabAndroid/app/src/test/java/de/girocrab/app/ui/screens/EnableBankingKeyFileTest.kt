package de.girocrab.app.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EnableBankingKeyFileTest {
    private val samplePkcs8Key = """
        -----BEGIN PRIVATE KEY-----
        MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQCtest
        -----END PRIVATE KEY-----
    """.trimIndent()

    private val sampleRsaKey = """
        -----BEGIN RSA PRIVATE KEY-----
        MIIEowIBAAKCAQEAtest
        -----END RSA PRIVATE KEY-----
    """.trimIndent()

    @Test
    fun extractsLowercaseUuidFromFileName() {
        assertEquals(
            "123e4567-e89b-12d3-a456-426614174000",
            EnableBankingKeyFile.applicationIdFromFileName("123E4567-E89B-12D3-A456-426614174000.pem"),
        )
        assertEquals(
            "abcdef01-2345-6789-abcd-ef0123456789",
            EnableBankingKeyFile.applicationIdFromFileName("downloads/enablebanking_ABCDEF01-2345-6789-ABCD-EF0123456789 (1).pem"),
        )
    }

    @Test
    fun returnsNullWhenFileNameHasNoUuid() {
        assertNull(EnableBankingKeyFile.applicationIdFromFileName("private_key.pem"))
        assertNull(EnableBankingKeyFile.applicationIdFromFileName("123e4567-e89b-12d3-a456-42661417400.pem"))
        assertNull(EnableBankingKeyFile.applicationIdFromFileName(""))
    }

    @Test
    fun detectsValidPrivateKeyHeaders() {
        assertTrue(EnableBankingKeyFile.looksLikePrivateKey(samplePkcs8Key))
        assertTrue(EnableBankingKeyFile.looksLikePrivateKey(sampleRsaKey))
    }

    @Test
    fun rejectsPublicKeysCertificatesAndPlainText() {
        assertFalse(EnableBankingKeyFile.looksLikePrivateKey("-----BEGIN PUBLIC KEY-----\nabc\n-----END PUBLIC KEY-----"))
        assertFalse(EnableBankingKeyFile.looksLikePrivateKey("-----BEGIN CERTIFICATE-----\nabc\n-----END CERTIFICATE-----"))
        assertFalse(EnableBankingKeyFile.looksLikePrivateKey("not a key at all"))
        assertFalse(EnableBankingKeyFile.looksLikePrivateKey(""))
    }

    @Test
    fun parsePemFileTrimsContentAndExtractsApplicationId() {
        val result = EnableBankingKeyFile.parsePemFile(
            fileName = "550E8400-E29B-41D4-A716-446655440000.pem",
            content = "\n  $samplePkcs8Key  \n",
        )
        assertTrue(result.isSuccess)
        val parsed = result.getOrThrow()
        assertEquals(samplePkcs8Key, parsed.pem)
        assertEquals("550e8400-e29b-41d4-a716-446655440000", parsed.applicationId)
    }

    @Test
    fun parsePemFileSucceedsWithoutUuidInFileName() {
        val result = EnableBankingKeyFile.parsePemFile(
            fileName = "my-key.pem",
            content = sampleRsaKey,
        )
        assertTrue(result.isSuccess)
        val parsed = result.getOrThrow()
        assertEquals(sampleRsaKey, parsed.pem)
        assertNull(parsed.applicationId)
    }

    @Test
    fun parsePemFileRejectsInvalidContentWithClearGermanMessage() {
        val result = EnableBankingKeyFile.parsePemFile(
            fileName = "550e8400-e29b-41d4-a716-446655440000.pem",
            content = "hello world",
        )
        assertTrue(result.isFailure)
        val message = result.exceptionOrNull()?.message.orEmpty()
        assertEquals(EnableBankingKeyFile.INVALID_PEM_MESSAGE, message)
        assertTrue(message.contains("kein privater Schlüssel"))
        assertTrue(message.contains(".pem-Datei"))
    }
}
