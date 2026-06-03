package com.gold.goldinventory.controller;

import com.gold.goldinventory.entity.GoldCustomer;
import com.gold.goldinventory.service.GoldCustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/customer")
public class GoldCustomerController {
    @Autowired
    private GoldCustomerService customerService;

    @GetMapping("/list")
    public List<GoldCustomer> list(){
        return customerService.list();
    }

    @PostMapping("/add")
    public String add(@RequestBody GoldCustomer customer){
        customerService.save(customer);
        return "新增成功";
    }
}