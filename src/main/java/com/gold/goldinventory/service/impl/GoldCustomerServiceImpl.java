package com.gold.goldinventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.gold.goldinventory.dto.CreateCustomerRequest;
import com.gold.goldinventory.entity.GoldCustomer;
import com.gold.goldinventory.exception.BusinessException;
import com.gold.goldinventory.mapper.GoldCustomerMapper;
import com.gold.goldinventory.service.GoldCustomerService;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;

@Service
public class GoldCustomerServiceImpl extends ServiceImpl<GoldCustomerMapper, GoldCustomer> implements GoldCustomerService {
    private final GoldCustomerMapper customerMapper;

    public GoldCustomerServiceImpl(GoldCustomerMapper customerMapper) {
        this.customerMapper = customerMapper;
    }

    @Override
    public GoldCustomer createCustomer(CreateCustomerRequest request) {
        long duplicates = customerMapper.selectCount(Wrappers.<GoldCustomer>lambdaQuery()
                .eq(GoldCustomer::getCustomerPhone, request.getCustomerPhone().trim()));
        if (duplicates > 0) {
            throw new BusinessException(HttpStatus.CONFLICT, "该手机号已存在客户记录");
        }

        GoldCustomer customer = new GoldCustomer();
        customer.setCustomerName(request.getCustomerName().trim());
        customer.setCustomerPhone(request.getCustomerPhone().trim());
        customer.setCustomerAddress(normalize(request.getCustomerAddress()));
        customer.setCustomerSource(normalize(request.getCustomerSource()));
        if (customerMapper.insert(customer) != 1) {
            throw new IllegalStateException("客户保存失败");
        }
        return customer;
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
