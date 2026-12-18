package com.igreja.financeiro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan("com.igreja.financeiro.adapter.out.persistence.entity")
@EnableJpaRepositories("com.igreja.financeiro.adapter.out.persistence.repository")
public class IgrejaFinanceiroApplication {

    public static void main(String[] args) {
        SpringApplication.run(IgrejaFinanceiroApplication.class, args);
    }
}
