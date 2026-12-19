package com.orderdomain.event;

import java.util.UUID;

public record OrderCancelledEvent(UUID orderId, UUID accountId) {}
