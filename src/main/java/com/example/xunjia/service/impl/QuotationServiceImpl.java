package com.example.xunjia.service.impl;

import com.example.xunjia.dto.QuotationDTO;
import com.example.xunjia.entity.Inquiry;
import com.example.xunjia.entity.Quotation;
import com.example.xunjia.entity.Supplier;
import com.example.xunjia.repository.InquiryRepository;
import com.example.xunjia.repository.QuotationRepository;
import com.example.xunjia.repository.SupplierRepository;
import com.example.xunjia.service.QuotationService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class QuotationServiceImpl implements QuotationService {

    private final QuotationRepository quotationRepository;
    private final InquiryRepository inquiryRepository;
    private final SupplierRepository supplierRepository;

    public QuotationServiceImpl(QuotationRepository quotationRepository,
                                InquiryRepository inquiryRepository,
                                SupplierRepository supplierRepository) {
        this.quotationRepository = quotationRepository;
        this.inquiryRepository = inquiryRepository;
        this.supplierRepository = supplierRepository;
    }

    @Override
    public List<QuotationDTO> getAllQuotations() {
        return quotationRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public QuotationDTO getQuotationById(Long id) {
        Quotation quotation = quotationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("报价单不存在: " + id));
        return convertToDTO(quotation);
    }

    @Override
    public QuotationDTO createQuotation(QuotationDTO quotationDTO) {
        Inquiry inquiry = inquiryRepository.findById(quotationDTO.getInquiryId())
                .orElseThrow(() -> new RuntimeException("询价单不存在: " + quotationDTO.getInquiryId()));

        Supplier supplier = supplierRepository.findById(quotationDTO.getSupplierId())
                .orElseThrow(() -> new RuntimeException("供应商不存在: " + quotationDTO.getSupplierId()));

        Quotation quotation = new Quotation();
        quotation.setQuotationCode(generateQuotationCode());
        quotation.setInquiry(inquiry);
        quotation.setSupplier(supplier);
        quotation.setUnitPrice(quotationDTO.getUnitPrice());
        quotation.setTotalPrice(quotationDTO.getUnitPrice().multiply(BigDecimal.valueOf(inquiry.getQuantity())));
        quotation.setRemark(quotationDTO.getRemark());
        quotation.setStatus("submitted");
        quotation.setCreatedAt(LocalDateTime.now());
        quotation.setUpdatedAt(LocalDateTime.now());

        Quotation saved = quotationRepository.save(quotation);
        return convertToDTO(saved);
    }

    @Override
    public QuotationDTO updateQuotation(Long id, QuotationDTO quotationDTO) {
        Quotation existing = quotationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("报价单不存在: " + id));

        if (quotationDTO.getUnitPrice() != null) {
            existing.setUnitPrice(quotationDTO.getUnitPrice());
            existing.setTotalPrice(quotationDTO.getUnitPrice().multiply(BigDecimal.valueOf(existing.getInquiry().getQuantity())));
        }
        existing.setRemark(quotationDTO.getRemark());
        if (quotationDTO.getStatus() != null) {
            existing.setStatus(quotationDTO.getStatus());
        }
        existing.setUpdatedAt(LocalDateTime.now());

        Quotation updated = quotationRepository.save(existing);
        return convertToDTO(updated);
    }

    @Override
    public void deleteQuotation(Long id) {
        if (!quotationRepository.existsById(id)) {
            throw new RuntimeException("报价单不存在: " + id);
        }
        quotationRepository.deleteById(id);
    }

    @Override
    public List<QuotationDTO> getQuotationsByInquiryId(Long inquiryId) {
        return quotationRepository.findByInquiryId(inquiryId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<QuotationDTO> getQuotationsBySupplierId(Long supplierId) {
        return quotationRepository.findBySupplierId(supplierId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private QuotationDTO convertToDTO(Quotation quotation) {
        QuotationDTO dto = new QuotationDTO();
        dto.setId(quotation.getId());
        dto.setQuotationCode(quotation.getQuotationCode());
        dto.setInquiryId(quotation.getInquiry().getId());
        dto.setInquiryCode(quotation.getInquiry().getInquiryCode());
        dto.setSupplierId(quotation.getSupplier().getId());
        dto.setSupplierCode(quotation.getSupplier().getSupplierCode());
        dto.setSupplierName(quotation.getSupplier().getSupplierName());
        dto.setUnitPrice(quotation.getUnitPrice());
        dto.setTotalPrice(quotation.getTotalPrice());
        dto.setRemark(quotation.getRemark());
        dto.setStatus(quotation.getStatus());
        return dto;
    }

    private String generateQuotationCode() {
        return "QUO" + System.currentTimeMillis();
    }
}
