package com.carservice.repository;

import com.carservice.enums.ServiceStatus;
import com.carservice.model.ServiceRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceRequestRepository extends JpaRepository<ServiceRequest, Long> {

    List<ServiceRequest> findByCustomerId(Long customerId);

    List<ServiceRequest> findAllByOrderByCreatedAtDesc();

    long countByStatus(ServiceStatus status);

    @Query("SELECT COUNT(sr) FROM ServiceRequest sr WHERE sr.serviceType = :serviceType")
    long countByServiceType(com.carservice.enums.ServiceType serviceType);
}
