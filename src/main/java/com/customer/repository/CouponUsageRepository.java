package com.customer.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.customer.model.Coupon;
import com.customer.model.CouponUsage;
import com.customer.model.Customer;

import java.util.Optional;

public interface CouponUsageRepository extends JpaRepository<CouponUsage, Long> {
    Optional<CouponUsage> findByCouponAndCustomer(Coupon coupon, Customer customer);
}
