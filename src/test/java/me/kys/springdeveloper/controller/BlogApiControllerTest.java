package me.kys.springdeveloper.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import me.kys.springdeveloper.dao.Article;
import me.kys.springdeveloper.dto.ArticleCreationRequest;
import me.kys.springdeveloper.dto.ArticleUpdateRequest;
import me.kys.springdeveloper.repository.BlogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// 백엔드 과제(CRUD 테스트 5개 작성)
@SpringBootTest
@AutoConfigureMockMvc
class BlogApiControllerTest {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper; // 객체 -> JSON 변환

    @Autowired
    BlogRepository blogRepository;

    @BeforeEach
    void setUp() {
        blogRepository.deleteAll(); // 테스트마다 DB 초기화 (테스트 간 독립성 보장)
    }

    // 테스트 1. 글 생성
    @DisplayName("addArticle: 블로그 글 추가에 성공한다.")
    @Test
    public void addArticle() throws Exception {
        // Given : 요청 URL, 저장할 데이터 준비 후 JSON으로 변환
        String url = "/api/articles";
        String title = "JUnit 테스트를 통한 블로그 글 생성";
        String content = "수업 종료 10분전, 이 테스트 성공 후 점심 식사한다!!!";
        ArticleCreationRequest req = new ArticleCreationRequest(title, content);
        String requestBody = objectMapper.writeValueAsString(req);

        // When : POST 요청
        ResultActions result = mockMvc.perform(post(url)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody));

        // Then : ① 상태 코드 ③ DB에 1건 저장, 제목·내용 일치
        result.andExpect(status().isCreated());

        List<Article> articles = blogRepository.findAll();
        assertThat(articles.size()).isEqualTo(1);
        Article article = articles.get(0);
        assertThat(article.getTitle()).isEqualTo(title);
        assertThat(article.getContent()).isEqualTo(content);
    }

    // 테스트 2. 글 조회
    @DisplayName("findArticle: 블로그 글 단건 조회에 성공한다.")
    @Test
    public void findArticle() throws Exception {
        // Given : 글 1건 미리 저장
        String url = "/api/articles/{id}";
        String title = "단건 조회 테스트";
        String content = "id로 글 하나 조회하기";
        Article saved = blogRepository.save(Article.builder().title(title).content(content).build());

        // When : 저장된 글의 id로 GET 요청
        ResultActions resultActions = mockMvc.perform(get(url, saved.getId()));

        // Then : ① 200 OK ② 응답 JSON의 title, content 일치
        resultActions.andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value(title))
                .andExpect(jsonPath("$.content").value(content));
    }

    // 테스트 3. 글 수정
    @DisplayName("updateArticle: 블로그 글 수정에 성공한다.")
    @Test
    public void updateArticle() throws Exception {
        // Given : 기존 글 1건 저장, 수정할 데이터를 JSON으로 준비
        String url = "/api/articles/{id}";
        Article saved = blogRepository.save(Article.builder().title("야자시간").content("4시까지").build());
        String newTitle = "home";
        String newContent = "집에 가고 싶다";
        ArticleUpdateRequest request = new ArticleUpdateRequest(newTitle, newContent);

        // When : PUT 요청
        ResultActions resultActions = mockMvc.perform(put(url, saved.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));

        // Then : ① 200 OK ③ DB에서 다시 조회한 글이 새 값으로 바뀌었는지
        resultActions.andExpect(status().isOk());

        Article article = blogRepository.findById(saved.getId()).orElseThrow();
        assertThat(article.getTitle()).isEqualTo(newTitle);
        assertThat(article.getContent()).isEqualTo(newContent);
    }

    // 테스트 4. 글 삭제
    @DisplayName("deleteArticle: 블로그 글 삭제에 성공한다.")
    @Test
    public void deleteArticle() throws Exception {
        // Given : 글 1건 저장
        String url = "/api/articles/{id}";
        Article saved = blogRepository.save(Article.builder().title("삭제할 글").content("곧 사라짐").build());

        // When : DELETE 요청
        ResultActions resultActions = mockMvc.perform(delete(url, saved.getId()));

        // Then : ① 200 OK ③ DB가 비어 있음
        resultActions.andExpect(status().isOk());

        List<Article> articles = blogRepository.findAll();
        assertThat(articles).isEmpty();
    }

    // 테스트 5. 글 목록 조회
    @DisplayName("findAllArticles: 블로그 글 목록 조회에 성공한다.")
    @Test
    public void findAllArticles() throws Exception {
        // Given : 글 2건 미리 저장
        String url = "/api/articles";
        String title1 = "11월 5일 두번째 시간";
        String content1 = "모든 블로그글 조회 테스트 코드 작성";
        String title2 = "두 번째 글";
        String content2 = "목록에 2개가 나와야 한다";
        blogRepository.save(Article.builder().title(title1).content(content1).build());
        blogRepository.save(Article.builder().title(title2).content(content2).build());

        // When : GET 요청
        ResultActions resultActions = mockMvc.perform(get(url).accept(MediaType.APPLICATION_JSON));

        // Then : ① 200 OK ② 배열 길이 2 ③ 각 글의 title, content 일치
        resultActions.andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value(title1))
                .andExpect(jsonPath("$[0].content").value(content1))
                .andExpect(jsonPath("$[1].title").value(title2))
                .andExpect(jsonPath("$[1].content").value(content2));
    }
}