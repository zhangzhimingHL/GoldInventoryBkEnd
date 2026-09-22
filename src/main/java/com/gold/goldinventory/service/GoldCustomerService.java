package com.gold.goldinventory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gold.goldinventory.dto.CreateCustomerRequest;
import com.gold.goldinventory.entity.GoldCustomer;

public interface GoldCustomerService extends IService<GoldCustomer> {
    GoldCustomer createCustomer(CreateCustomerRequest request);
}
