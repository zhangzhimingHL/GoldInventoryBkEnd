package com.gold.goldinventory.controller;

import com.gold.goldinventory.entity.GoldSpec;
import com.gold.goldinventory.service.GoldSpecService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/spec")
public class GoldSpecController {

    @Autowired
    private GoldSpecService goldSpecService;

    // 查询所有产品
    @GetMapping("/list")
    public List<GoldSpec> list() {
        return goldSpecService.list();
    }

    // 新增产品
    @PostMapping("/add")
    public String add(@RequestBody GoldSpec goldSpec) {
        goldSpecService.save(goldSpec);
        return "新增成功";
    }
    @DeleteMapping("/delete/{specId}") // 加回 {specId}
    public String delete(@PathVariable Integer specId) { // 用 @PathVariable
        goldSpecService.removeById(specId);
        return "删除成功";
    }
}