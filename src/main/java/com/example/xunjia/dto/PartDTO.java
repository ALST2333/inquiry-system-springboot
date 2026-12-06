package com.example.xunjia.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PartDTO {
    private Long id;
    private String partCode;
    private String partName;
    private String material;
    private String specification;
    private String unit;
    private String description;
}
