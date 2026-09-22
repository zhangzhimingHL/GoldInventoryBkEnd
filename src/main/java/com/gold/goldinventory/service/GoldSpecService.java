package com.gold.goldinventory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gold.goldinventory.dto.CreateSpecRequest;
import com.gold.goldinventory.entity.GoldSpec;

public interface GoldSpecService extends IService<GoldSpec> {
    GoldSpec createSpec(CreateSpecRequest request);
}
