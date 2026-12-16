package com.apisouq.backend.common.service;

import com.apisouq.backend.common.exception.ForbiddenException;
import com.apisouq.backend.common.exception.UnauthorizedException;
import com.apisouq.backend.features.auth.entity.AdminEntity;
import com.apisouq.backend.features.auth.entity.UserEntity;
import com.apisouq.backend.features.auth.repository.AdminRepository;
import com.apisouq.backend.features.auth.repository.UserEntityRepository;
import com.apisouq.backend.features.buyer.entity.BuyerEntity;
import com.apisouq.backend.features.buyer.repository.BuyerRepository;
import com.apisouq.backend.features.seller.entity.SellerEntity;
import com.apisouq.backend.features.seller.repository.SellerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserEntityRepository userRepository;
    private final BuyerRepository buyerRepository;
    private final SellerRepository sellerRepository;
    private final AdminRepository adminRepository;

    public UserEntity getCurrentUser() {
        System.out.println("here2");

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            throw new UnauthorizedException();
        }

        return userRepository.findByAuth0UserId(authentication.getName())
                .or(() -> userRepository.findByEmail(authentication.getName()))
                .orElseThrow(() -> new AccessDeniedException("Authenticated user was not found."));
    }

    public Integer getCurrentUserId() {
        return getCurrentUser().getId();
    }

    public Integer getCurrentBuyerId() {
        return buyerRepository.findById(getCurrentUserId())
                .map(BuyerEntity::getUserId)
                .orElseThrow(ForbiddenException::new);
    }

    public Integer getCurrentSellerId() {
        return sellerRepository.findById(getCurrentUserId())
                .map(SellerEntity::getUserId)
                .orElseThrow(() -> new AccessDeniedException("Seller profile was not found."));
    }

    public SellerEntity getCurrentSeller(){
        //.map(s->s.get)
        //map(sellerEn::getUser)
        System.out.println("here");
        return  sellerRepository.
                findById(this.getCurrentUserId())
                .orElseThrow(()->new RuntimeException("not found seller"));

    }


    public Integer getCurrentAdminId() {
        return adminRepository.findById(getCurrentUserId())
                .map(AdminEntity::getUserId)
                .orElseThrow(() -> new AccessDeniedException("Admin profile was not found."));
    }
}
