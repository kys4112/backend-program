package me.kys.springdeveloper.controller;

import lombok.RequiredArgsConstructor;
import me.kys.springdeveloper.dao.Article;
import me.kys.springdeveloper.dto.ArticleResponse;
import me.kys.springdeveloper.dto.ArticleViewResponse;
import me.kys.springdeveloper.service.BlogService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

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
        List<ArticleViewResponse> result = articles.stream().map(ArticleViewResponse::new).toList();
        model.addAttribute("articles", result);
        return "articleList";
    }
//    블로그 글 상세보기 처리하는 로직 만들기
    @GetMapping("/articles/{id}")
    public String getArticle(@PathVariable Long id, Model model) {
        // id에 해당 블로그 글 가져오기.
        Article article = blogService.getById(id);
        model.addAttribute("article", new ArticleViewResponse(article));
        return "articleView";
        // resources밑에 templates밑에 articleView.html을 가리킴
    }

    @GetMapping("new-article")
    public String newArticle(@RequestParam(required = false) Long id, Model model) {
        if (id == null) { // 새로운 블로그 글 등록 페이지 요청
            model.addAttribute("article", new ArticleViewResponse());
        } else { // 기존 글 변경하기 위한 페이지 요청
            Article article = blogService.getById(id);
            model.addAttribute("article", new ArticleViewResponse(article));
        }
        return "newArticle";
    }

}
