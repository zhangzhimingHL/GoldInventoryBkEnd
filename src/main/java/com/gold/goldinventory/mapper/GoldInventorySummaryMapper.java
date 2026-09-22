package com.gold.goldinventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gold.goldinventory.entity.GoldInventorySummary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List; // 记得导入 List

@Mapper
public interface GoldInventorySummaryMapper extends BaseMapper<GoldInventorySummary> {

    // 【在这里加】
    List<GoldInventorySummary> selectInventoryWithSpec();

    @Select("SELECT * FROM gold_inventory_summary WHERE spec_id = #{specId} FOR UPDATE")
    GoldInventorySummary selectBySpecIdForUpdate(@Param("specId") Integer specId);

}
