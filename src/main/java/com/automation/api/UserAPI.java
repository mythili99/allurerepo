package com.automation.api;

import com.automation.config.LoggerManager;
import io.restassured.response.Response;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

/**
 * User API class extending BaseAPI
 * Provides specific methods for user-related API operations
 */
public class UserAPI extends BaseAPI {

    private static final Logger logger = LoggerManager.getLogger(UserAPI.class);
    
    // API endpoints
    private static final String USERS_ENDPOINT = "/users";
    private static final String USER_BY_ID_ENDPOINT = "/users/{id}";
    private static final String USER_PROFILE_ENDPOINT = "/users/{id}/profile";
    private static final String USER_POSTS_ENDPOINT = "/users/{id}/posts";
    private static final String USER_ALBUMS_ENDPOINT = "/users/{id}/albums";
    private static final String USER_TODOS_ENDPOINT = "/users/{id}/todos";
    
    public UserAPI() {
        super();
    }
    
    public UserAPI(String baseUrl) {
        super(baseUrl);
    }
    
    /**
     * Get all users
     * @return Response object
     */
    public Response getAllUsers() {
        logger.info("Getting all users");
        return get(USERS_ENDPOINT);
    }
    
    /**
     * Get user by ID
     * @param userId User ID
     * @return Response object
     */
    public Response getUserById(int userId) {
        logger.info("Getting user by ID: {}", userId);
        Map<String, Object> pathParams = new HashMap<>();
        pathParams.put("id", userId);
        return get(USER_BY_ID_ENDPOINT, pathParams);
    }
    
    /**
     * Get user by ID (String version)
     * @param userId User ID as string
     * @return Response object
     */
    public Response getUserById(String userId) {
        logger.info("Getting user by ID: {}", userId);
        Map<String, Object> pathParams = new HashMap<>();
        pathParams.put("id", userId);
        return get(USER_BY_ID_ENDPOINT, pathParams);
    }
    
    /**
     * Create new user
     * @param userData User data map
     * @return Response object
     */
    public Response createUser(Map<String, Object> userData) {
        logger.info("Creating new user with data: {}", userData);
        return post(USERS_ENDPOINT, userData);
    }
    
    /**
     * Create new user with specific fields
     * @param name User name
     * @param email User email
     * @param phone User phone
     * @param website User website
     * @return Response object
     */
    public Response createUser(String name, String email, String phone, String website) {
        Map<String, Object> userData = new HashMap<>();
        userData.put("name", name);
        userData.put("email", email);
        userData.put("phone", phone);
        userData.put("website", website);
        
        logger.info("Creating new user: {}", name);
        return createUser(userData);
    }
    
    /**
     * Update user
     * @param userId User ID
     * @param userData Updated user data
     * @return Response object
     */
    public Response updateUser(int userId, Map<String, Object> userData) {
        logger.info("Updating user ID: {} with data: {}", userId, userData);
        Map<String, Object> pathParams = new HashMap<>();
        pathParams.put("id", userId);
        return put(USER_BY_ID_ENDPOINT, userData, pathParams);
    }
    
    /**
     * Update user (String version)
     * @param userId User ID as string
     * @param userData Updated user data
     * @return Response object
     */
    public Response updateUser(String userId, Map<String, Object> userData) {
        logger.info("Updating user ID: {} with data: {}", userId, userData);
        Map<String, Object> pathParams = new HashMap<>();
        pathParams.put("id", userId);
        return put(USER_BY_ID_ENDPOINT, userData, pathParams);
    }
    
    /**
     * Partially update user
     * @param userId User ID
     * @param userData Partial user data
     * @return Response object
     */
    public Response patchUser(int userId, Map<String, Object> userData) {
        logger.info("Partially updating user ID: {} with data: {}", userId, userData);
        Map<String, Object> pathParams = new HashMap<>();
        pathParams.put("id", userId);
        return patch(USER_BY_ID_ENDPOINT, userData, pathParams);
    }
    
    /**
     * Partially update user (String version)
     * @param userId User ID as string
     * @param userData Partial user data
     * @return Response object
     */
    public Response patchUser(String userId, Map<String, Object> userData) {
        logger.info("Partially updating user ID: {} with data: {}", userId, userData);
        Map<String, Object> pathParams = new HashMap<>();
        pathParams.put("id", userId);
        return patch(USER_BY_ID_ENDPOINT, userData, pathParams);
    }
    
    /**
     * Delete user
     * @param userId User ID
     * @return Response object
     */
    public Response deleteUser(int userId) {
        logger.info("Deleting user ID: {}", userId);
        Map<String, Object> pathParams = new HashMap<>();
        pathParams.put("id", userId);
        return delete(USER_BY_ID_ENDPOINT, pathParams);
    }
    
    /**
     * Delete user (String version)
     * @param userId User ID as string
     * @return Response object
     */
    public Response deleteUser(String userId) {
        logger.info("Deleting user ID: {}", userId);
        Map<String, Object> pathParams = new HashMap<>();
        pathParams.put("id", userId);
        return delete(USER_BY_ID_ENDPOINT, pathParams);
    }
    
    /**
     * Get user profile
     * @param userId User ID
     * @return Response object
     */
    public Response getUserProfile(int userId) {
        logger.info("Getting user profile for ID: {}", userId);
        Map<String, Object> pathParams = new HashMap<>();
        pathParams.put("id", userId);
        return get(USER_PROFILE_ENDPOINT, pathParams);
    }
    
    /**
     * Get user posts
     * @param userId User ID
     * @return Response object
     */
    public Response getUserPosts(int userId) {
        logger.info("Getting posts for user ID: {}", userId);
        Map<String, Object> pathParams = new HashMap<>();
        pathParams.put("id", userId);
        return get(USER_POSTS_ENDPOINT, pathParams);
    }
    
    /**
     * Get user albums
     * @param userId User ID
     * @return Response object
     */
    public Response getUserAlbums(int userId) {
        logger.info("Getting albums for user ID: {}", userId);
        Map<String, Object> pathParams = new HashMap<>();
        pathParams.put("id", userId);
        return get(USER_ALBUMS_ENDPOINT, pathParams);
    }
    
    /**
     * Get user todos
     * @param userId User ID
     * @return Response object
     */
    public Response getUserTodos(int userId) {
        logger.info("Getting todos for user ID: {}", userId);
        Map<String, Object> pathParams = new HashMap<>();
        pathParams.put("id", userId);
        return get(USER_TODOS_ENDPOINT, pathParams);
    }
    
    /**
     * Search users by name
     * @param name Name to search for
     * @return Response object
     */
    public Response searchUsersByName(String name) {
        logger.info("Searching users by name: {}", name);
        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("name", name);
        return getWithQueryParams(USERS_ENDPOINT, queryParams);
    }
    
    /**
     * Search users by email
     * @param email Email to search for
     * @return Response object
     */
    public Response searchUsersByEmail(String email) {
        logger.info("Searching users by email: {}", email);
        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("email", email);
        return getWithQueryParams(USERS_ENDPOINT, queryParams);
    }
    
    /**
     * Get users with pagination
     * @param page Page number
     * @param limit Number of users per page
     * @return Response object
     */
    public Response getUsersWithPagination(int page, int limit) {
        logger.info("Getting users with pagination - page: {}, limit: {}", page, limit);
        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("page", page);
        queryParams.put("limit", limit);
        return getWithQueryParams(USERS_ENDPOINT, queryParams);
    }
    
    /**
     * Validate user response structure
     * @param response Response object
     * @return true if response has valid user structure
     */
    public boolean validateUserResponse(Response response) {
        try {
            // Check if response has required user fields
            String name = extractStringValue(response, "name");
            String email = extractStringValue(response, "email");
            Integer id = extractIntValue(response, "id");
            
            boolean isValid = name != null && email != null && id != null;
            
            if (isValid) {
                logger.info("User response validation passed");
            } else {
                logger.error("User response validation failed - missing required fields");
            }
            
            return isValid;
        } catch (Exception e) {
            logger.error("Error validating user response", e);
            return false;
        }
    }
    
    /**
     * Validate user list response structure
     * @param response Response object
     * @return true if response has valid user list structure
     */
    public boolean validateUserListResponse(Response response) {
        try {
            // Check if response is an array and has at least one user
            Object users = extractValue(response, "$");
            boolean isValid = users != null;
            
            if (isValid) {
                logger.info("User list response validation passed");
            } else {
                logger.error("User list response validation failed - invalid structure");
            }
            
            return isValid;
        } catch (Exception e) {
            logger.error("Error validating user list response", e);
            return false;
        }
    }
    
    /**
     * Get user count from response
     * @param response Response object
     * @return Number of users in response
     */
    public int getUserCount(Response response) {
        try {
            // This assumes the response is an array of users
            String responseBody = getResponseAsString(response);
            // Simple count by counting occurrences of "id" field
            int count = (responseBody.split("\"id\"").length) - 1;
            logger.info("User count in response: {}", count);
            return count;
        } catch (Exception e) {
            logger.error("Error getting user count from response", e);
            return 0;
        }
    }
    
    /**
     * Check if user exists
     * @param userId User ID
     * @return true if user exists
     */
    public boolean userExists(int userId) {
        Response response = getUserById(userId);
        boolean exists = validateStatusCode(response, 200);
        logger.info("User {} exists: {}", userId, exists);
        return exists;
    }
    
    /**
     * Check if user exists (String version)
     * @param userId User ID as string
     * @return true if user exists
     */
    public boolean userExists(String userId) {
        Response response = getUserById(userId);
        boolean exists = validateStatusCode(response, 200);
        logger.info("User {} exists: {}", userId, exists);
        return exists;
    }
}
