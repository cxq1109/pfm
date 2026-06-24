package com.pfm.aiservice.feign;

import com.pfm.pfmcommon.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "Transaction-service")
public interface TransactionFeignClient {

    // 呼叫你刚刚写好的月度统计接口！
    @GetMapping("/transaction/monthStats")
    Result<Object> getMonthStats(
            @RequestParam("userId") Long userId,
            @RequestParam("month") String month,
            @RequestParam(value = "categoryId", required = false) Integer categoryId,
            @RequestParam(value = "pageNo", defaultValue = "1") int pageNo,
            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize);
}
