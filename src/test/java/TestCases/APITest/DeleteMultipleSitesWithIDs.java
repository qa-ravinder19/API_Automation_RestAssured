package TestCases.APITest;

import ExtentReporter.ExtentLogger;
import TestCases.APITest.ExcelUtils.ReadExcel;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.Test;

public class DeleteMultipleSitesWithIDs {

    String BASE_URL = "https://api.cloudtwo.vxgdemo.cloud-vms.com";
    String LOGIN_ENDPOINT = "/v1/auth";
    String SITE_ENDPOINT = "/v1/site/";
    String authToken = null;
    ReadExcel readExcel;

    @Test(priority = 1, description = "Capture access_token from response data for Site Deletion",enabled = true)
    public void loginAPI() {

        // API Base URL
        RestAssured.baseURI = BASE_URL;
        RequestSpecification requestForLogin = RestAssured.given()
                .header("Content-Type", "application/json")
                .header("accept", "application/json");   // Configure Header content


        // Initialize JSONObject object to create JSON Payload
        JSONObject requestParams = new JSONObject();

        requestParams.put("email", "customerdev@gmail.com")
                .put("password", "123456");

        // Payload in request body
        requestForLogin.body(requestParams.toString());

        if(!(requestParams==null)) {
            ExtentLogger.pass("Login JSON: " + requestParams.toString());
        }
        else
        {
            ExtentLogger.fail("JSON body is null");
        }

        // Hit Login API request - POST Method
        Response response = requestForLogin.post(LOGIN_ENDPOINT);

        if(response.statusCode()==200)
        {

            ExtentLogger.pass("API POST Method - "+BASE_URL+LOGIN_ENDPOINT);

            // Print Response Data in Console
            System.out.println(response.asPrettyString());

            // Capture Access Token and Assign to authToken String Variable
            authToken = response.jsonPath().getString("accessToken");


            ExtentLogger.pass("Access Token: " + authToken);
        }
        else {
            ExtentLogger.fail("Login Fail");
        }

        Assert.assertTrue(response.statusCode()==200);
    }

    @Test(priority = 2, description = "Delete Multiple Sites using site IDs")
    public void deleteSiteAPI() throws Exception
    {
        // API Base URL not required ... Already implement in previous request

        RequestSpecification request2 = RestAssured.given()
                .header("Content-Type", "application/json")
                .header("accept", "application/json")
                .header("Authorization", "Bearer " + authToken);        // Configure Header content

        readExcel = new ReadExcel();

        // Loop condition for read all ids and hit Delete API with CamID Path/Endpoint
        for(int id : readExcel.readSiteIDsFromExcel())
        {
            // Hit Delete API request - Delete Method
            Response response = request2.delete(SITE_ENDPOINT+id);

            // Condition to verify status code and print logs in Console
            if(response.getStatusCode()==200)
            {
                System.out.println("Site ID = "+id+" Deleted");
                ExtentLogger.pass("Site ID = "+id+" Deleted");
            }
            else {
                System.out.println(response.asPrettyString());
                ExtentLogger.fail("Site ID = "+id+" not found");
            }
        }
    }
}
