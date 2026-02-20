package com.webproj.projekatsb.repository;

import com.webproj.projekatsb.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import com.webproj.projekatsb.model.User;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUser(User user);

}
