package com.gold.goldinventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gold.goldinventory.entity.GoldCustomer;
import com.gold.goldinventory.mapper.GoldCustomerMapper;
import com.gold.goldinventory.service.GoldCustomerService;
import org.springframework.stereotype.Service;

@Service
public class GoldCustomerServiceImpl extends ServiceImpl<GoldCustomerMapper, GoldCustomer> implements GoldCustomerService {
}