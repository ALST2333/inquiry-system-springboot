package com.example.xunjia.service;

import com.example.xunjia.dto.QuotationDTO;

import java.util.List;

public interface QuotationService {
    List<QuotationDTO> getAllQuotations();
    QuotationDTO getQuotationById(Long id);
    QuotationDTO createQuotation(QuotationDTO quotationDTO);
    QuotationDTO updateQuotation(Long id, QuotationDTO quotationDTO);
    void deleteQuotation(Long id);
    List<QuotationDTO> getQuotationsByInquiryId(Long inquiryId);
    List<QuotationDTO> getQuotationsBySupplierId(Long supplierId);
}
