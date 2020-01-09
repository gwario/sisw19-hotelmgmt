package com.sisw19.hotelmgnt.domain;

import javax.persistence.Embeddable;
import javax.persistence.Entity;
import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import java.math.BigDecimal;

@Embeddable
public class InvoicePrice {
    @DecimalMin(value = "0")
    private BigDecimal price;

    @DecimalMin(value = "0")
    @DecimalMax(value = "100")
    private Double discountPercent;

    private String note;

    private String roomNumber;
}
