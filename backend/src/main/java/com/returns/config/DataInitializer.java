package com.returns.config;

import com.returns.model.Order;
import com.returns.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDate;

@Slf4j
@Component
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Override
    public void run(String... args) throws Exception {
        if (orderRepository.count() == 0) {
            log.info("初始化测试数据...");
            
            Order order1 = new Order();
            order1.setOrderId("ORD-001");
            order1.setProductName("跑步鞋");
            order1.setProductSku("SHOE-001");
            order1.setPrice(new BigDecimal("599"));
            order1.setOrderDate(LocalDate.of(2026, 6, 20));
            order1.setDeliveryDate(LocalDate.of(2026, 6, 21));
            order1.setRefundPolicy("7天无理由退货");
            orderRepository.save(order1);
            
            Order order2 = new Order();
            order2.setOrderId("ORD-002");
            order2.setProductName("T恤");
            order2.setProductSku("SHIRT-001");
            order2.setPrice(new BigDecimal("199"));
            order2.setOrderDate(LocalDate.of(2026, 5, 15));
            order2.setDeliveryDate(LocalDate.of(2026, 5, 16));
            order2.setRefundPolicy("7天无理由退货");
            orderRepository.save(order2);
            
            Order order3 = new Order();
            order3.setOrderId("ORD-003");
            order3.setProductName("短裤");
            order3.setProductSku("SHORTS-001");
            order3.setPrice(new BigDecimal("299"));
            order3.setOrderDate(LocalDate.of(2026, 4, 10));
            order3.setDeliveryDate(LocalDate.of(2026, 4, 12));
            order3.setRefundPolicy("7天无理由退货");
            orderRepository.save(order3);
            
            log.info("✓ 测试数据初始化完成");
        }
    }
}