package com.tech.project.talkmate_ai.repository;

import com.tech.project.talkmate_ai.entity.Subscription;
import com.tech.project.talkmate_ai.entity.User;
import com.tech.project.talkmate_ai.enums.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface SubscriptionRepository extends JpaRepository<Subscription,Long> {
    List<Subscription> user(User user);


    // Get the current active subscription
    Optional<Subscription> findByUserIdAndStatusIn(Long userId, Set<SubscriptionStatus> statusSet);

    boolean existsByStripeSubscriptionId(String subscriptionId);


    Optional<Subscription> findByStripeSubscriptionId(String gatewaySubscriptionId);
}
