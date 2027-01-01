package dev.omatheusmesmo.katas.agiledt.catalog.infrastructure;

import dev.omatheusmesmo.katas.agiledt.legacy.internal.LegacyExcelRoyaltyAdapter;
import dev.omatheusmesmo.katas.agiledt.legacy.internal.LegacyMainframePrintAdapter;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
class CatalogResourceTest {

    @Inject
    LegacyMainframePrintAdapter printAdapter;

    @Inject
    LegacyExcelRoyaltyAdapter royaltyAdapter;

    @BeforeEach
    void clearLegacyRecorders() {
        printAdapter.clear();
        royaltyAdapter.clear();
    }

    @Test
    void createBookWithInvalidPayloadReturns400() {
        given()
                .contentType(ContentType.JSON)
                .body(Map.of("title", "   ", "authorName", "Author", "priceCents", 0, "betaEnabled", true))
                .when()
                .post("/api/catalog/books")
                .then()
                .statusCode(400);
    }

    @Test
    void registerRetrieveAndListPersistedBooks() {
        String bookId = given()
                .contentType(ContentType.JSON)
                .body(Map.of("title", "Kata Design", "authorName", "Matheus", "priceCents", 4500, "betaEnabled", true))
                .when()
                .post("/api/catalog/books")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("title", equalTo("Kata Design"))
                .body("authorName", equalTo("Matheus"))
                .body("priceCents", equalTo(4500))
                .body("betaEnabled", equalTo(true))
                .extract()
                .path("id");

        given()
                .when()
                .get("/api/catalog/books/{bookId}", bookId)
                .then()
                .statusCode(200)
                .body("id", equalTo(bookId))
                .body("title", equalTo("Kata Design"));

        given()
                .when()
                .get("/api/catalog/books")
                .then()
                .statusCode(200)
                .body("id", hasItem(bookId));
    }

    @Test
    void physicalOrderTriggersLegacyPrintAndRoyaltyAdapters() {
        String bookId = given()
                .contentType(ContentType.JSON)
                .body(Map.of("title", "Dead Trees Edition", "authorName", "Matheus", "priceCents", 6000, "betaEnabled", false))
                .when()
                .post("/api/catalog/books")
                .then()
                .statusCode(201)
                .extract()
                .path("id");

        given()
                .contentType(ContentType.JSON)
                .body(Map.of("customerId", "buyer-42", "format", "PHYSICAL"))
                .when()
                .post("/api/catalog/books/{bookId}/orders", bookId)
                .then()
                .statusCode(201)
                .body("bookId", equalTo(bookId))
                .body("format", equalTo("PHYSICAL"))
                .body("amountCents", equalTo(6000));

        assertTrue(printAdapter.recordedPayloads().contains("PRT|" + bookId + "|0001"));
        assertTrue(royaltyAdapter.recordedRows().contains(bookId + ",PHYSICAL,6000,900"));
    }
}
