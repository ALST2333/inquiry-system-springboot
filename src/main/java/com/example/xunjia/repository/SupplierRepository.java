package com.example.xunjia.repository;

import com.example.xunjia.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Long> {
    Optional<Supplier> findBySupplierCode(String supplierCode);
    List<Supplier> findByStatus(Integer status);
    List<Supplier> findBySupplierNameContaining(String supplierName);
}
