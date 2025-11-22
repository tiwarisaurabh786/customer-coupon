package com.customer.dto;

import lombok.*;

import javax.validation.constraints.*;

import com.customer.model.CustomerScope;
import com.customer.model.DiscountType;
import com.customer.model.UsageType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CouponRequestDto {

    @NotBlank
    private String title;

    @NotBlank
    private String couponCode;

    @NotNull
    private DiscountType discountType;

    @NotNull
    @DecimalMin(value = "0.01", message = "discountValue must be > 0")
    private BigDecimal discountValue;

    @NotNull
    private LocalDateTime expiryAt;

    @NotNull
    private CustomerScope customerScope; // ALL or SELECTED

    // if SELECTED
    private List<Long> selectedCustomerIds;

    @DecimalMin(value = "0.00")
    private BigDecimal minimumAmount;

    private BigDecimal maxDiscountAmount;

    @NotNull
    private UsageType usageType;

    // if usageType == LIMITED
    private Integer usageLimitPerCustomer;
}
