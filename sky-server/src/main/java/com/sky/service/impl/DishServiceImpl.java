package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class DishServiceImpl implements DishService {
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private DishFlavorMapper dishFlavorMapper;
    @Autowired
    private SetmealDishMapper setmealDishMapper;

    @Transactional  //0.开启事务（涉及到多个表的增删改操作，需要开启事务）
    public void addDish(DishDTO dto) {
        //1.构造菜品基本信息数据，将其存入dish表
        Dish dish = new Dish();
        //拷贝属性值
        BeanUtils.copyProperties(dto, dish);    //前端返回的属性值和dish表的字段对比，检查哪些字段需要补，这里没有需要补充
        //调用mapper保存方法
        dishMapper.insert(dish);
        log.info("新增菜品成功，dishId={}", dish.getId());

        //2.构造菜品口味数据，将其存入dish_flavor表
        List<DishFlavor> dishFlavorList = dto.getFlavors();    //前端返回的属性值和dish_flavor表的字段对比，检查哪些字段需要补，这里要补充dish_id字段
        // 2.1关联菜品id
        dishFlavorList.forEach(flavor -> {
            flavor.setDishId(dish.getId());
        });
        // 2.2调用mapper保存方法,批量插入口味列表数据
        dishFlavorMapper.insertBatch(dishFlavorList);
    }

    @Override
    public PageResult page(DishPageQueryDTO dto) {
        //1.设置分页参数
        PageHelper.startPage(dto.getPage(), dto.getPageSize());

        //2.调用mapper的列表查询方法，强转为Page
        Page<DishVO> page = dishMapper.list(dto);

        //3.封装PageResult对象并返回
        return new PageResult(page.getTotal(), page.getResult());
    }

    @Transactional  //0.开启事务（涉及到多个表的增删改操作，需要开启事务）
    public void delete(List<Long> ids) {
        //1.删除菜品前，需要判断菜品是否起售，如果起售，则不能删除
        ids.forEach(id -> {
            Dish dish = dishMapper.selectById(id);
            if (dish.getStatus() == StatusConstant.ENABLE) {
                throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
            }
        });
        //2.判断菜品是否被套餐关联，如果被套餐关联，则不能删除
        Integer count = setmealDishMapper.countByDishId(ids);
        if (count > 0) {
            throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
        }
        //3.删除菜品基本信息表，dish表
        dishMapper.deleteBatch(ids);
        //4.删除菜品口味信息表，dish_flavor表
        dishFlavorMapper.deleteBatch(ids);
    }

    @Override
    public DishVO getById(Long id) {
        DishVO dishVO = new DishVO();

        //1.根据菜品id查询菜品基本信息,封装到dishVO中
        Dish dish = dishMapper.selectById(id);
        BeanUtils.copyProperties(dish, dishVO);

        //2.根据菜品id查询菜品口味list,封装到dishVO中
        List<DishFlavor> flavors = dishFlavorMapper.selectByDishId(id);
        dishVO.setFlavors(flavors);

        //3.返回DishVO对象
        return dishVO;
    }

    @Transactional  //0.开启事务（涉及到多个表的增删改操作，需要开启事务）
    public void update(DishDTO dto) {
        Dish dish = new Dish();
        BeanUtils.copyProperties(dto, dish);

        //1.修改菜品的基本信息，dish表
        dishMapper.update(dish);

        //2.修改菜品的口味信息，dish_flavor表
        //由于修改口味涉及到增删改操作，把旧数据都删掉，再添加新数据
        dishFlavorMapper.deleteByDishId(dto.getId());

        List<DishFlavor> flavors = dto.getFlavors();
        if (flavors != null && flavors.size() > 0) {
            // 关联菜品id
            flavors.forEach(flavor -> {
                flavor.setDishId(dish.getId());
            });
            dishFlavorMapper.insertBatch(flavors);
        }

    }

    /**
     * 根据分类id查询菜品
     * @param categoryId
     * @return
     */
    public List<Dish> list(Long categoryId) {
        Dish dish = Dish.builder()
                .categoryId(categoryId)
                .status(StatusConstant.ENABLE)
                .build();
        return dishMapper.CategoryIdlist(dish);
    }
}
