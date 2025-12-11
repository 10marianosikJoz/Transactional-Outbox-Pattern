package com.marjoz;

import java.util.UUID;

record OrderCreatedEvent(UUID orderId, String productId, int quantity) {}