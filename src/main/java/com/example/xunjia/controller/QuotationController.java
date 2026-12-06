package com.example.xunjia.controller;

import com.example.xunjia.dto.QuotationDTO;
import com.example.xunjia.service.QuotationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quotations")
public class QuotationController {

    private final QuotationService quotationService;

    public QuotationController(QuotationService quotationService) {
        this.quotationService = quotationService;
    }

    @GetMapping
    public ResponseEntity<List<QuotationDTO>> getAllQuotations() {
        return ResponseEntity.ok(quotationService.getAllQuotations());
    }

    @GetMapping("/{id}")
    public ResponseEntity<QuotationDTO> getQuotationById(@PathVariable Long id) {
        return ResponseEntity.ok(quotationService.getQuotationById(id));
    }

    @PostMapping
    public ResponseEntity<QuotationDTO> createQuotation(@RequestBody QuotationDTO quotationDTO) {
        QuotationDTO created = quotationService.createQuotation(quotationDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<QuotationDTO> updateQuotation(@PathVariable Long id, @RequestBody QuotationDTO quotationDTO) {
        return ResponseEntity.ok(quotationService.updateQuotation(id, quotationDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteQuotation(@PathVariable Long id) {
        quotationService.deleteQuotation(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/inquiry/{inquiryId}")
    public ResponseEntity<List<QuotationDTO>> getQuotationsByInquiryId(@PathVariable Long inquiryId) {
        return ResponseEntity.ok(quotationService.getQuotationsByInquiryId(inquiryId));
    }

    @GetMapping("/supplier/{supplierId}")
    public ResponseEntity<List<QuotationDTO>> getQuotationsBySupplierId(@PathVariable Long supplierId) {
        return ResponseEntity.ok(quotationService.getQuotationsBySupplierId(supplierId));
    }
}
