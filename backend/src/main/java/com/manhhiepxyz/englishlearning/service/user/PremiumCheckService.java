package com.manhhiepxyz.englishlearning.service.user;

import com.manhhiepxyz.englishlearning.entity.user.User;
import com.manhhiepxyz.englishlearning.enums.AccountTier;
import com.manhhiepxyz.englishlearning.exception.PremiumRequiredException;
import com.manhhiepxyz.englishlearning.exception.ResourceNotFoundException;
import com.manhhiepxyz.englishlearning.repository.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class PremiumCheckService {

    private final UserRepository userRepository;

    @Transactional
    public boolean isPremium(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        syncPremiumIfExpired(user);
        return AccountTier.PREMIUM.equals(user.getAccountTier());
    }

    @Transactional
    public void requirePremium(Long userId) {
        if (!isPremium(userId)) {
            throw new PremiumRequiredException("Tinh nang nay chi danh cho tai khoan PREMIUM. Vui long nang cap de tiep tuc.");
        }
    }

    private void syncPremiumIfExpired(User user) {
        if (!AccountTier.PREMIUM.equals(user.getAccountTier())) {
            return;
        }

        LocalDateTime premiumExpireDate = user.getPremiumExpireDate();
        if (premiumExpireDate != null && LocalDateTime.now().isAfter(premiumExpireDate)) {
            user.setAccountTier(AccountTier.FREE);
            user.setPremiumExpireDate(null);
            userRepository.save(user);
            log.info("User {} premium expired, downgraded to FREE during premium check", user.getId());
        }
    }
}
