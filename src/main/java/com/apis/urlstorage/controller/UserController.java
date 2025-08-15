package com.apis.urlstorage.controller;


import com.apis.urlstorage.entity.UserEntity;
import com.apis.urlstorage.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/url")
public class UserController {

    @Autowired
    private UserService userService;

    @RequestMapping(value="/register", method= RequestMethod.POST)
    public Map<String, Object> registerUser(@RequestBody Map<String,Object> userDetails){
        UserEntity userEntityRequest=userService.registerUser(userDetails);
        String jwtToken=userService.createJwt(userEntityRequest.getEmail(),userEntityRequest.getUserId(),36000000);

        Map<String, Object> responseOfUsers=new HashMap<>();
        responseOfUsers.put("user_id",userEntityRequest.getUserId());
        responseOfUsers.put("email",userEntityRequest.getEmail());
        responseOfUsers.put("dob",userEntityRequest.getDob());
        responseOfUsers.put("profession",userEntityRequest.getProfession());
        responseOfUsers.put("mobile_number",userEntityRequest.getMobile_number());
        responseOfUsers.put("token",jwtToken);
        return responseOfUsers;
    }

    @RequestMapping(value="/update-user",method=RequestMethod.PUT)
    public Map<String,Object> updateUser(HttpServletRequest request,@RequestBody Map<String,Object> updateUserDetails){
        String jwttoken=request.getHeader("token");
        Map<String, Object> claims = userService.decodeJwt(jwttoken);
        String userIdStr=claims.get("userId").toString();
        Long userId=Long.valueOf(userIdStr);

        UserEntity updateUserRequest=userService.updateUser(userId,updateUserDetails);
        Map<String,Object> userDetailsUpdate=new HashMap<>();
        userDetailsUpdate.put("email",updateUserRequest.getEmail());
        userDetailsUpdate.put("dob",updateUserRequest.getDob());
        userDetailsUpdate.put("profession",updateUserRequest.getProfession());
//        userDetailsUpdate.put("password",updateUserRequest.getPassword());
        userDetailsUpdate.put("mobile_number",updateUserRequest.getMobile_number());
        return userDetailsUpdate;
    }
    @RequestMapping(value="/login",method=RequestMethod.POST)
    public Map<String,Object> loginUser(@RequestBody Map<String,Object> userInputDetails){

        Map<String,Object> response=new HashMap<>();
        String email=userInputDetails.get("email").toString();
        String password=userInputDetails.get("password").toString();
        UserEntity loginUserDetails=userService.loginUser(email,password);
        String jwtToken=userService.createJwt(loginUserDetails.getEmail(),loginUserDetails.getUserId(),36000000);
        response.put("message","login successful");
        response.put("token",jwtToken);
        return response;
    }

    @RequestMapping(value="/delete",method=RequestMethod.DELETE)
    public Map<String, Object> deleteUser(HttpServletRequest request){
        String jwttoken=request.getHeader("token");
        Map<String, Object> claims = userService.decodeJwt(jwttoken);
        String userIdStr=claims.get("userId").toString();
        Long userId=Long.valueOf(userIdStr);

        Map<String, Object> deleteUserResponse=userService.deleteUser(userId);
        return deleteUserResponse;
    }

    @RequestMapping(value="/retrieve-user",method=RequestMethod.GET)
    public Map<String, Object> retrieveUser(HttpServletRequest request){
        String jwttoken=request.getHeader("token");
        Map<String, Object> claims = userService.decodeJwt(jwttoken);
        String userIdStr=claims.get("userId").toString();
        Long userId=Long.valueOf(userIdStr);

        UserEntity retrieveDetails=userService.retrieveUser(userId);
        Map<String, Object> getResponseDetails=new HashMap<>();
//        getResponseDetails.put("user_id",retrieveDetails.getUserId());
        getResponseDetails.put("email",retrieveDetails.getEmail());
        getResponseDetails.put("dob",retrieveDetails.getDob());
        getResponseDetails.put("profession",retrieveDetails.getProfession());
        getResponseDetails.put("mobile_number",retrieveDetails.getMobile_number());
        getResponseDetails.put("user_id",userId);
        getResponseDetails.put("token",jwttoken);
        return getResponseDetails;
    }
}
