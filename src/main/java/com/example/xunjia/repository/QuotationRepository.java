package com.example.xunjia.repository;

import com.example.xunjia.entity.Quotation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuotationRepository extends JpaRepository<Quotation, Long> {
    Optional<Quotation> findByQuotationCode(String quotationCode);
    List<Quotation> findByInquiryId(Long inquiryId);
    List<Quotation> findBySupplierId(Long supplierId);
    List<Quotation> findByStatus(String status);
    Optional<Quotation> findByInquiryIdAndSupplierId(Long inquiryId, Long supplierId);
}
