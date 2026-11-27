package com.apisouq.backend.common.service;

import com.apisouq.backend.common.exception.ForbiddenException;
import com.apisouq.backend.common.exception.UnauthorizedException;
import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;
import com.apisouq.backend.features.buyer.repository.BuyerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserEntityRepository userRepository;
    private final BuyerRepository buyerRepository;

    public Integer getCurrentBuyerId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            throw new UnauthorizedException();
        }

        UserEntity user = userRepository.findByAuth0UserId(authentication.getName())
                .or(() -> userRepository.findByEmail(authentication.getName()))
                .orElseThrow(ForbiddenException::new);

        return buyerRepository.findById(user.getId())
                .map(buyer -> buyer.getUserId())
                .orElseThrow(ForbiddenException::new);
    }
}
