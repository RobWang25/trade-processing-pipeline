package com.uchicago.termsheet.gateway;

import com.uchicago.termsheet.pricing.PricedTrade;
import org.apache.camel.ProducerTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CamelBookingGateway implements BookingSystemGateway {

    private static final Logger log = LoggerFactory.getLogger(CamelBookingGateway.class);

    private final ProducerTemplate template;
    private final String endpoint;

    public CamelBookingGateway(ProducerTemplate template, String endpoint) {
        this.template = template;
        this.endpoint = endpoint;
    }

    @Override
    public void send(PricedTrade trade) {
        log.info("gateway sending trade {} to {}", trade.getTrade().getTradeId(), endpoint);
        template.sendBody(endpoint, trade);
    }
}
