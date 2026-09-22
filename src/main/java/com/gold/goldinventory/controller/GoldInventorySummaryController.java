package com.gold.goldinventory.controller;

import com.gold.goldinventory.entity.GoldInventorySummary;
import com.gold.goldinventory.service.GoldInventorySummaryService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/inventory")
public class GoldInventorySummaryController {
    private final GoldInventorySummaryService inventoryService;

    public GoldInventorySummaryController(GoldInventorySummaryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // 查询所有库存（联表查询）
    @GetMapping("/list")
    public List<GoldInventorySummary> list(){
        return inventoryService.findAllInventoryWithSpec();
    }

}
