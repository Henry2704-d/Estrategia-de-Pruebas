package ec.udla.taller.commission;

import java.math.BigDecimal;

public interface CommissionRates {
    BigDecimal lower();
    BigDecimal middle();
    BigDecimal upper();
}
