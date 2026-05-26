package com.ex02.service;

import com.ex02.dto.CreateAccountRequest;
import com.ex02.entity.User;
import com.ex02.entity.UserAccount;
import com.ex02.repository.UserAccountRepository;
import com.ex02.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AccountService {
    private final UserRepository userRepository;
    private final UserAccountRepository accountRepository;

    public AccountService(UserRepository userRepository,
                          UserAccountRepository accountRepository) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
    }

    public UserAccount createAccount(CreateAccountRequest request) {
        log.info("Tạo tài khoản thanh toán: userId={}, balance={}",
                request.getUserId(), request.getBalance());

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> {
                    log.warn("Không tìm thấy user khi tạo account: userId={}", request.getUserId());
                    return new RuntimeException("Không tìm thấy user");
                });

        UserAccount account = UserAccount.builder()
                .user(user)
                .balance(request.getBalance())
                .build();

        log.info("Tạo account thành công cho userId={}", user.getId());

        return accountRepository.save(account);
    }
}