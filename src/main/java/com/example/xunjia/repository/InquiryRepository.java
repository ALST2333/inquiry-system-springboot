package com.example.xunjia.repository;

import com.example.xunjia.entity.Inquiry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InquiryRepository extends JpaRepository<Inquiry, Long> {
    Optional<Inquiry> findByInquiryCode(String inquiryCode);
    List<Inquiry> findByStatus(String status);
    List<Inquiry> findByPartId(Long partId);
}
