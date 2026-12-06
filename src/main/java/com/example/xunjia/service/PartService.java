package com.example.xunjia.service;

import com.example.xunjia.dto.PartDTO;

import java.util.List;

public interface PartService {
    List<PartDTO> getAllParts();
    PartDTO getPartById(Long id);
    PartDTO createPart(PartDTO partDTO);
    PartDTO updatePart(Long id, PartDTO partDTO);
    void deletePart(Long id);
}
