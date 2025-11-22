package com.customer.model;

import lombok.*;
import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "coupon")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(name = "coupon_code", unique = true, nullable = false)
    private String couponCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "discount_type", nullable = false)
    private DiscountType discountType;

    @Column(name = "discount_value", precision = 14, scale = 2, nullable = false)
    private BigDecimal discountValue;

    @Column(name = "expiry_at", nullable = false)
    private LocalDateTime expiryAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "customer_scope", nullable = false)
    private CustomerScope customerScope; // ALL or SELECTED

    @Column(name = "minimum_amount", precision = 14, scale = 2)
    private BigDecimal minimumAmount = BigDecimal.ZERO;

    @Column(name = "max_discount_amount", precision = 14, scale = 2)
    private BigDecimal maxDiscountAmount;

    @Enumerated(EnumType.STRING)
    @Column(name = "usage_type", nullable = false)
    private UsageType usageType; // UNLIMITED or LIMITED

    @Column(name = "usage_limit_per_customer")
    private Integer usageLimitPerCustomer; // null if unlimited

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    // If customerScope == SELECTED then this stores selected customers
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "coupon_selected_customer",
            joinColumns = @JoinColumn(name = "coupon_id"),
            inverseJoinColumns = @JoinColumn(name = "customer_id"))
    @Builder.Default
    private Set<Customer> selectedCustomers = new HashSet<>();
}
