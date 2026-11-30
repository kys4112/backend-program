package me.kys.springdeveloper;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

//얘가 시작점!!!
@EnableJpaAuditing
// 엔티티에 붙어있는 cctv가 감시를 하게끔 하는 어노테이션

@SpringBootApplication
public class SpringBootDeveloperApplication {
    public static void main(String[] args) {
        // 스프링 부트 실행
        SpringApplication.run(SpringBootDeveloperApplication.class, args);
    }
}
