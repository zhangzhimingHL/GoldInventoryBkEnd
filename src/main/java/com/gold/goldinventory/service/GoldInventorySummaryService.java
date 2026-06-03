package com.gold.goldinventory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gold.goldinventory.entity.GoldInventorySummary;

import java.util.List;

public interface GoldInventorySummaryService extends IService<GoldInventorySummary> {
    List<GoldInventorySummary> findAllInventoryWithSpec();
}