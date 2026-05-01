package com.lightningwms.modules.order.service;

import java.util.Collection;

public interface OrderProgressService {

    void refreshOrders(Collection<Long> orderIds);

    void refreshOrdersByWave(Long waveId);
}
