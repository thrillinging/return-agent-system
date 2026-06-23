package com.returns.repository;

import com.returns.model.ReturnRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ReturnRequestRepository extends JpaRepository<ReturnRequest, Long> {
    ReturnRequest findByReturnId(String returnId);
    List<ReturnRequest> findByOrderId(String orderId);
}