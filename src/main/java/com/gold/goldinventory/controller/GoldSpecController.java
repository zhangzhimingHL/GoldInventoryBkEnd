package com.gold.goldinventory.controller;

import com.gold.goldinventory.dto.CreateSpecRequest;
import com.gold.goldinventory.entity.GoldSpec;
import com.gold.goldinventory.service.GoldSpecService;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/spec")
public class GoldSpecController {

    private final GoldSpecService goldSpecService;

    public GoldSpecController(GoldSpecService goldSpecService) {
        this.goldSpecService = goldSpecService;
    }

    // 查询所有产品
    @GetMapping("/list")
    public List<GoldSpec> list() {
        return goldSpecService.list();
    }

    // 新增产品
    @PostMapping("/add")
    public GoldSpec add(@Valid @RequestBody CreateSpecRequest request) {
        return goldSpecService.createSpec(request);
    }
}
