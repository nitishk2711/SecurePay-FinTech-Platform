package com.securepay.merchant_service.repository;

import com.securepay.merchant_service.entity.Merchant;
import com.securepay.merchant_service.entity.MerchantKyc;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MerchantKycRepository extends JpaRepository<MerchantKyc, String> {

    Optional<MerchantKyc> findTopByMerchantOrderByVersionDesc(Merchant merchant);

    boolean existsByMerchantAndVersion(Merchant merchant, Integer version);
}
