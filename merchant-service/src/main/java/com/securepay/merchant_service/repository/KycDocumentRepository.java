package com.securepay.merchant_service.repository;

import com.securepay.merchant_service.entity.KycDocument;
import com.securepay.merchant_service.entity.MerchantKyc;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KycDocumentRepository extends JpaRepository<KycDocument, String> {
    List<KycDocument> findByMerchantKyc(MerchantKyc merchantKyc);

}
