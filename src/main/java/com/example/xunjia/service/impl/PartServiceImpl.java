package com.example.xunjia.service.impl;

import com.example.xunjia.dto.PartDTO;
import com.example.xunjia.entity.Part;
import com.example.xunjia.repository.PartRepository;
import com.example.xunjia.service.PartService;
import com.example.xunjia.service.VectorService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PartServiceImpl implements PartService {

    private final PartRepository partRepository;
    private final VectorService vectorService;

    public PartServiceImpl(PartRepository partRepository, VectorService vectorService) {
        this.partRepository = partRepository;
        this.vectorService = vectorService;
    }

    @Override
    public List<PartDTO> getAllParts() {
        return partRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public PartDTO getPartById(Long id) {
        Part part = partRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("零件不存在: " + id));
        return convertToDTO(part);
    }

    @Override
    public PartDTO createPart(PartDTO partDTO) {
        Part part = convertToEntity(partDTO);
        part.setPartCode(generatePartCode());
        part.setCreatedAt(LocalDateTime.now());
        part.setUpdatedAt(LocalDateTime.now());
        Part saved = partRepository.save(part);
        String text = saved.getPartName() + " " + saved.getMaterial() + " " + saved.getSpecification() + " " + saved.getDescription();
        vectorService.upsertPartVector(saved.getId(), text);
        return convertToDTO(saved);
    }

    @Override
    public PartDTO updatePart(Long id, PartDTO partDTO) {
        Part existing = partRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("零件不存在: " + id));
        BeanUtils.copyProperties(partDTO, existing, "id", "partCode", "createdAt");
        existing.setUpdatedAt(LocalDateTime.now());
        Part updated = partRepository.save(existing);
        String text = updated.getPartName() + " " + updated.getMaterial() + " " + updated.getSpecification() + " " + updated.getDescription();
        vectorService.upsertPartVector(updated.getId(), text);
        return convertToDTO(updated);
    }

    @Override
    public void deletePart(Long id) {
        if (!partRepository.existsById(id)) {
            throw new RuntimeException("零件不存在: " + id);
        }
        partRepository.deleteById(id);
        ((VectorServiceImpl) vectorService).deletePartVector(id);
    }

    private PartDTO convertToDTO(Part part) {
        PartDTO dto = new PartDTO();
        BeanUtils.copyProperties(part, dto);
        return dto;
    }

    private Part convertToEntity(PartDTO dto) {
        Part part = new Part();
        BeanUtils.copyProperties(dto, part);
        return part;
    }

    private String generatePartCode() {
        return "PRT" + System.currentTimeMillis();
    }
}
