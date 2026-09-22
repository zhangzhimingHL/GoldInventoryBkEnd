package com.gold.goldinventory.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gold.goldinventory.entity.GoldTradeFlow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface GoldTradeFlowMapper extends BaseMapper<GoldTradeFlow> {
    @Select("SELECT t.*, s.product_name, c.customer_name " +
            "FROM gold_trade_flow t " +
            "LEFT JOIN gold_spec s ON s.spec_id = t.spec_id " +
            "LEFT JOIN gold_customer c ON c.customer_id = t.customer_id " +
            "ORDER BY t.business_time DESC, t.flow_id DESC")
    List<GoldTradeFlow> selectTradeList();
}
