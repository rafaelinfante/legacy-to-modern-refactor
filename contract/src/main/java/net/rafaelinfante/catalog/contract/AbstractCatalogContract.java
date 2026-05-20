package net.rafaelinfante.catalog.contract;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;

/**
 * One suite, two implementations. Each app module subclasses this and points {@link #baseUri()}
 * at its own running server, so the exact same assertions run against the legacy and the modern
 * API. Anything asserted here is part of the public contract both must honour: status codes,
 * success payloads and state-machine semantics. The shape of <em>error</em> bodies is deliberately
 * not asserted — that is the one place the two are allowed to differ (hand-rolled JSON on the
 * legacy side, RFC 9457 on the modern side).
 */
public abstract class AbstractCatalogContract {

    private static final AtomicInteger SEQUENCE = new AtomicInteger();

    protected abstract String baseUri();

    private long categoryId;
    private long customerId;

    @BeforeEach
    void prepare() {
        RestAssured.baseURI = baseUri();
        RestAssured.basePath = "";
        categoryId = given().when().get("/api/categories")
                .then().statusCode(200)
                .extract().jsonPath().getLong("[0].id");
        customerId = given().when().get("/api/customers")
                .then().statusCode(200)
                .extract().jsonPath().getLong("[0].id");
    }

    @Test
    void catalogIsSeeded() {
        given().when().get("/api/categories")
                .then().statusCode(200)
                .body("name", hasItem("Books"))
                .body("name", hasItem("Electronics"));
        given().when().get("/api/customers")
                .then().statusCode(200)
                .body("size()", greaterThanOrEqualTo(2));
    }

    @Test
    void createsAndReadsBackAProduct() {
        String sku = uniqueSku();
        long id = createProduct(sku, "Mechanical Keyboard", 8990, 25);

        given().when().get("/api/products/{id}", id)
                .then().statusCode(200)
                .body("id", equalTo((int) id))
                .body("sku", equalTo(sku))
                .body("name", equalTo("Mechanical Keyboard"))
                .body("priceCents", equalTo(8990))
                .body("stockQuantity", equalTo(25))
                .body("active", equalTo(true))
                .body("categoryId", equalTo((int) categoryId))
                .body("categoryName", notNullValue())
                .body("createdAt", notNullValue());
    }

    @Test
    void updatesAProduct() {
        String sku = uniqueSku();
        long id = createProduct(sku, "Desk Lamp", 4500, 10);

        String update = """
                {"sku":"%s","name":"Desk Lamp (LED)","description":"dimmable",
                 "priceCents":5200,"stockQuantity":8,"active":true,"categoryId":%d}""".formatted(sku, categoryId);
        given().contentType(ContentType.JSON).body(update)
                .when().put("/api/products/{id}", id)
                .then().statusCode(200)
                .body("name", equalTo("Desk Lamp (LED)"))
                .body("priceCents", equalTo(5200))
                .body("stockQuantity", equalTo(8));

        given().when().get("/api/products/{id}", id)
                .then().statusCode(200)
                .body("name", equalTo("Desk Lamp (LED)"))
                .body("priceCents", equalTo(5200));
    }

    @Test
    void rejectsAnInvalidProduct() {
        String invalid = """
                {"sku":"","name":"","priceCents":-1,"stockQuantity":-5,"categoryId":%d}""".formatted(categoryId);
        given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/products")
                .then().statusCode(400);
    }

    @Test
    void returnsNotFoundForUnknownProduct() {
        given().when().get("/api/products/{id}", 99_999_999L)
                .then().statusCode(404);
    }

    @Test
    void filtersByNameWithPaging() {
        String token = "Tag" + SEQUENCE.incrementAndGet();
        createProduct(uniqueSku(), token + " Alpha", 1500, 5);
        createProduct(uniqueSku(), token + " Beta", 1700, 5);

        given().when().get("/api/products?q={q}&page=0&size=10", token)
                .then().statusCode(200)
                .body("page", equalTo(0))
                .body("size", equalTo(10))
                .body("totalElements", equalTo(2))
                .body("totalPages", equalTo(1))
                .body("content.size()", equalTo(2));
    }

    @Test
    void listsLowStockProducts() {
        String sku = uniqueSku();
        createProduct(sku, "Scarce Item", 999, 1);

        given().when().get("/api/products/low-stock?threshold=2")
                .then().statusCode(200)
                .body("sku", hasItem(sku));
    }

    @Test
    void placingAnOrderDecrementsStock() {
        String sku = uniqueSku();
        long productId = createProduct(sku, "Notebook", 1200, 10);

        given().contentType(ContentType.JSON).body(orderBody(sku, 4))
                .when().post("/api/orders")
                .then().statusCode(201)
                .body("status", equalTo("PENDING"))
                .body("customerId", equalTo((int) customerId))
                .body("totalCents", equalTo(4800))
                .body("items.size()", equalTo(1))
                .body("items[0].quantity", equalTo(4))
                .body("items[0].sku", equalTo(sku))
                .body("items[0].lineTotalCents", equalTo(4800));

        given().when().get("/api/products/{id}", productId)
                .then().statusCode(200)
                .body("stockQuantity", equalTo(6));
    }

    @Test
    void rejectsOrderBeyondStock() {
        String sku = uniqueSku();
        createProduct(sku, "Limited Edition", 9900, 1);

        given().contentType(ContentType.JSON).body(orderBody(sku, 5))
                .when().post("/api/orders")
                .then().statusCode(409);
    }

    @Test
    void movesOrderThroughItsLifecycle() {
        String sku = uniqueSku();
        createProduct(sku, "Headphones", 6500, 5);
        long orderId = placeOrder(sku, 2);

        given().when().post("/api/orders/{id}/pay", orderId)
                .then().statusCode(200).body("status", equalTo("PAID"));
        given().when().post("/api/orders/{id}/ship", orderId)
                .then().statusCode(200).body("status", equalTo("SHIPPED"));
    }

    @Test
    void rejectsIllegalTransition() {
        String sku = uniqueSku();
        createProduct(sku, "Webcam", 3500, 5);
        long orderId = placeOrder(sku, 1);

        given().when().post("/api/orders/{id}/ship", orderId)
                .then().statusCode(409);
    }

    @Test
    void cancellingAnOrderRestocks() {
        String sku = uniqueSku();
        long productId = createProduct(sku, "Tripod", 2200, 5);
        long orderId = placeOrder(sku, 2);

        given().when().post("/api/orders/{id}/cancel", orderId)
                .then().statusCode(200).body("status", equalTo("CANCELLED"));

        given().when().get("/api/products/{id}", productId)
                .then().statusCode(200).body("stockQuantity", equalTo(5));
    }

    @Test
    void reportsReflectPlacedOrders() {
        String sku = uniqueSku();
        long productId = createProduct(sku, "Reportable Gadget", 2500, 20);
        placeOrder(sku, 3);
        placeOrder(sku, 4);

        given().when().get("/api/reports/top-products?limit=100")
                .then().statusCode(200)
                .body("find { it.productId == %d }.totalQuantity".formatted(productId), equalTo(7))
                .body("find { it.productId == %d }.totalRevenueCents".formatted(productId), equalTo(17500));

        given().when().get("/api/reports/revenue-by-category")
                .then().statusCode(200)
                .body("find { it.categoryId == %d }.totalRevenueCents".formatted(categoryId),
                        greaterThanOrEqualTo(17500));
    }

    @Test
    void rejectsOrderForUnknownCustomer() {
        String sku = uniqueSku();
        createProduct(sku, "Cable", 500, 50);
        String body = """
                {"customerId":99999999,"lines":[{"sku":"%s","quantity":1}]}""".formatted(sku);
        given().contentType(ContentType.JSON).body(body)
                .when().post("/api/orders")
                .then().statusCode(404);
    }

    @Test
    void categoriesAreSortedByName() {
        given().when().get("/api/categories")
                .then().statusCode(200)
                .body("name", contains("Books", "Electronics", "Home & Kitchen"));
    }

    private long createProduct(String sku, String name, long priceCents, int stock) {
        String body = """
                {"sku":"%s","name":"%s","description":"contract fixture",
                 "priceCents":%d,"stockQuantity":%d,"active":true,"categoryId":%d}"""
                .formatted(sku, name, priceCents, stock, categoryId);
        return given().contentType(ContentType.JSON).body(body)
                .when().post("/api/products")
                .then().statusCode(201)
                .body("sku", equalTo(sku))
                .extract().jsonPath().getLong("id");
    }

    private long placeOrder(String sku, int quantity) {
        return given().contentType(ContentType.JSON).body(orderBody(sku, quantity))
                .when().post("/api/orders")
                .then().statusCode(201)
                .extract().jsonPath().getLong("id");
    }

    private String orderBody(String sku, int quantity) {
        return """
                {"customerId":%d,"lines":[{"sku":"%s","quantity":%d}]}"""
                .formatted(customerId, sku, quantity);
    }

    private static String uniqueSku() {
        return "CT-" + SEQUENCE.incrementAndGet();
    }
}
