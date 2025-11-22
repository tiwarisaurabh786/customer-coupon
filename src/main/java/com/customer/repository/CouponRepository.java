package com.customer.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.customer.model.Coupon;

import java.util.Optional;

public interface CouponRepository extends JpaRepository<Coupon, Long> {
    Optional<Coupon> findByCouponCode(String couponCode);
}
