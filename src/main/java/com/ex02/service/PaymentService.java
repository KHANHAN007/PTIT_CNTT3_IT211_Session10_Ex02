package com.ex02.service;

import com.ex02.dto.PaymentRequest;
import com.ex02.entity.Order;
import com.ex02.entity.UserAccount;
import com.ex02.repository.OrderRepository;
import com.ex02.repository.UserAccountRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class PaymentService {
    private final OrderRepository orderRepository;
    private final UserAccountRepository accountRepository;

    public PaymentService(OrderRepository orderRepository,
                          UserAccountRepository accountRepository) {
        this.orderRepository = orderRepository;
        this.accountRepository = accountRepository;
    }

    @Transactional
    public Order pay(PaymentRequest request) {
        try {
            log.info("Bắt đầu thanh toán: orderId={}, userId={}, amount={}",
                    request.getOrderId(), request.getUserId(), request.getAmount());

            if (request.getAmount() == 9999) {
                throw new RuntimeException("Đứt kết nối DB");
            }

            Order order = orderRepository.findById(request.getOrderId())
                    .orElseThrow(() -> {
                        log.warn("Không tìm thấy order: orderId={}", request.getOrderId());
                        return new RuntimeException("Không tìm thấy đơn hàng");
                    });

            if (!order.getUser().getId().equals(request.getUserId())) {
                log.warn("User thanh toán order không thuộc sở hữu: orderId={}, requestUserId={}, ownerUserId={}",
                        order.getId(), request.getUserId(), order.getUser().getId());
                throw new RuntimeException("Bạn không có quyền thanh toán đơn hàng này");
            }

            if ("PAID".equals(order.getStatus())) {
                log.warn("Order đã được thanh toán trước đó: orderId={}", order.getId());
                throw new RuntimeException("Đơn hàng đã được thanh toán");
            }

            UserAccount account = accountRepository.findByUserId(request.getUserId())
                    .orElseThrow(() -> {
                        log.warn("Không tìm thấy tài khoản thanh toán: userId={}", request.getUserId());
                        return new RuntimeException("Không tìm thấy tài khoản thanh toán");
                    });

            if (account.getBalance() < request.getAmount()) {
                log.warn("Số dư không đủ: userId={}, balance={}, amount={}",
                        request.getUserId(), account.getBalance(), request.getAmount());
                throw new RuntimeException("Số dư không đủ");
            }

            account.setBalance(account.getBalance() - request.getAmount());
            order.setStatus("PAID");

            accountRepository.save(account);
            Order paidOrder = orderRepository.save(order);

            log.info("Thanh toán thành công: orderId={}, userId={}, amount={}, newBalance={}",
                    order.getId(), request.getUserId(), request.getAmount(), account.getBalance());

            return paidOrder;

        } catch (RuntimeException e) {
            if ("Đứt kết nối DB".equals(e.getMessage())) {
                log.error("Lỗi hệ thống khi thanh toán: orderId={}, userId={}",
                        request.getOrderId(), request.getUserId(), e);
            } else {
                log.warn("Thanh toán thất bại do lỗi nghiệp vụ: orderId={}, userId={}, reason={}",
                        request.getOrderId(), request.getUserId(), e.getMessage());
            }

            throw e;
        }
    }
}