package com.gold.goldinventory.controller;

import com.gold.goldinventory.entity.GoldTradeFlow;
import com.gold.goldinventory.service.GoldTradeFlowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/trade")
public class GoldTradeFlowController {
    @Autowired
    private GoldTradeFlowService tradeService;

    @GetMapping("/list")
    public List<GoldTradeFlow> list(){
        return tradeService.list();
    }

    // 新增交易（进货/卖出/损耗）
    @PostMapping("/add")
    public String add(@RequestBody GoldTradeFlow trade){
        tradeService.save(trade);
        return "交易提交成功，库存&利润自动更新";
    }
    // 删除交易
    @PostMapping("/delete")
    public String delete(@RequestBody GoldTradeFlow trade){
        tradeService.removeById(trade);
        return "删除交易成功";
    }
}