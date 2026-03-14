package com.assembly;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 汽车组装车间生产管理系统 - 启动类
 * @author 毕业设计项目组
 * @version 1.0.0
 */
@SpringBootApplication
@MapperScan("com.assembly.mapper")
@EnableScheduling
public class CarAssemblyApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(CarAssemblyApplication.class, args);
        System.out.println("========================================");
        System.out.println("  汽车组装车间生产管理系统启动成功!");
        System.out.println("  访问地址: http://localhost:8080/api");
        System.out.println("  API文档: http://localhost:8080/api/swagger-ui.html");
        System.out.println("========================================");
    }
}
