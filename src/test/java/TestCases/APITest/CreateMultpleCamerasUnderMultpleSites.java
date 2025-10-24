package TestCases.APITest;

import ExtentReporter.ExtentLogger;
import TestCases.APITest.ExcelUtils.WriteExcel;
import io.restassured.RestAssured;
import io.restassured.http.Headers;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.Test;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class CreateMultpleCamerasUnderMultpleSites {

    String BASE_URL = "https://api.cloudtwo.vxgdemo.cloud-vms.com";
    String LOGIN_ENDPOINT = "/v1/auth";
    String SITE_ENDPOINT = "/v1/site";
    String CAMERA_BASEURL_V2 = "https://web.vxgdemo.vxgdemo.cloud-vms.com";
    String CAMERA_ENDPOINT = "/api/v2/cameras/";
    String authToken = null;
    int site_id;
    WriteExcel writeExcel;

    @Test(priority = 1, description = "Login and Capture access_token from response data")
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

        if(response.statusCode()==200) {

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

    @Test(priority = 2, description = "Create Sites and capture Site IDs from response data and create Cameras with Site IDs")
    public void siteAndCameraCreateAPI() throws Exception {
            // API Base URL not required ... Already implement in previous request

            RequestSpecification request2 = RestAssured.given()
            .header("Content-Type", "application/json")
            .header("accept", "application/json")
            .header("Authorization", "Bearer " + authToken);        // Configure Header content

            // Initialize JSONObject object to create JSON Payload
            JSONObject requestParams2 = new JSONObject();
            JSONObject siteDetails = new JSONObject();

            // Initialize list Collection to store Created Camera IDs
            List<Integer> camera_id_list_globalCount = new ArrayList<>();
            List<Integer> site_id_list = new ArrayList<>();

            // required for assign name with unique series to the created cameras
            int k = 1;

            //  Loop Condition -  how many sites should be creating. eg: if siteCount=1, one site is created for cameras
            int siteCount = 1;
            for(int i=1; i<=siteCount; i++) {

                // convert site series into String because required data for site name should be String
                String site_unique_id = String.valueOf(i);

                // Assign site name to Json Payload
                siteDetails.put("name", "Test Site "+site_unique_id);

                // assign site name as Array. JSONArray() method is required! for JSON Payload as Array
                requestParams2.put("site", new org.json.JSONArray().put(siteDetails));

                // Payload in request body
                request2.body(requestParams2.toString());


                // Hit SITE Create API request - POST Method
                Response response2 = request2.post(SITE_ENDPOINT);

                // Print Response Data in Console
                System.out.println(response2.asPrettyString());

                // Extract Site ID and Assign to site_id Integer Variable
                if(response2.statusCode()==200)
                {
                    site_id = response2.jsonPath().getInt("sites[0].id");
                    System.out.println("Captured Site ID: " + site_id);
                    site_id_list.add(site_id);

                    ExtentLogger.pass("Site Created >>  Site Name: Test Site "+site_unique_id+" Site ID: "+site_id);

                    //  Create Camera with Site ID
                    // API Base URL
                    RestAssured.baseURI = CAMERA_BASEURL_V2;
                    RequestSpecification request3 = RestAssured.given()
                            .header("Authorization", "LKey co.329e86e5dc3821e99b9e")
                            .header("Content-Type", "application/json")
                            .header("accept", "application/json");      // Configure Header content

                    // Initialize JSONObject object to create JSON Payload
                    JSONObject requestParams = new JSONObject();

                    // Create the 'meta' object as a nested JSONObject
                    JSONObject meta = new JSONObject();

                    // Convert Integer value to String value
                    String siteID = String.valueOf(site_id);

                    // Loop Condition -  how many Cameras should be creating. eg: if cameraCount=1, one Camera is created under targeted site
                    int cameraCount = 1;
                    List<Integer> camera_id_list = new ArrayList<>();

                    for (int j = 1; j <= cameraCount; j++) {
                        meta.put("siteId", siteID);
                        meta.put("planId", "NOPLAN");

                        // convert Camera series into String because required data for Camera name should be String
                        String cam_unique_Id = String.valueOf(k);

                        requestParams.put("meta", meta)
                                .put("name", "Test Parking Area " + cam_unique_Id)
                                .put("timezone", "Canada/Central")
                                .put("uplink", "uplink")
                                .put("macAddress", "5sdakjfh:asdfjh:asdfsd:SADfsd")
                                .put("login", "root")
                                .put("password", "root")
                                .put("isstorage", false)
                                .put("mode", "on_till_sched")
                                .put("rec_mode", "off")
                                .put("hosting_mode", "on");

                        // Payload in request body
                        request3.body(requestParams.toString());

                        // Hit Create Camera API Request - POST Method
                        Response response = request3.post(CAMERA_ENDPOINT);

                        // Print Response Data in Console
                        System.out.println(response.asPrettyString());


                        // Extract Camera id from response
                        int id = response.jsonPath().getInt("id");

                        // Add Camera ids into list Collection
                        camera_id_list.add(id);

                        if(response.statusCode()==201)
                        {
                            ExtentLogger.pass("Camera Created >>  Camera Name: Test Parking Area " + cam_unique_Id+" ID: "+id);
                        }
                        else
                        {
                            ExtentLogger.fail("Camera not Created >> Camera Name: Test Parking Area "+cam_unique_Id);
                        }

                        // Incrementation required to increase Camera name series
                        k++;
                    }

                    if(cameraCount==camera_id_list.size())
                    {
                        ExtentLogger.pass(cameraCount+" Expected Cameras created under Site Name: Test Site "+site_unique_id);
                    }
                    else
                    {
                        ExtentLogger.fail(cameraCount+" Expected Cameras not created under Site Name: Test Site "+site_unique_id);
                    }

                    camera_id_list_globalCount.addAll(camera_id_list);
                }
                else
                {
                    ExtentLogger.fail("Site not Created >> Site Name: Test Site "+site_unique_id);
                }
            }

//          Print created Cameras IDs and Site IDs in Console
            System.out.println(site_id_list);
            System.out.println(camera_id_list_globalCount);

            ExtentLogger.pass("[Total Targeted Sites : "+siteCount+"] [Sites Created: "+site_id_list.size()+"]");
            ExtentLogger.pass("[Total "+camera_id_list_globalCount.size()+" Cameras Created]");

            writeExcel = new WriteExcel();

            writeExcel.writeSiteIDinExcel(site_id_list);
            Thread.sleep(1500);
            writeExcel.writeCamerasIDinExcel(camera_id_list_globalCount);
    }
}
