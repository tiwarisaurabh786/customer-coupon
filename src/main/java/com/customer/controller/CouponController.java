package com.customer.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.customer.dto.CouponRequestDto;
import com.customer.dto.CouponResponseDto;
import com.customer.service.CouponService;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/coupons")
@RequiredArgsConstructor
@Validated
public class CouponController {

    private final CouponService couponService;

    @PostMapping
    public ResponseEntity<CouponResponseDto> create(@Valid @RequestBody CouponRequestDto dto) {
        return ResponseEntity.ok(couponService.createCoupon(dto));
    }

    @GetMapping
    public ResponseEntity<List<CouponResponseDto>> list() {
        return ResponseEntity.ok(couponService.listCoupons());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CouponResponseDto> get(@PathVariable Long id) {
        return ResponseEntity.ok(couponService.getCoupon(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CouponResponseDto> update(@PathVariable Long id, @Valid @RequestBody CouponRequestDto dto) {
        return ResponseEntity.ok(couponService.updateCoupon(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        couponService.deleteCoupon(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/use")
    public ResponseEntity<?> useCoupon(@PathVariable Long id, @RequestParam Long customerId) {
        couponService.recordUsage(id, customerId);
        return ResponseEntity.ok().body("Usage recorded");
    }
}
