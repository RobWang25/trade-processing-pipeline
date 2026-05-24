package com.uchicago.termsheet.gateway;

import com.uchicago.termsheet.pricing.PricedTrade;

/**
 * Messaging Gateway. The booking subsystem calls plain Java methods on this
 * interface; the implementation handles the Camel/JMS plumbing. Subsystems
 * that depend only on this interface remain unaware of the messaging layer.
 */
public interface BookingSystemGateway {
    void send(PricedTrade trade);
}
