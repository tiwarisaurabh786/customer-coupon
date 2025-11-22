package com.customer.service;


import java.util.List;

import com.customer.dto.CouponRequestDto;
import com.customer.dto.CouponResponseDto;

public interface CouponService {
    CouponResponseDto createCoupon(CouponRequestDto dto);
    List<CouponResponseDto> listCoupons();
    CouponResponseDto getCoupon(Long id);
    CouponResponseDto updateCoupon(Long id, CouponRequestDto dto);
    void deleteCoupon(Long id);
    void recordUsage(Long couponId, Long customerId);
}
