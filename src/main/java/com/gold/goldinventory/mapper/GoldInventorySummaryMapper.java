package com.gold.goldinventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gold.goldinventory.entity.GoldInventorySummary;
import org.apache.ibatis.annotations.Mapper;
import java.util.List; // 记得导入 List

@Mapper
public interface GoldInventorySummaryMapper extends BaseMapper<GoldInventorySummary> {

    // 【在这里加】
    List<GoldInventorySummary> selectInventoryWithSpec();

}