package com.test.mini.order.repository;

import com.test.mini.order.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderRepository extends JpaRepository<Order,String> {

    @Query("SELECT DISTINCT p FROM Order p JOIN FETCH p.orderItems")
    Page<Order> findByPagination(Pageable pageable);
}
