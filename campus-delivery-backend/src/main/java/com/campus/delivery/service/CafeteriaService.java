package com.campus.delivery.service;

import com.campus.delivery.entity.Cafeteria;

import java.util.List;

/**
 * 食堂服务
 */
public interface CafeteriaService {

    List<Cafeteria> listAll();

    Cafeteria getById(Long id);
}
