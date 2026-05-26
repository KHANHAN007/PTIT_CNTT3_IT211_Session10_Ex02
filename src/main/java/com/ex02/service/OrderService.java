package com.ex02.service;
import com.ex02.dto.CreateOrderRequest;
import com.ex02.entity.Order;
import com.ex02.entity.User;
import com.ex02.repository.OrderRepository;
import com.ex02.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class OrderService {

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public OrderService(UserRepository userRepository,
                        OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    public Order createOrder(CreateOrderRequest request) {
        log.info("Tạo order mới: userId={}, totalAmount={}",
                request.getUserId(), request.getTotalAmount());

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> {
                    log.warn("Không tìm thấy user khi tạo order: userId={}", request.getUserId());
                    return new RuntimeException("Không tìm thấy user");
                });

        Order order = Order.builder()
                .user(user)
                .totalAmount(request.getTotalAmount())
                .status("PENDING")
                .build();

        log.info("Tạo order thành công: userId={}, status=PENDING", user.getId());

        return orderRepository.save(order);
    }
}