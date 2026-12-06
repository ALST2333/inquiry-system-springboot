package com.example.xunjia.service.impl;

import com.example.xunjia.dto.InquiryDTO;
import com.example.xunjia.entity.Inquiry;
import com.example.xunjia.entity.Part;
import com.example.xunjia.repository.InquiryRepository;
import com.example.xunjia.repository.PartRepository;
import com.example.xunjia.service.InquiryService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class InquiryServiceImpl implements InquiryService {

    private final InquiryRepository inquiryRepository;
    private final PartRepository partRepository;

    public InquiryServiceImpl(InquiryRepository inquiryRepository, PartRepository partRepository) {
        this.inquiryRepository = inquiryRepository;
        this.partRepository = partRepository;
    }

    @Override
    public List<InquiryDTO> getAllInquiries() {
        return inquiryRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public InquiryDTO getInquiryById(Long id) {
        Inquiry inquiry = inquiryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("询价单不存在: " + id));
        return convertToDTO(inquiry);
    }

    @Override
    public InquiryDTO createInquiry(InquiryDTO inquiryDTO) {
        Part part = partRepository.findById(inquiryDTO.getPartId())
                .orElseThrow(() -> new RuntimeException("零件不存在: " + inquiryDTO.getPartId()));

        Inquiry inquiry = new Inquiry();
        inquiry.setInquiryCode(generateInquiryCode());
        inquiry.setPart(part);
        inquiry.setQuantity(inquiryDTO.getQuantity());
        inquiry.setRequirement(inquiryDTO.getRequirement());
        inquiry.setTargetPrice(inquiryDTO.getTargetPrice());
        inquiry.setStatus("pending");
        inquiry.setCreatedAt(LocalDateTime.now());
        inquiry.setUpdatedAt(LocalDateTime.now());

        Inquiry saved = inquiryRepository.save(inquiry);
        return convertToDTO(saved);
    }

    @Override
    public InquiryDTO updateInquiry(Long id, InquiryDTO inquiryDTO) {
        Inquiry existing = inquiryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("询价单不存在: " + id));

        if (inquiryDTO.getPartId() != null) {
            Part part = partRepository.findById(inquiryDTO.getPartId())
                    .orElseThrow(() -> new RuntimeException("零件不存在: " + inquiryDTO.getPartId()));
            existing.setPart(part);
        }

        existing.setQuantity(inquiryDTO.getQuantity());
        existing.setRequirement(inquiryDTO.getRequirement());
        existing.setTargetPrice(inquiryDTO.getTargetPrice());
        if (inquiryDTO.getStatus() != null) {
            existing.setStatus(inquiryDTO.getStatus());
        }
        existing.setUpdatedAt(LocalDateTime.now());

        Inquiry updated = inquiryRepository.save(existing);
        return convertToDTO(updated);
    }

    @Override
    public void deleteInquiry(Long id) {
        if (!inquiryRepository.existsById(id)) {
            throw new RuntimeException("询价单不存在: " + id);
        }
        inquiryRepository.deleteById(id);
    }

    @Override
    public List<InquiryDTO> getInquiriesByStatus(String status) {
        return inquiryRepository.findByStatus(status).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private InquiryDTO convertToDTO(Inquiry inquiry) {
        InquiryDTO dto = new InquiryDTO();
        dto.setId(inquiry.getId());
        dto.setInquiryCode(inquiry.getInquiryCode());
        dto.setPartId(inquiry.getPart().getId());
        dto.setPartCode(inquiry.getPart().getPartCode());
        dto.setPartName(inquiry.getPart().getPartName());
        dto.setQuantity(inquiry.getQuantity());
        dto.setRequirement(inquiry.getRequirement());
        dto.setTargetPrice(inquiry.getTargetPrice());
        dto.setStatus(inquiry.getStatus());
        return dto;
    }

    private String generateInquiryCode() {
        return "INQ" + System.currentTimeMillis();
    }
}
