package com.gold.goldinventory.controller;

import com.gold.goldinventory.dto.CreateTradeRequest;
import com.gold.goldinventory.entity.GoldTradeFlow;
import com.gold.goldinventory.service.GoldTradeFlowService;
import javax.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/trade")
public class GoldTradeFlowController {
    private final GoldTradeFlowService tradeService;

    public GoldTradeFlowController(GoldTradeFlowService tradeService) {
        this.tradeService = tradeService;
    }

    @GetMapping("/list")
    public List<GoldTradeFlow> list(){
        return tradeService.listTrades();
    }

    // 新增交易（进货/卖出/损耗）
    @PostMapping("/add")
    public GoldTradeFlow add(@Valid @RequestBody CreateTradeRequest request){
        return tradeService.createTrade(request);
    }
}
