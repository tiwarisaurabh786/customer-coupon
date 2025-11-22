package com.customer.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.customer.model.CustomerScope;
import com.customer.model.DiscountType;
import com.customer.model.UsageType;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CouponResponseDto {
    private Long id;
    private String title;
    private String couponCode;
    private DiscountType discountType;
    private BigDecimal discountValue;
    private LocalDateTime expiryAt;
    private CustomerScope customerScope;
    private List<Long> selectedCustomerIds;
    private BigDecimal minimumAmount;
    private BigDecimal maxDiscountAmount;
    private UsageType usageType;
    private Integer usageLimitPerCustomer;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
