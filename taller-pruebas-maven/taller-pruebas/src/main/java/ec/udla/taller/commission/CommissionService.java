package ec.udla.taller.commission;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class CommissionService {
    private static final BigDecimal MIDDLE_THRESHOLD = new BigDecimal("1000");
    private static final BigDecimal UPPER_THRESHOLD = new BigDecimal("5000");

    private final CommissionRates rates;

    public CommissionService(CommissionRates rates) {
        this.rates = rates;
    }

    public BigDecimal calculate(BigDecimal amount) {
        if (amount == null || amount.signum() < 0) {
            throw new IllegalArgumentException("El monto debe ser cero o positivo");
        }

        BigDecimal rate;
        if (amount.compareTo(MIDDLE_THRESHOLD) < 0) {
            rate = rates.lower();
        } else if (amount.compareTo(UPPER_THRESHOLD) < 0) {
            rate = rates.middle();
        } else {
            rate = rates.upper();
        }
        return amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
    }
}
