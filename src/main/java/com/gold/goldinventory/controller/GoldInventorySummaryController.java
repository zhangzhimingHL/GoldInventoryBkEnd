package com.gold.goldinventory.controller;

import com.gold.goldinventory.entity.GoldInventorySummary;
import com.gold.goldinventory.service.GoldInventorySummaryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j

@RestController
@RequestMapping("/inventory")
public class GoldInventorySummaryController {
    @Autowired
    private GoldInventorySummaryService inventoryService;

    // 查询所有库存（联表查询）
    @GetMapping("/list")
    public List<GoldInventorySummary> list(){
        return inventoryService.findAllInventoryWithSpec();
    }

    // 删除库存
    @PostMapping("/delete")
    public String delete(@RequestBody GoldInventorySummary inventory) {
        inventoryService.removeById(inventory.getSummaryId());
        return "删除成功";
    }

    // 更新库存（totalPieces 和 totalWeight）
    @PostMapping("/update")
    public String update(@RequestBody GoldInventorySummary inventory) {
        GoldInventorySummary target = new GoldInventorySummary();
        target.setSummaryId(inventory.getSummaryId());
        target.setTotalPieces(inventory.getTotalPieces());
        target.setTotalWeight(inventory.getTotalWeight());
        inventoryService.updateById(target);
        return "更新成功";
    }

    // 新增库存（如果 specId 已存在则累加）
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody GoldInventorySummary inventory) {
        inventory.setLastTradeTime(LocalDateTime.now());
        inventory.setUpdateTime(LocalDateTime.now());

        // 根据 specId 查找是否已存在
        Integer specId = inventory.getSpecId();
        log.info("新增库存, specId={}, totalPieces={}, totalWeight={}", specId, inventory.getTotalPieces(), inventory.getTotalWeight());
        GoldInventorySummary existing = inventoryService.lambdaQuery()
                .eq(GoldInventorySummary::getSpecId, specId)
                .one();
        log.info("查询结果: {}", existing);

        Map<String, Object> result = new HashMap<>();
        if (existing != null) {
            existing.setTotalPieces(existing.getTotalPieces() + inventory.getTotalPieces());
            existing.setTotalWeight(existing.getTotalWeight().add(inventory.getTotalWeight()));
            existing.setLastTradeTime(inventory.getLastTradeTime());
            existing.setUpdateTime(inventory.getUpdateTime());
            inventoryService.updateById(existing);

            result.put("code", 1);
            result.put("msg", "该规格已存在库存，已累加");
            result.put("existing", existing);
            return result;
        }

        inventoryService.save(inventory);

        result.put("code", 0);
        result.put("msg", "新增成功");
        return result;
    }
}