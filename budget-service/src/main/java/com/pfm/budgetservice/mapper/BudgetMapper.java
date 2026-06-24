package com.pfm.budgetservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pfm.budgetservice.entity.Budget;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BudgetMapper extends BaseMapper<Budget> {
}
