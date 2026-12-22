package com.example

import com.example.model.BookingFlowStatus
import com.example.model.CUIDO_ADMIN_EMAIL
import com.example.model.CuidoContracts
import com.example.model.FeeCalculator
import com.example.model.PasswordStrengthEvaluator
import com.example.model.PasswordStrengthLevel
import com.example.model.PaymentMethod
import com.example.model.PaymentSettings
import com.example.model.UserRole
import com.example.util.QrMatrixBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CuidoAuditUnitTest {

    @Test
    fun `fee calculator applies 12 percent commission with 88 percent caregiver net`() {
        val base = 40000
        assertEquals(0, FeeCalculator.clientFee(base))
        assertEquals(40000, FeeCalculator.totalClientPays(base))
        assertEquals(4800, FeeCalculator.caregiverCommission(base))
        assertEquals(35200, FeeCalculator.caregiverNet(base))
    }

    @Test
    fun `password strength requires min 8 chars and symbol`() {
        val weakShort = PasswordStrengthEvaluator.evaluate("Abc*12")
        assertFalse(weakShort.isValid)
        assertEquals(PasswordStrengthLevel.DEBIL, weakShort.level)

        val weakNoSymbol = PasswordStrengthEvaluator.evaluate("Abcdefgh12")
        assertFalse(weakNoSymbol.isValid)
        assertEquals(PasswordStrengthLevel.DEBIL, weakNoSymbol.level)

        val medium = PasswordStrengthEvaluator.evaluate("cuido*26")
        assertTrue(medium.isValid)
        assertEquals(PasswordStrengthLevel.MEDIA, medium.level)

        val strong = PasswordStrengthEvaluator.evaluate("Cuido*2026")
        assertTrue(strong.isValid)
        assertEquals(PasswordStrengthLevel.FUERTE, strong.level)
    }

    @Test
    fun `qr matrix builder generates deterministic non-empty square matrix`() {
        val m1 = QrMatrixBuilder.buildMatrix("CUIDO|VERIFY|TOKEN-123", size = 21)
        val m2 = QrMatrixBuilder.buildMatrix("CUIDO|VERIFY|TOKEN-123", size = 21)
        assertEquals(21, m1.size)
        assertEquals(21, m1[0].size)
        assertTrue(m1.contentDeepEquals(m2))
    }

    @Test
    fun `payment settings and role contracts cover all roles and methods`() {
        val settings = PaymentSettings()
        assertTrue(settings.isConfigured(PaymentMethod.NEQUI_QR))
        assertTrue(settings.isConfigured(PaymentMethod.NU))
        assertFalse(settings.isConfigured(PaymentMethod.BANCOLOMBIA))
        assertEquals("agencyarcadian@gmail.com", CUIDO_ADMIN_EMAIL)
        assertEquals(UserRole.ADMIN.panelTitle, "Panel de administración")
        assertTrue(CuidoContracts.sectionsFor(UserRole.CUIDADOR).isNotEmpty())
        assertTrue(CuidoContracts.sectionsFor(UserRole.CLIENTE).isNotEmpty())
        assertTrue(CuidoContracts.sectionsFor(UserRole.TIENDA).isNotEmpty())
        assertEquals(BookingFlowStatus.PAGO_LIBERADO.label, "Pago liberado")
    }
}
