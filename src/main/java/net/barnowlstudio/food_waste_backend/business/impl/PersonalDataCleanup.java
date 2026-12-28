package net.barnowlstudio.food_waste_backend.business.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.barnowlstudio.food_waste_backend.persistence.EmailVerificationTokenRepository;
import net.barnowlstudio.food_waste_backend.persistence.PasswordResetTokenRepository;
import net.barnowlstudio.food_waste_backend.persistence.UserRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

/** Deletes email addresses that nobody confirmed. The privacy policy on the website mentions these 7 days. */
@Slf4j
@Service
@RequiredArgsConstructor
public class PersonalDataCleanup {
    // The longest link works for 1 day, so this is 7 days after the last email
    private static final Duration KEEP_AFTER_EXPIRY = Duration.ofDays(6);

    private final UserRepository userRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;

    @Scheduled(cron = "0 10 3 * * *", zone = "UTC")
    @Transactional
    public void deleteUnconfirmedData() {
        Instant cutoff = Instant.now().minus(KEEP_AFTER_EXPIRY);

        int accounts = userRepository.deleteUnfinishedWithoutLinkSince(cutoff);
        int links = emailVerificationTokenRepository.deleteExpiredBefore(cutoff)
                + passwordResetTokenRepository.deleteExpiredBefore(cutoff);
        log.info("Deleted {} sign-ups that were never confirmed and {} old links", accounts, links);
    }
}
