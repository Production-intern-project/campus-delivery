package com.campus.delivery.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.delivery.entity.Cafeteria;
import com.campus.delivery.mapper.CafeteriaMapper;
import com.campus.delivery.service.CafeteriaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 食堂服务实现
 */
@Service
@RequiredArgsConstructor
public class CafeteriaServiceImpl implements CafeteriaService {

    private final CafeteriaMapper cafeteriaMapper;

    @Override
    public List<Cafeteria> listAll() {
        return cafeteriaMapper.selectList(
                new LambdaQueryWrapper<Cafeteria>().orderByAsc(Cafeteria::getId)
        );
    }

    @Override
    public Cafeteria getById(Long id) {
        return cafeteriaMapper.selectById(id);
    }
}
