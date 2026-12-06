package com.example.xunjia.controller;

import com.example.xunjia.dto.PartDTO;
import com.example.xunjia.dto.SupplierDTO;
import com.example.xunjia.service.PartService;
import com.example.xunjia.service.SupplierService;
import com.example.xunjia.service.VectorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final VectorService vectorService;
    private final SupplierService supplierService;
    private final PartService partService;

    public SearchController(VectorService vectorService,
                           SupplierService supplierService,
                           PartService partService) {
        this.vectorService = vectorService;
        this.supplierService = supplierService;
        this.partService = partService;
    }

    @GetMapping("/suppliers")
    public ResponseEntity<List<SupplierDTO>> searchSuppliers(@RequestParam String query,
                                                             @RequestParam(defaultValue = "10") int limit) {
        List<Map<String, Object>> results = vectorService.searchSuppliers(query, limit);
        List<SupplierDTO> suppliers = new ArrayList<>();

        for (Map<String, Object> result : results) {
            Long id = ((Number) result.get("id")).longValue();
            try {
                SupplierDTO supplier = supplierService.getSupplierById(id);
                suppliers.add(supplier);
            } catch (Exception e) {
                continue;
            }
        }

        return ResponseEntity.ok(suppliers);
    }

    @GetMapping("/parts")
    public ResponseEntity<List<PartDTO>> searchParts(@RequestParam String query,
                                                     @RequestParam(defaultValue = "10") int limit) {
        List<Map<String, Object>> results = vectorService.searchParts(query, limit);
        List<PartDTO> parts = new ArrayList<>();

        for (Map<String, Object> result : results) {
            Long id = ((Number) result.get("id")).longValue();
            try {
                PartDTO part = partService.getPartById(id);
                parts.add(part);
            } catch (Exception e) {
                continue;
            }
        }

        return ResponseEntity.ok(parts);
    }
}
