package com.yourcompany.automation.worker.test;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Test;

public class APITests {

    private static String baseUrl;
    private static String apiKey;

    @BeforeSuite(alwaysRun = true)
    public static void initBaseUrl() {
        String prop = System.getProperty("TARGET_API_URL");
        String env = System.getenv("TARGET_API_URL");

        baseUrl = (prop != null && !prop.isBlank()) ? prop : env;
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = "https://reqres.in/api";
        }
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }

        apiKey = System.getenv("REQRES_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            apiKey = System.getProperty("REQRES_API_KEY", "reqres-free-v1");
        }

        RestAssured.baseURI = baseUrl;

        System.out.println("Effective Base API URL  = " + baseUrl);
        System.out.println("Using API Key: " + apiKey);
    }

    // ------------------------------------------------------------
    // GET Tests (1–15)
    // ------------------------------------------------------------
    @Test(groups = {"api", "smoke"})
    public void testGetUsersPage1() { assertStatus("/users?page=1", 200); }

    @Test(groups = {"api", "smoke"})
    public void testGetUsersPage2() { assertStatus("/users?page=2", 200); }

    @Test(groups = {"api", "smoke"})
    public void testGetSingleUser() { assertStatus("/users/2", 200); }

    @Test(groups = {"api", "smoke"})
    public void testUserNotFound() { assertStatus("/users/23", 404); }

    @Test(groups = {"api", "smoke"})
    public void testListResources() { assertStatus("/unknown", 200); }

    @Test(groups = {"api", "smoke"})
    public void testGetSingleResource() { assertStatus("/unknown/2", 200); }

    @Test(groups = {"api", "smoke"})
    public void testResourceNotFound() { assertStatus("/unknown/23", 404); }

    @Test(groups = {"api", "smoke"})
    public void testGetWithDelay() { assertStatus("/users?delay=3", 200); }

    @Test(groups = {"api", "smoke"})
    public void testGetUserEmail() {
        Response res = RestAssured.get("/users/2");
        Assert.assertTrue(res.asString().contains("@reqres.in"));
    }

    @Test(groups = {"api", "smoke"})
    public void testGetUsersListCount() {
        Response res = RestAssured.get("/users?page=1");
        Assert.assertTrue(res.jsonPath().getList("data").size() > 0);
    }

    @Test(groups = {"api", "smoke"})
    public void testGetResourceColorField() {
        Response res = RestAssured.get("/unknown/2");
        Assert.assertTrue(res.asString().contains("color"));
    }

    @Test(groups = {"api", "smoke"})
    public void testGetResourceNameField() {
        Response res = RestAssured.get("/unknown/2");
        Assert.assertTrue(res.asString().contains("name"));
    }

    @Test(groups = {"api", "smoke"})
    public void testGetUsersWithHeader() {
        Response res = RestAssured
                .given().header("x-api-key", apiKey)
                .get("/users?page=2");
        Assert.assertEquals(res.getStatusCode(), 200);
    }

    @Test(groups = {"api", "smoke"})
    public void testGetInvalidEndpoint() { assertStatus("/invalid", 404); }

    @Test(groups = {"api", "smoke"})
    public void testGetEmptyPath() { assertStatus("", 200); }

    // ------------------------------------------------------------
    // POST Tests (16–30)
    // ------------------------------------------------------------
    @Test(groups = {"api", "smoke"})
    public void testCreateUserBasic() {
        postAndAssert("/users", "{ \"name\": \"John\", \"job\": \"leader\" }", 201);
    }

    @Test(groups = {"api", "smoke"})
    public void testCreateUserEmptyBody() {
        postAndAssert("/users", "{}", 201);
    }

    @Test(groups = {"api", "smoke"})
    public void testRegisterSuccessful() {
        postAndAssert("/register", "{ \"email\": \"eve.holt@reqres.in\", \"password\": \"pistol\" }", 200);
    }

    @Test(groups = {"api", "smoke"})
    public void testRegisterUnsuccessful() {
        postAndAssert("/register", "{ \"email\": \"sydney@fife\" }", 400);
    }

    @Test(groups = {"api", "smoke"})
    public void testLoginSuccessful() {
        postAndAssert("/login", "{ \"email\": \"eve.holt@reqres.in\", \"password\": \"cityslicka\" }", 200);
    }

    @Test(groups = {"api", "smoke"})
    public void testLoginUnsuccessful() {
        postAndAssert("/login", "{ \"email\": \"peter@klaven\" }", 400);
    }

    @Test(groups = {"api", "smoke"})
    public void testCreateUserWithJob() {
        postAndAssert("/users", "{ \"name\": \"Alice\", \"job\": \"tester\" }", 201);
    }

    @Test(groups = {"api", "smoke"})
    public void testCreateMultipleUsers() {
        for (int i = 0; i < 3; i++)
            postAndAssert("/users", "{ \"name\": \"User" + i + "\", \"job\": \"dev\" }", 201);
    }

    @Test(groups = {"api", "smoke"})
    public void testCreateUserSpecialChars() {
        postAndAssert("/users", "{ \"name\": \"<root>\", \"job\": \"admin\" }", 201);
    }

    @Test(groups = {"api", "smoke"})
    public void testCreateUserWithLongName() {
        postAndAssert("/users", "{ \"name\": \"" + "A".repeat(100) + "\", \"job\": \"dev\" }", 201);
    }

    @Test(groups = {"api", "smoke"})
    public void testCreateUserNoName() {
        postAndAssert("/users", "{ \"job\": \"leader\" }", 201);
    }

    @Test(groups = {"api", "smoke"})
    public void testPostWithoutHeaders() {
        Response res = RestAssured.given().body("{ \"name\": \"NoHeader\" }").post("/users");
        Assert.assertEquals(res.getStatusCode(), 201);
    }

    @Test(groups = {"api", "smoke"})
    public void testPostWithCustomHeader() {
        Response res = RestAssured
                .given().header("Custom-Header", "TestValue")
                .body("{ \"name\": \"Bob\", \"job\": \"QA\" }")
                .post("/users");
        Assert.assertEquals(res.getStatusCode(), 201);
    }

    @Test(groups = {"api", "smoke"})
    public void testCreateUserWithExtraFields() {
        postAndAssert("/users", "{ \"name\": \"Zack\", \"job\": \"engineer\", \"level\": 3 }", 201);
    }

    @Test(groups = {"api", "smoke"})
    public void testCreateUserUpperCaseField() {
        postAndAssert("/users", "{ \"Name\": \"JOHN\", \"Job\": \"LEAD\" }", 201);
    }

    // ------------------------------------------------------------
    // PUT Tests (31–40)
    // ------------------------------------------------------------
    @Test(groups = {"api", "smoke"})
    public void testUpdateUserBasic() {
        putAndAssert("/users/2", "{ \"name\": \"Neo\", \"job\": \"chosen\" }", 200);
    }

    @Test(groups = {"api", "smoke"})
    public void testUpdateJobOnly() {
        putAndAssert("/users/2", "{ \"job\": \"QA Lead\" }", 200);
    }

    @Test(groups = {"api", "smoke"})
    public void testUpdateWithEmptyBody() {
        putAndAssert("/users/2", "{}", 200);
    }

    @Test(groups = {"api", "smoke"})
    public void testUpdateInvalidUser() {
        putAndAssert("/users/999", "{ \"name\": \"Ghost\" }", 200);
    }

    @Test(groups = {"api", "smoke"})
    public void testUpdateWithExtraField() {
        putAndAssert("/users/2", "{ \"name\": \"Trinity\", \"role\": \"support\" }", 200);
    }

    @Test(groups = {"api", "smoke"})
    public void testUpdateCaseSensitiveFields() {
        putAndAssert("/users/2", "{ \"Name\": \"Morpheus\" }", 200);
    }

    @Test(groups = {"api", "smoke"})
    public void testUpdateWithLongName() {
        putAndAssert("/users/2", "{ \"name\": \"" + "X".repeat(200) + "\" }", 200);
    }

    @Test(groups = {"api", "smoke"})
    public void testPutWithoutHeaders() {
        Response res = RestAssured.given().body("{ \"job\": \"leader\" }").put("/users/2");
        Assert.assertEquals(res.getStatusCode(), 200);
    }

    @Test(groups = {"api", "smoke"})
    public void testPutInvalidJson() {
        Response res = RestAssured.given().body("{ invalid }").put("/users/2");
        Assert.assertTrue(res.getStatusCode() == 400 || res.getStatusCode() == 200);
    }

    @Test(groups = {"api", "smoke"})
    public void testPutMultipleUpdates() {
        for (int i = 1; i <= 3; i++)
            putAndAssert("/users/2", "{ \"job\": \"dev" + i + "\" }", 200);
    }

    // ------------------------------------------------------------
    // DELETE Tests (41–50)
    // ------------------------------------------------------------
    @Test(groups = {"api", "smoke"})
    public void testDeleteUser() { deleteAndAssert("/users/2", 204); }

    @Test(groups = {"api", "smoke"})
    public void testDeleteInvalidUser() { deleteAndAssert("/users/999", 204); }

    @Test(groups = {"api", "smoke"})
    public void testDeleteUserTwice() {
        deleteAndAssert("/users/2", 204);
        deleteAndAssert("/users/2", 204);
    }

    @Test(groups = {"api", "smoke"})
    public void testDeleteUserWithHeader() {
        Response res = RestAssured.given().header("x-api-key", apiKey).delete("/users/2");
        Assert.assertEquals(res.getStatusCode(), 204);
    }

    @Test(groups = {"api", "smoke"})
    public void testDeleteResource() { deleteAndAssert("/unknown/2", 204); }

    @Test(groups = {"api", "smoke"})
    public void testDeleteWithQuery() { deleteAndAssert("/users?id=2", 204); }

    @Test(groups = {"api", "smoke"})
    public void testDeleteMultiple() {
        for (int i = 1; i <= 3; i++)
            deleteAndAssert("/users/" + i, 204);
    }

    @Test(groups = {"api", "smoke"})
    public void testDeleteInvalidEndpoint() { deleteAndAssert("/deleteuser", 404); }

    @Test(groups = {"api", "smoke"})
    public void testDeleteRandomUser() {
        int random = (int) (Math.random() * 10 + 1);
        deleteAndAssert("/users/" + random, 204);
    }

    @Test(groups = {"api", "smoke"})
    public void testDeleteWithoutHeaders() {
        Response res = RestAssured.delete("/users/2");
        Assert.assertEquals(res.getStatusCode(), 204);
    }

    // ------------------------------------------------------------
    // Helper Methods
    // ------------------------------------------------------------
    private void assertStatus(String path, int expected) {
        Response res = RestAssured.given().baseUri(baseUrl).get(path);
        Assert.assertEquals(res.getStatusCode(), expected, "Unexpected GET status for " + path);
    }

    private void postAndAssert(String path, String payload, int expected) {
        Response res = RestAssured
                .given()
                .baseUri(baseUrl)
                .header("Content-Type", "application/json")
                .header("x-api-key", apiKey)
                .body(payload)
                .post(path);
        Assert.assertEquals(res.getStatusCode(), expected, "Unexpected POST status for " + path);
    }

    private void putAndAssert(String path, String payload, int expected) {
        Response res = RestAssured
                .given()
                .baseUri(baseUrl)
                .header("Content-Type", "application/json")
                .header("x-api-key", apiKey)
                .body(payload)
                .put(path);
        Assert.assertEquals(res.getStatusCode(), expected, "Unexpected PUT status for " + path);
    }

    private void deleteAndAssert(String path, int expected) {
        Response res = RestAssured
                .given()
                .baseUri(baseUrl)
                .header("x-api-key", apiKey)
                .delete(path);
        Assert.assertEquals(res.getStatusCode(), expected, "Unexpected DELETE status for " + path);
    }
}
