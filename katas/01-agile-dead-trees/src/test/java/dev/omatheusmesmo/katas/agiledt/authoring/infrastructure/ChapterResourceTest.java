package dev.omatheusmesmo.katas.agiledt.authoring.infrastructure;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class ChapterResourceTest {

    @Test
    void createAndRetrieveChapter() {
        String bookId = UUID.randomUUID().toString();

        String chapterId = given()
                .contentType(ContentType.JSON)
                .body(Map.of("chapterNumber", 1, "title", "Domain Modeling", "content", "Initial draft"))
                .when()
                .post("/api/books/{bookId}/chapters", bookId)
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("bookId", equalTo(bookId))
                .body("status", equalTo("DRAFT"))
                .body("versionNumber", equalTo(1))
                .extract()
                .path("id");

        given()
                .when()
                .get("/api/books/{bookId}/chapters/{chapterId}", bookId, chapterId)
                .then()
                .statusCode(200)
                .body("id", equalTo(chapterId))
                .body("title", equalTo("Domain Modeling"))
                .body("content", equalTo("Initial draft"))
                .body("status", equalTo("DRAFT"));
    }

    @Test
    void createDraftWithInvalidPayloadReturns400() {
        String bookId = UUID.randomUUID().toString();

        given()
                .contentType(ContentType.JSON)
                .body(Map.of("chapterNumber", 0, "title", "   ", "content", ""))
                .when()
                .post("/api/books/{bookId}/chapters", bookId)
                .then()
                .statusCode(400);
    }

    @Test
    void getUnknownChapterReturns404() {
        given()
                .when()
                .get("/api/books/{bookId}/chapters/{chapterId}", UUID.randomUUID(), UUID.randomUUID())
                .then()
                .statusCode(404);
    }

    @Test
    void publishBetaFromDraftReturns409Conflict() {
        String bookId = UUID.randomUUID().toString();
        String chapterId = createDraft(bookId, 1, "Shortcuts", "Cannot skip review");

        given()
                .when()
                .post("/api/books/{bookId}/chapters/{chapterId}/publish-beta", bookId, chapterId)
                .then()
                .statusCode(409);
    }

    @Test
    void fullWorkflowToBetaPublishReturnsSnapshot() {
        String bookId = UUID.randomUUID().toString();
        String chapterId = createDraft(bookId, 1, "Fitness Functions", "ArchUnit protects boundaries");

        given()
                .when()
                .post("/api/books/{bookId}/chapters/{chapterId}/submit-tech-review", bookId, chapterId)
                .then()
                .statusCode(200)
                .body("status", equalTo("IN_TECH_REVIEW"));

        given()
                .when()
                .post("/api/books/{bookId}/chapters/{chapterId}/approve-tech-review", bookId, chapterId)
                .then()
                .statusCode(200)
                .body("status", equalTo("IN_COPY_EDIT"));

        given()
                .when()
                .post("/api/books/{bookId}/chapters/{chapterId}/publish-beta", bookId, chapterId)
                .then()
                .statusCode(200)
                .body("status", equalTo("PUBLISHED_BETA"))
                .body("publishedSnapshots", hasSize(1))
                .body("publishedSnapshots[0].status", equalTo("PUBLISHED_BETA"))
                .body("publishedSnapshots[0].versionNumber", equalTo(1));
    }

    private String createDraft(String bookId, int chapterNumber, String title, String content) {
        return given()
                .contentType(ContentType.JSON)
                .body(Map.of("chapterNumber", chapterNumber, "title", title, "content", content))
                .when()
                .post("/api/books/{bookId}/chapters", bookId)
                .then()
                .statusCode(201)
                .extract()
                .path("id");
    }
}
