package com.gold.goldinventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gold.goldinventory.entity.GoldInventorySummary;
import com.gold.goldinventory.mapper.GoldInventorySummaryMapper;
import com.gold.goldinventory.service.GoldInventorySummaryService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;

@Service
public class GoldInventorySummaryServiceImpl extends ServiceImpl<GoldInventorySummaryMapper, GoldInventorySummary> implements GoldInventorySummaryService {

    // 注入 mapper
    @Resource
    private GoldInventorySummaryMapper goldInventorySummaryMapper;

    // 实现刚才的接口方法
    @Override
    public List<GoldInventorySummary> findAllInventoryWithSpec() {
        // 直接调用你 mapper 里写好的方法
        return goldInventorySummaryMapper.selectInventoryWithSpec();
    }
}