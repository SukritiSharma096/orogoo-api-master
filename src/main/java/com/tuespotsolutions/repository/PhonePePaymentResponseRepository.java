package com.tuespotsolutions.repository;

import com.tuespotsolutions.entity.PhonePePaymentResponseEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PhonePePaymentResponseRepository extends JpaRepository<PhonePePaymentResponseEntity, Long> {
    Page<PhonePePaymentResponseEntity> findAll(Pageable pageable);
}
