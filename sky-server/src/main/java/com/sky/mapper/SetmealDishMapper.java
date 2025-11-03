package com.sky.mapper;

import java.util.List;

public interface SetmealDishMapper {
    public Integer countByDishId(List<Long> dishIds);
}
