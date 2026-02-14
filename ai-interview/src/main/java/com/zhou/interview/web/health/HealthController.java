package com.zhou.interview.web.health;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author :suyuzhou
 * @date :20250717
 * @description 健康检查
 */
@RestController
public class HealthController {


    @GetMapping("health")
    public String health() {
        return "ok";
    }


}
