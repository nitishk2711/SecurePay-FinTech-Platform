
package com.securepay.merchant_service.entity;

import com.securepay.merchant_service.enums.BusinessType;
import com.securepay.merchant_service.enums.KycStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(
        name = "merchant_kyc",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_merchant_kyc_version",
                        columnNames = {"merchant_id", "version"}
                )
        },
        indexes = {
                @Index(
                        name = "idx_merchant_kyc_merchant",
                        columnList = "merchant_id"
                )
        }
)
@Getter
@Setter
public class MerchantKyc {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "merchant_id", nullable = false)
    private Merchant merchant;

    @Column(nullable = false)
    private Integer version = 1;

    @Enumerated(EnumType.STRING)
    @Column(name = "business_type", nullable = false)
    private BusinessType businessType;

    @Column(name = "pan_number", length = 10)
    private String panNumber;

    @Column(name = "gst_number", length = 15)
    private String gstNumber;

    @Column(name = "registered_address", nullable = false, length = 1000)
    private String registeredAddress;

    @Enumerated(EnumType.STRING)
    @Column(name = "kyc_status", nullable = false)
    private KycStatus kycStatus = KycStatus.NOT_SUBMITTED;

    private Instant submittedAt;

    private Instant reviewedAt;

    @Column(length = 1000)
    private String rejectionReason;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }
}
