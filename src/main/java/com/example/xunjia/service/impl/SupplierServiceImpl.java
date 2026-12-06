package com.example.xunjia.service.impl;

import com.example.xunjia.dto.SupplierDTO;
import com.example.xunjia.entity.Supplier;
import com.example.xunjia.repository.SupplierRepository;
import com.example.xunjia.service.SupplierService;
import com.example.xunjia.service.VectorService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;
    private final VectorService vectorService;

    public SupplierServiceImpl(SupplierRepository supplierRepository, VectorService vectorService) {
        this.supplierRepository = supplierRepository;
        this.vectorService = vectorService;
    }

    @Override
    public List<SupplierDTO> getAllSuppliers() {
        return supplierRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public SupplierDTO getSupplierById(Long id) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("供应商不存在: " + id));
        return convertToDTO(supplier);
    }

    @Override
    public SupplierDTO createSupplier(SupplierDTO supplierDTO) {
        Supplier supplier = convertToEntity(supplierDTO);
        supplier.setSupplierCode(generateSupplierCode());
        supplier.setCreatedAt(LocalDateTime.now());
        supplier.setUpdatedAt(LocalDateTime.now());
        Supplier saved = supplierRepository.save(supplier);
        String text = saved.getSupplierName() + " " + saved.getContactPerson() + " " + saved.getAddress() + " " + saved.getRemark();
        vectorService.upsertSupplierVector(saved.getId(), text);
        return convertToDTO(saved);
    }

    @Override
    public SupplierDTO updateSupplier(Long id, SupplierDTO supplierDTO) {
        Supplier existing = supplierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("供应商不存在: " + id));
        BeanUtils.copyProperties(supplierDTO, existing, "id", "supplierCode", "createdAt");
        existing.setUpdatedAt(LocalDateTime.now());
        Supplier updated = supplierRepository.save(existing);
        String text = updated.getSupplierName() + " " + updated.getContactPerson() + " " + updated.getAddress() + " " + updated.getRemark();
        vectorService.upsertSupplierVector(updated.getId(), text);
        return convertToDTO(updated);
    }

    @Override
    public void deleteSupplier(Long id) {
        if (!supplierRepository.existsById(id)) {
            throw new RuntimeException("供应商不存在: " + id);
        }
        supplierRepository.deleteById(id);
        ((VectorServiceImpl) vectorService).deleteSupplierVector(id);
    }

    private SupplierDTO convertToDTO(Supplier supplier) {
        SupplierDTO dto = new SupplierDTO();
        BeanUtils.copyProperties(supplier, dto);
        return dto;
    }

    private Supplier convertToEntity(SupplierDTO dto) {
        Supplier supplier = new Supplier();
        BeanUtils.copyProperties(dto, supplier);
        return supplier;
    }

    private String generateSupplierCode() {
        return "SUP" + System.currentTimeMillis();
    }
}
