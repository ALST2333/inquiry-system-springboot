package com.example.xunjia.service;

import com.example.xunjia.dto.InquiryDTO;

import java.util.List;

public interface InquiryService {
    List<InquiryDTO> getAllInquiries();
    InquiryDTO getInquiryById(Long id);
    InquiryDTO createInquiry(InquiryDTO inquiryDTO);
    InquiryDTO updateInquiry(Long id, InquiryDTO inquiryDTO);
    void deleteInquiry(Long id);
    List<InquiryDTO> getInquiriesByStatus(String status);
}
