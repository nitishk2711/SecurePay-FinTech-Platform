package com.securepay.merchant_service.entity;

import com.securepay.merchant_service.enums.DocumentVerificationStatus;
import com.securepay.merchant_service.enums.KycDocumentType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(
        name = "kyc_documents",
        indexes = {
                @Index(name = "idx_kyc_document_application", columnList = "merchant_kyc_id")
        }
)
@Getter
@Setter
public class KycDocument {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "merchant_kyc_id", nullable = false)
    private MerchantKyc merchantKyc;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false)
    private KycDocumentType documentType;

    @Column(name = "original_file_name", nullable = false)
    private String originalFileName;

    @Column(name = "storage_key", nullable = false, unique = true)
    private String storageKey;

    @Column(name = "content_type", nullable = false)
    private String contentType;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false)
    private DocumentVerificationStatus verificationStatus =
            DocumentVerificationStatus.PENDING;

    private Instant uploadedAt;

    private Instant verifiedAt;

    @Column(length = 1000)
    private String rejectionReason;

    @PrePersist
    void onCreate() {
        uploadedAt = Instant.now();
    }
}
