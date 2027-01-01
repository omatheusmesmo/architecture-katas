package dev.omatheusmesmo.katas.agiledt.beta.application;

import java.util.List;
import java.util.UUID;

public interface BetaSubscriptionPort {

    void subscribe(UUID bookId, String customerId);

    List<String> findSubscribers(UUID bookId);
}
