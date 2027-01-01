package dev.omatheusmesmo.katas.agiledt.beta.application;

import dev.omatheusmesmo.katas.agiledt.beta.domain.BetaDelivery;

import java.util.List;

public interface BetaDeliveryRepository {

    boolean recordDeliveryIfAbsent(BetaDelivery delivery);

    List<BetaDelivery> findBySubscriber(String subscriberId);
}
