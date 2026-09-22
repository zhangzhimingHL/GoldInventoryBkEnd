package com.gold.goldinventory.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.gold.goldinventory.dto.CreateTradeRequest;
import com.gold.goldinventory.entity.GoldTradeFlow;

import java.util.List;

public interface GoldTradeFlowService extends IService<GoldTradeFlow> {
    GoldTradeFlow createTrade(CreateTradeRequest request);

    List<GoldTradeFlow> listTrades();
}
