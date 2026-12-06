package com.example.xunjia.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InquiryDTO {
    private Long id;
    private String inquiryCode;
    private Long partId;
    private String partCode;
    private String partName;
    private Integer quantity;
    private String requirement;
    private BigDecimal targetPrice;
    private String status;
}
