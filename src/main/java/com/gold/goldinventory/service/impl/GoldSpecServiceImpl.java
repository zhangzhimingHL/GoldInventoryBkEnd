package com.gold.goldinventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.gold.goldinventory.dto.CreateSpecRequest;
import com.gold.goldinventory.entity.GoldSpec;
import com.gold.goldinventory.exception.BusinessException;
import com.gold.goldinventory.mapper.GoldSpecMapper;
import com.gold.goldinventory.service.GoldSpecService;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;

@Service
public class GoldSpecServiceImpl extends ServiceImpl<GoldSpecMapper, GoldSpec> implements GoldSpecService {
    private final GoldSpecMapper specMapper;

    public GoldSpecServiceImpl(GoldSpecMapper specMapper) {
        this.specMapper = specMapper;
    }

    @Override
    public GoldSpec createSpec(CreateSpecRequest request) {
        long duplicates = specMapper.selectCount(Wrappers.<GoldSpec>lambdaQuery()
                .eq(GoldSpec::getProductName, request.getProductName().trim()));
        if (duplicates > 0) {
            throw new BusinessException(HttpStatus.CONFLICT, "产品名称已存在");
        }

        GoldSpec spec = new GoldSpec();
        spec.setProductName(request.getProductName().trim());
        spec.setProductType(request.getProductType().trim());
        spec.setPureGoldRate(request.getPureGoldRate());
        spec.setMarketPrice(request.getMarketPrice());
        if (specMapper.insert(spec) != 1) {
            throw new IllegalStateException("产品保存失败");
        }
        return spec;
    }
}
