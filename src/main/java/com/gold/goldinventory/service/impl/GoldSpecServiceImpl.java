package com.gold.goldinventory.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gold.goldinventory.entity.GoldSpec;
import com.gold.goldinventory.mapper.GoldSpecMapper;
import com.gold.goldinventory.service.GoldSpecService;
import org.springframework.stereotype.Service;

@Service
public class GoldSpecServiceImpl extends ServiceImpl<GoldSpecMapper, GoldSpec> implements GoldSpecService {
}