package com.customer.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.customer.dto.CouponRequestDto;
import com.customer.dto.CouponResponseDto;
import com.customer.exception.BadRequestException;
import com.customer.exception.ResourceNotFoundException;
import com.customer.model.Coupon;
import com.customer.model.CouponUsage;
import com.customer.model.Customer;
import com.customer.model.CustomerScope;
import com.customer.model.UsageType;
import com.customer.repository.CouponRepository;
import com.customer.repository.CouponUsageRepository;
import com.customer.repository.CustomerRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;
    private final CustomerRepository customerRepository;
    private final CouponUsageRepository usageRepository;

    @Override
    public CouponResponseDto createCoupon(CouponRequestDto dto) {
        validateDto(dto, true);

        if (couponRepository.findByCouponCode(dto.getCouponCode()).isPresent()) 
        {
            throw new BadRequestException("Coupon code already exists");
        }

        Coupon c = new Coupon();
        mapDtoToEntity(dto, c);

        if (dto.getCustomerScope() == CustomerScope.SELECTED) {
            Set<Customer> customers = fetchCustomers(dto.getSelectedCustomerIds());
            if (customers.isEmpty()) throw new BadRequestException("Selected customers not found or empty");
            c.setSelectedCustomers(customers);
        }

        Coupon saved = couponRepository.save(c);
        return toDto(saved);
    }

    @Override
    public List<CouponResponseDto> listCoupons() {
        return couponRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    @Override
    public CouponResponseDto getCoupon(Long id) {
        Coupon c = couponRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Coupon not found with id " + id));
        return toDto(c);
    }

    @Override
    public CouponResponseDto updateCoupon(Long id, CouponRequestDto dto) {
        validateDto(dto, false);

        Coupon existing = couponRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Coupon not found with id " + id));

        // if coupon code updated, ensure uniqueness
        if (!existing.getCouponCode().equals(dto.getCouponCode())) {
            couponRepository.findByCouponCode(dto.getCouponCode()).ifPresent(c -> {
                throw new BadRequestException("Coupon code already exists");
            });
        }

        mapDtoToEntity(dto, existing);

        if (dto.getCustomerScope() == CustomerScope.SELECTED) {
            Set<Customer> customers = fetchCustomers(dto.getSelectedCustomerIds());
            existing.setSelectedCustomers(customers);
        } else {
            existing.getSelectedCustomers().clear();
        }

        existing.setUpdatedAt(LocalDateTime.now());
        Coupon saved = couponRepository.save(existing);
        return toDto(saved);
    }

    @Override
    public void deleteCoupon(Long id) {
        Coupon existing = couponRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Coupon not found with id " + id));
        couponRepository.delete(existing);
    }

    @Override
    public void recordUsage(Long couponId, Long customerId) {
        Coupon coupon = couponRepository.findById(couponId).orElseThrow(() -> new ResourceNotFoundException("Coupon not found"));
        Customer customer = customerRepository.findById(customerId).orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        if (coupon.getExpiryAt().isBefore(LocalDateTime.now())) throw new BadRequestException("Coupon expired");

        if (coupon.getCustomerScope() == CustomerScope.SELECTED && (coupon.getSelectedCustomers() == null || !coupon.getSelectedCustomers().contains(customer))) {
            throw new BadRequestException("Coupon not valid for this customer");
        }

        Optional<CouponUsage> opt = usageRepository.findByCouponAndCustomer(coupon, customer);
        CouponUsage usage = opt.orElseGet(() -> CouponUsage.builder().coupon(coupon).customer(customer).usageCount(0).build());

        if (coupon.getUsageType() == UsageType.LIMITED) {
            int limit = coupon.getUsageLimitPerCustomer() == null ? 0 : coupon.getUsageLimitPerCustomer();
            if (usage.getUsageCount() >= limit) throw new BadRequestException("Usage limit exceeded for this customer");
        }

        usage.setUsageCount(usage.getUsageCount() + 1);
        usage.setLastUsedAt(LocalDateTime.now());
        usageRepository.save(usage);
    }

    private void validateDto(CouponRequestDto dto, boolean isCreate) {
        if (dto.getExpiryAt() == null || dto.getExpiryAt().isBefore(LocalDateTime.now())) {
            throw new BadRequestException("expiryAt must be a future datetime");
        }
        if (dto.getDiscountValue() == null || dto.getDiscountValue().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("discountValue must be greater than zero");
        }
        if (dto.getCustomerScope() == CustomerScope.SELECTED &&
                (dto.getSelectedCustomerIds() == null || dto.getSelectedCustomerIds().isEmpty())) {
            throw new BadRequestException("selectedCustomerIds is required when customerScope = SELECTED");
        }
        if (dto.getUsageType() == UsageType.LIMITED && (dto.getUsageLimitPerCustomer() == null || dto.getUsageLimitPerCustomer() <= 0)) {
            throw new BadRequestException("usageLimitPerCustomer must be > 0 when usageType = LIMITED");
        }
    }

    private void mapDtoToEntity(CouponRequestDto dto, Coupon entity) {
        entity.setTitle(dto.getTitle());
        entity.setCouponCode(dto.getCouponCode());
        entity.setDiscountType(dto.getDiscountType());
        entity.setDiscountValue(dto.getDiscountValue());
        entity.setExpiryAt(dto.getExpiryAt());
        entity.setCustomerScope(dto.getCustomerScope());
        entity.setMinimumAmount(dto.getMinimumAmount() == null ? BigDecimal.ZERO : dto.getMinimumAmount());
        entity.setMaxDiscountAmount(dto.getMaxDiscountAmount());
        entity.setUsageType(dto.getUsageType());
        entity.setUsageLimitPerCustomer(dto.getUsageType() == UsageType.LIMITED ? dto.getUsageLimitPerCustomer() : null);
    }

    private Set<Customer> fetchCustomers(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return Collections.emptySet();
        List<Customer> list = customerRepository.findAllById(ids);
        return new HashSet<>(list);
    }

    private CouponResponseDto toDto(Coupon c) {
        List<Long> selected = c.getSelectedCustomers() == null ? Collections.emptyList()
                : c.getSelectedCustomers().stream().map(Customer::getId).collect(Collectors.toList());

        return CouponResponseDto.builder()
                .id(c.getId())
                .title(c.getTitle())
                .couponCode(c.getCouponCode())
                .discountType(c.getDiscountType())
                .discountValue(c.getDiscountValue())
                .expiryAt(c.getExpiryAt())
                .customerScope(c.getCustomerScope())
                .selectedCustomerIds(selected)
                .minimumAmount(c.getMinimumAmount())
                .maxDiscountAmount(c.getMaxDiscountAmount())
                .usageType(c.getUsageType())
                .usageLimitPerCustomer(c.getUsageLimitPerCustomer())
                .createdAt(c.getCreatedAt())
                .updatedAt(c.getUpdatedAt())
                .build();
    }

}
