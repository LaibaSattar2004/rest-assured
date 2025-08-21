package tests;
import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;
import base.BaseTest;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import pojos.RegisterRequest;
import pojos.UpdateUserRequest;
import pojos.UpdateUserNameRequest;
import utils.ApiConstants;
import utils.ConfigReader;
import utils.CsvDataProvider;

public class TestExample extends BaseTest {

    public static int employeeId = 0;

    @Test(dataProvider = "csvUserIdProvider", dataProviderClass = CsvDataProvider.class)
    public void getAndMaybeDeleteUserById(int userId) {
        getTest().info("Fetching user with ID: " + userId);

        baseURI = ConfigReader.get(ApiConstants.BASE_URL_KEY);

        Response response = given()
                .header("x-api-key", ConfigReader.get(ApiConstants.API_KEY))
                .when()
                .get(ApiConstants.USERS + "/" + userId);

        getTest().info("Status code: " + response.statusCode());
        getTest().info("Response: " + response.asPrettyString());

        response.then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("data.id", equalTo(userId))
                .body("data.email", notNullValue());

        if (userId == 3) {
            getTest().info("User ID is 3, deleting the user...");

            Response deleteResponse = given()
                    .header("x-api-key", ConfigReader.get(ApiConstants.API_KEY))
                    .when()
                    .delete(ApiConstants.USERS + "/" + userId);

            deleteResponse.then().statusCode(ApiConstants.STATUS_NO_CONTENT);
            getTest().info("User ID 3 deleted.");
        } else {
            getTest().info("No deletion for this ID.");
        }
    }

    @Test
    public void Fetch_User_List() {
        getTest().info("Fetch User List");
        baseURI = ConfigReader.get(ApiConstants.BASE_URL_KEY);

        Response response = given()
                .header("x-api-key", ConfigReader.get(ApiConstants.API_KEY))
                .when()
                .get(ApiConstants.USERS + "?page=2");

        getTest().info("Status code: " + response.statusCode());
        getTest().info("Response: " + response.asPrettyString());

        response.then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("total_pages", equalTo(2))
                .body("total", equalTo(12));
    }

    @Test
    public void Create_New_Employee() {
        getTest().info("Create a New Employee");
        baseURI = ConfigReader.get(ApiConstants.BASE_URL_KEY);

        RegisterRequest payload = new RegisterRequest("eve.holt@reqres.in", "pistol");

        Response response = given()
                .header("x-api-key", ConfigReader.get(ApiConstants.API_KEY))
                .contentType("application/json")
                .body(payload)
                .when()
                .post(ApiConstants.REGISTER);

        getTest().info("Status code: " + response.statusCode());
        getTest().info("Response: " + response.getBody().prettyPrint());

        employeeId = response.jsonPath().getInt("id");
        System.out.println("Employee ID: " + employeeId);

        response.then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("id", equalTo(employeeId))
                .body("token", equalTo(ApiConstants.TOKEN_SUCCESS));
    }

    @Test(dependsOnMethods = "Create_New_Employee")
    public void Update_All_Fields_Existing_Employee() {
        getTest().info("Update Existing Employee");
        baseURI = ConfigReader.get(ApiConstants.BASE_URL_KEY);

        UpdateUserRequest payload = new UpdateUserRequest("morpheus", "zion resident");

        Response response = given()
                .header("x-api-key", ConfigReader.get(ApiConstants.API_KEY))
                .contentType("application/json")
                .body(payload)
                .when()
                .put(ApiConstants.USERS + "/" + employeeId);

        getTest().info("Status code: " + response.statusCode());
        getTest().info("Response: " + response.getBody().prettyPrint());

        response.then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("updatedAt", notNullValue())
                .body("updatedAt", matchesPattern("^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}Z$"))
                .log().all();
    }

    @Test(dependsOnMethods = "Create_New_Employee")
    public void Update_Only_Name_Existing_Employee() {
        getTest().info("Update Existing Employee");
        baseURI = ConfigReader.get(ApiConstants.BASE_URL_KEY);

        UpdateUserNameRequest payload = new UpdateUserNameRequest("morpheus");

        Response response = given()
                .header("x-api-key", ConfigReader.get(ApiConstants.API_KEY))
                .contentType("application/json")
                .body(payload)
                .when()
                .patch(ApiConstants.USERS + "/" + employeeId);

        System.out.println("Employee ID: " + employeeId);

        getTest().info("Status code: " + response.statusCode());
        getTest().info("Response: " + response.getBody().prettyPrint());

        response.then()
                .statusCode(ApiConstants.STATUS_OK)
                .body("updatedAt", notNullValue())
                .body("updatedAt", matchesPattern("^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}Z$"))
                .log().all();
    }

    @Test(dependsOnMethods = "Create_New_Employee")
    public void Delete_Existing_Employee() {
        getTest().info("Delete Existing Employee");
        baseURI = ConfigReader.get(ApiConstants.BASE_URL_KEY);

        Response response = given()
                .header("x-api-key", ConfigReader.get(ApiConstants.API_KEY))
                .when()
                .delete(ApiConstants.USERS + "/" + employeeId);

        getTest().info("Status code: " + response.statusCode());
        getTest().info("Employee ID: " + employeeId + " has been deleted");

        response.then()
                .statusCode(ApiConstants.STATUS_NO_CONTENT);
    }
}
