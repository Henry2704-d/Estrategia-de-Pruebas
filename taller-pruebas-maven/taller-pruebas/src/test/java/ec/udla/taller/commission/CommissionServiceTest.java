package ec.udla.taller.commission;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommissionServiceTest {
    @Mock
    private CommissionRates rates;

    @InjectMocks
    private CommissionService service;

    @ParameterizedTest
    @CsvSource({
            "0, 0.00",
            "999.99, 20.00",
            "1000.00, 40.00",
            "1000.01, 40.00",
            "4999.99, 200.00",
            "5000.00, 300.00",
            "5000.01, 300.00",
            "10.24, 0.20",
            "10.25, 0.21"
    })
    void appliesTheCorrectTierAndRoundsHalfUp(String amount, String expected) {
        var serviceWithStandardRates = new CommissionService(new StandardCommissionRates());

        assertEquals(new BigDecimal(expected),
                serviceWithStandardRates.calculate(new BigDecimal(amount)));
    }

    @Test
    void usesTheInjectedRateForTheSelectedTier() {
        when(rates.middle()).thenReturn(new BigDecimal("0.035"));

        assertEquals(new BigDecimal("35.00"), service.calculate(new BigDecimal("1000")));
        verify(rates).middle();
        verifyNoMoreInteractions(rates);
    }

    @Test
    void rejectsNullAndNegativeAmountsBeforeLookingUpRates() {
        assertThrows(IllegalArgumentException.class, () -> service.calculate(null));
        assertThrows(IllegalArgumentException.class, () -> service.calculate(new BigDecimal("-0.01")));
        verifyNoInteractions(rates);
    }
}
