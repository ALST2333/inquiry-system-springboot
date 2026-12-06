package com.example.xunjia.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuotationDTO {
    private Long id;
    private String quotationCode;
    private Long inquiryId;
    private String inquiryCode;
    private Long supplierId;
    private String supplierCode;
    private String supplierName;
    private BigDecimal unitPrice;
    private BigDecimal totalPrice;
    private String remark;
    private String status;
}
