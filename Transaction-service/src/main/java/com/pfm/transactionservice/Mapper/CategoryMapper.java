package com.pfm.transactionservice.Mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pfm.transactionservice.Entity.Category;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}
