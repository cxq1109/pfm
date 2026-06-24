package com.pfm.transactionservice.feign;

import com.pfm.pfmcommon.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(value = "account-service")
public interface AccountFeignClient {

    @GetMapping("/account/{id}")
    Result<Map<String, Object>> getAccount(@PathVariable("id") Long id);
}
