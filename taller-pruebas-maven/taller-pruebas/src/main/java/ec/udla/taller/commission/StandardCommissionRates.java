package ec.udla.taller.commission;

import java.math.BigDecimal;

public class StandardCommissionRates implements CommissionRates {
    @Override
    public BigDecimal lower() {
        return new BigDecimal("0.02");
    }

    @Override
    public BigDecimal middle() {
        return new BigDecimal("0.04");
    }

    @Override
    public BigDecimal upper() {
        return new BigDecimal("0.06");
    }
}
