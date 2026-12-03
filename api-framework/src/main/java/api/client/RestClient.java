package api.client;

import api.config.ApiConfig;
import api.data.Json;
import api.model.Session;
import com.fasterxml.jackson.core.JsonProcessingException;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.log.RequestLoggingFilter;
import io.restassured.filter.log.ResponseLoggingFilter;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

public class RestClient {

    private final String baseUrl;
    private RequestSpecification baseSpec;

    public RestClient() {
        this(ApiConfig.baseUrl());
    }

    public RestClient(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    private synchronized RequestSpecification baseSpec() {
        if (baseSpec == null) {
            RequestSpecification spec = RestAssured.given()
                    .baseUri(baseUrl)
                    .config(RestAssuredConfig.config().httpClient(
                            HttpClientConfig.httpClientConfig()
                                    .setParam("http.connection.timeout", ApiConfig.connectTimeoutMs())
                                    .setParam("http.socket.timeout", ApiConfig.readTimeoutMs())))
                    .filter(new AllureRestAssured());
            if (ApiConfig.logRequests()) {
                spec.filters(new RequestLoggingFilter(), new ResponseLoggingFilter());
            }
            baseSpec = spec
                    .contentType(ContentType.JSON)
                    .accept(ContentType.JSON)
                    .header("X-Requested-With", "XMLHttpRequest");
        }
        return baseSpec;
    }

    private RequestSpecification request(Session session) {
        RequestSpecification request = RestAssured.given().spec(baseSpec());
        if (session != null) {
            request.cookies(session.cookies());
        }
        return request;
    }

    public ApiResponse get(String path) {
        return get(path, null);
    }

    public ApiResponse get(String path, Session session) {
        return new ApiResponse(request(session).get(path));
    }

    public ApiResponse post(String path, Object body) {
        return post(path, body, null);
    }

    public ApiResponse post(String path, Object body, Session session) {
        return new ApiResponse(request(session).body(toJson(body)).post(path));
    }

    public ApiResponse put(String path, Object body) {
        return put(path, body, null);
    }

    public ApiResponse put(String path, Object body, Session session) {
        return new ApiResponse(request(session).body(toJson(body)).put(path));
    }

    public ApiResponse delete(String path) {
        return delete(path, null);
    }

    public ApiResponse delete(String path, Session session) {
        return new ApiResponse(request(session).delete(path));
    }

    private static String toJson(Object body) {
        try {
            return Json.MAPPER.writeValueAsString(body);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Cannot serialize request body " + body, e);
        }
    }
}
