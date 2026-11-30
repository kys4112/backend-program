package me.kys.springdeveloper.dto;

import lombok.Getter;
import me.kys.springdeveloper.dao.Article;


@Getter
// @Getter 안쓰면 articleList.html에 있는          <h5 class="card-title" th:text="${article.title}"></h5>
//                                                <p class="card-text" th:text="${article.content}"></p>
// 이 내부적인 getTitle, getContent가 작동이 안되서 오류가 난다.
public class ArticleViewResponse {
    private Long id;
    private String title;
    private String content;

    public ArticleViewResponse(Article article) {
        this.id = article.getId();
        this.title = article.getTitle();
        this.content = article.getContent();
    }
}
