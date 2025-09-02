package com.automation.api;

import com.automation.config.ConfigManager;
import com.automation.config.LoggerManager;
import io.restassured.RestAssured;
import io.restassured.config.LogConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.Logger;

import java.util.Map;

/**
 * Base API class providing common REST API operations
 * Handles authentication, request/response logging, and common HTTP methods
 */
public class BaseAPI {
    
    private static final Logger logger = LoggerManager.getLogger(BaseAPI.class);
    private static final ConfigManager configManager = ConfigManager.getInstance();
    
    protected RequestSpecification requestSpec;
    protected String baseUrl;
    protected String apiKey;
    protected String authToken;
    protected int timeout;
    public BaseAPI() {
        initializeAPI();
         this.timeout = configManager.getIntProperty("api.timeout", 30);
    }
    
    public BaseAPI(String baseUrl) {
        this.baseUrl = baseUrl;
        initializeAPI();
    }
    
    /**
     * Initialize API configuration
     */
    private void initializeAPI() {
        if (baseUrl == null) {
            baseUrl = configManager.getProperty("api.base.url", "https://api.example.com");
        }
        
        apiKey = configManager.getProperty("api.key");
        authToken = configManager.getProperty("api.auth.token");
        
        // Configure RestAssured
        RestAssured.baseURI = baseUrl;
        RestAssured.config = RestAssuredConfig.config()
                .logConfig(LogConfig.logConfig().enableLoggingOfRequestAndResponseIfValidationFails());
        
        // Create base request specification
        requestSpec = RestAssured.given()
                .contentType(ContentType.JSON)
                .accept(ContentType.JSON);
        
        // Add authentication if available
        if (apiKey != null) {
            requestSpec.header("X-API-Key", apiKey);
        }
        
        if (authToken != null) {
            requestSpec.header("Authorization", "Bearer " + authToken);
        }
        
        logger.info("API initialized with base URL: {}", baseUrl);
    }
    
    /**
     * Perform GET request
     * @param endpoint API endpoint
     * @return Response object
     */
    public Response get(String endpoint) {
        logger.info("Performing GET request to: {}", endpoint);
        Response response = requestSpec.get(endpoint);
        logResponse(response);
        return response;
    }
    
    /**
     * Perform GET request with path parameters
     * @param endpoint API endpoint
     * @param pathParams Path parameters
     * @return Response object
     */
    public Response get(String endpoint, Map<String, Object> pathParams) {
        logger.info("Performing GET request to: {} with path params: {}", endpoint, pathParams);
        Response response = requestSpec.pathParams(pathParams).get(endpoint);
        logResponse(response);
        return response;
    }
    
    /**
     * Perform GET request with query parameters
     * @param endpoint API endpoint
     * @param queryParams Query parameters
     * @return Response object
     */
    public Response getWithQueryParams(String endpoint, Map<String, Object> queryParams) {
        logger.info("Performing GET request to: {} with query params: {}", endpoint, queryParams);
        Response response = requestSpec.queryParams(queryParams).get(endpoint);
        logResponse(response);
        return response;
    }
    
    /**
     * Perform POST request
     * @param endpoint API endpoint
     * @param requestBody Request body
     * @return Response object
     */
    public Response post(String endpoint, Object requestBody) {
        logger.info("Performing POST request to: {}", endpoint);
        logger.debug("Request body: {}", requestBody);
        Response response = requestSpec.body(requestBody).post(endpoint);
        logResponse(response);
        return response;
    }
    
    /**
     * Perform POST request with path parameters
     * @param endpoint API endpoint
     * @param requestBody Request body
     * @param pathParams Path parameters
     * @return Response object
     */
    public Response post(String endpoint, Object requestBody, Map<String, Object> pathParams) {
        logger.info("Performing POST request to: {} with path params: {}", endpoint, pathParams);
        logger.debug("Request body: {}", requestBody);
        Response response = requestSpec.pathParams(pathParams).body(requestBody).post(endpoint);
        logResponse(response);
        return response;
    }
    
    /**
     * Perform PUT request
     * @param endpoint API endpoint
     * @param requestBody Request body
     * @return Response object
     */
    public Response put(String endpoint, Object requestBody) {
        logger.info("Performing PUT request to: {}", endpoint);
        logger.debug("Request body: {}", requestBody);
        Response response = requestSpec.body(requestBody).put(endpoint);
        logResponse(response);
        return response;
    }
    
    /**
     * Perform PUT request with path parameters
     * @param endpoint API endpoint
     * @param requestBody Request body
     * @param pathParams Path parameters
     * @return Response object
     */
    public Response put(String endpoint, Object requestBody, Map<String, Object> pathParams) {
        logger.info("Performing PUT request to: {} with path params: {}", endpoint, pathParams);
        logger.debug("Request body: {}", requestBody);
        Response response = requestSpec.pathParams(pathParams).body(requestBody).put(endpoint);
        logResponse(response);
        return response;
    }
    
    /**
     * Perform PATCH request
     * @param endpoint API endpoint
     * @param requestBody Request body
     * @return Response object
     */
    public Response patch(String endpoint, Object requestBody) {
        logger.info("Performing PATCH request to: {}", endpoint);
        logger.debug("Request body: {}", requestBody);
        Response response = requestSpec.body(requestBody).patch(endpoint);
        logResponse(response);
        return response;
    }
    
    /**
     * Perform PATCH request with path parameters
     * @param endpoint API endpoint
     * @param requestBody Request body
     * @param pathParams Path parameters
     * @return Response object
     */
    public Response patch(String endpoint, Object requestBody, Map<String, Object> pathParams) {
        logger.info("Performing PATCH request to: {} with path params: {}", endpoint, pathParams);
        logger.debug("Request body: {}", requestBody);
        Response response = requestSpec.pathParams(pathParams).body(requestBody).patch(endpoint);
        logResponse(response);
        return response;
    }
    
    /**
     * Perform DELETE request
     * @param endpoint API endpoint
     * @return Response object
     */
    public Response delete(String endpoint) {
        logger.info("Performing DELETE request to: {}", endpoint);
        Response response = requestSpec.delete(endpoint);
        logResponse(response);
        return response;
    }
    
    /**
     * Perform DELETE request with path parameters
     * @param endpoint API endpoint
     * @param pathParams Path parameters
     * @return Response object
     */
    public Response delete(String endpoint, Map<String, Object> pathParams) {
        logger.info("Performing DELETE request to: {} with path params: {}", endpoint, pathParams);
        Response response = requestSpec.pathParams(pathParams).delete(endpoint);
        logResponse(response);
        return response;
    }
    
    /**
     * Add header to request specification
     * @param name Header name
     * @param value Header value
     * @return BaseAPI instance for method chaining
     */
    public BaseAPI addHeader(String name, String value) {
        requestSpec.header(name, value);
        logger.debug("Added header: {} = {}", name, value);
        return this;
    }
    
    /**
     * Add multiple headers to request specification
     * @param headers Map of headers
     * @return BaseAPI instance for method chaining
     */
    public BaseAPI addHeaders(Map<String, String> headers) {
        requestSpec.headers(headers);
        logger.debug("Added headers: {}", headers);
        return this;
    }
    
    /**
     * Set authentication token
     * @param token Authentication token
     * @return BaseAPI instance for method chaining
     */
    public BaseAPI setAuthToken(String token) {
        this.authToken = token;
        requestSpec.header("Authorization", "Bearer " + token);
        logger.debug("Set authentication token");
        return this;
    }
    
    /**
     * Set API key
     * @param key API key
     * @return BaseAPI instance for method chaining
     */
    public BaseAPI setApiKey(String key) {
        this.apiKey = key;
        requestSpec.header("X-API-Key", key);
        logger.debug("Set API key");
        return this;
    }
    
    /**
     * Set base URL
     * @param baseUrl Base URL
     * @return BaseAPI instance for method chaining
     */
    public BaseAPI setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
        RestAssured.baseURI = baseUrl;
        logger.info("Set base URL to: {}", baseUrl);
        return this;
    }
    
    /**
     * Set content type
     * @param contentType Content type
     * @return BaseAPI instance for method chaining
     */
    public BaseAPI setContentType(ContentType contentType) {
        requestSpec.contentType(contentType);
        logger.debug("Set content type to: {}", contentType);
        return this;
    }
    
    /**
     * Set timeout
     * @param timeout Timeout in milliseconds
     * @return BaseAPI instance for method chaining
     */
    public BaseAPI setTimeout(int timeout) {
        this.timeout = timeout;
        logger.debug("Set timeout to: {} ms", timeout);
        return this;
    }   
    
    /**
     * Log response details
     * @param response Response object
     */
    private void logResponse(Response response) {
        logger.info("Response Status: {} {}", response.getStatusCode(), response.getStatusLine());
        logger.debug("Response Headers: {}", response.getHeaders());
        logger.debug("Response Body: {}", response.getBody().asString());
    }
    
    /**
     * Validate response status code
     * @param response Response object
     * @param expectedStatusCode Expected status code
     * @return true if status code matches
     */
    public boolean validateStatusCode(Response response, int expectedStatusCode) {
        int actualStatusCode = response.getStatusCode();
        boolean isValid = actualStatusCode == expectedStatusCode;
        
        if (isValid) {
            logger.info("Status code validation passed: {} (expected: {})", actualStatusCode, expectedStatusCode);
        } else {
            logger.error("Status code validation failed: {} (expected: {})", actualStatusCode, expectedStatusCode);
        }
        
        return isValid;
    }
    
    /**
     * Get response as string
     * @param response Response object
     * @return Response body as string
     */
    public String getResponseAsString(Response response) {
        return response.getBody().asString();
    }
    
    /**
     * Get response as specific type
     * @param response Response object
     * @param clazz Target class
     * @return Response body as specified type
     */
    public <T> T getResponseAs(Response response, Class<T> clazz) {
        return response.getBody().as(clazz);
    }
    
    /**
     * Extract value from response using JSON path
     * @param response Response object
     * @param jsonPath JSON path expression
     * @return Extracted value
     */
    public Object extractValue(Response response, String jsonPath) {
        Object value = response.jsonPath().get(jsonPath);
        logger.debug("Extracted value from JSON path '{}': {}", jsonPath, value);
        return value;
    }
    
    /**
     * Extract string value from response using JSON path
     * @param response Response object
     * @param jsonPath JSON path expression
     * @return Extracted string value
     */
    public String extractStringValue(Response response, String jsonPath) {
        String value = response.jsonPath().getString(jsonPath);
        logger.debug("Extracted string value from JSON path '{}': {}", jsonPath, value);
        return value;
    }
    
    /**
     * Extract integer value from response using JSON path
     * @param response Response object
     * @param jsonPath JSON path expression
     * @return Extracted integer value
     */
    public Integer extractIntValue(Response response, String jsonPath) {
        Integer value = response.jsonPath().getInt(jsonPath);
        logger.debug("Extracted integer value from JSON path '{}': {}", jsonPath, value);
        return value;
    }
    
    /**
     * Extract boolean value from response using JSON path
     * @param response Response object
     * @param jsonPath JSON path expression
     * @return Extracted boolean value
     */
    public Boolean extractBooleanValue(Response response, String jsonPath) {
        Boolean value = response.jsonPath().getBoolean(jsonPath);
        logger.debug("Extracted boolean value from JSON path '{}': {}", jsonPath, value);
        return value;
    }
}
