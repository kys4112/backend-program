package me.kys.springdeveloper.controller;

import lombok.RequiredArgsConstructor;
import me.kys.springdeveloper.dao.Article;
import me.kys.springdeveloper.service.BlogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
// private 중에 final이 붙은 필드만 받는 생성자를 자동으로 생성
public class BlogViewController {
    private final BlogService blogService;
//    public BlogViewController(BlogService blogService) {
//        this.blogService = blogService;
//    }
//    @RequiredArgsConstructor 이 이걸 자동으로 생성해줌
    @GetMapping("/articles")
    public String getArticles(Model model) {
        List<Article> articles = blogService.findAll();
        model.addAttribute("articles", articles);
        return "articleList";
    }
}
