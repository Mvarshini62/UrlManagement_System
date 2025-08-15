package com.apis.urlstorage.controller;


import com.apis.urlstorage.entity.UrlEntity;
import com.apis.urlstorage.entity.UserEntity;
import com.apis.urlstorage.service.UrlService;
import com.apis.urlstorage.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/apis/url")
public class UrlController {

    @Autowired
    private UrlService urlService;

    @Autowired
    private UserService userService;

    @RequestMapping(value="/insert",method= RequestMethod.POST)
    public Map<String,Object> insertUrl(@RequestBody Map<String,Object> urlDetails,HttpServletRequest request){

        String jwtToken = request.getHeader("token");
        Map<String, Object> claims = userService.decodeJwt(jwtToken);

        String userIdStr = claims.get("userId").toString();
        Long userId = Long.valueOf(userIdStr);

        UrlEntity requestUrlDetails=urlService.insertUrl(urlDetails , userId);
        Map<String,Object> responseUrlDetails=new HashMap<>();
        responseUrlDetails.put("urlName",requestUrlDetails.getUrlName());
        responseUrlDetails.put("urlDescription",requestUrlDetails.getUrlDescription());
        responseUrlDetails.put("urlLink",requestUrlDetails.getUrlLink());
        responseUrlDetails.put("urlCategory",requestUrlDetails.getUrlCategory());
        responseUrlDetails.put("user_id",userId);
        return responseUrlDetails;
    }

    @RequestMapping(value="/update-url",method=RequestMethod.PUT)
    public Map<String,Object> updateUrl(@RequestParam(value="url_id")Long urlId, @RequestBody Map<String,Object> updateUrlDetails, HttpServletRequest request){
        String jwtToken=request.getHeader("token");
        Map<String, Object> claims = userService.decodeJwt(jwtToken);
        String userIdStr=claims.get("userId").toString();
        Long userId=Long.valueOf(userIdStr);

        UrlEntity requestUpdateUrlDetails=urlService.updateUrl(urlId,updateUrlDetails,userId);
        Map<String,Object> updateResponse=new HashMap<>();
        updateResponse.put("urlName",requestUpdateUrlDetails.getUrlName());
        updateResponse.put("urlDescription",requestUpdateUrlDetails.getUrlDescription());
        updateResponse.put("urlCategory",requestUpdateUrlDetails.getUrlCategory());
        updateResponse.put("urlLink",requestUpdateUrlDetails.getUrlLink());
        return updateResponse;
    }

    @RequestMapping(value="/delete-url",method=RequestMethod.DELETE)
    public Map<String,Object> deleteUrl(@RequestParam(value="url_id") Long urlId,HttpServletRequest request){

        String jwtToken=request.getHeader("token");
        Map<String, Object> claims = userService.decodeJwt(jwtToken);
        String userIdStr=claims.get("userId").toString();
        Long userId=Long.valueOf(userIdStr);

         Map<String,Object>deleteUrlResponse=urlService.deleteUrl(urlId);
         return deleteUrlResponse;
    }

    @RequestMapping(value="/get-urlDetails",method=RequestMethod.GET)
    public Map<String,Object> getUrlDetails(@RequestParam(value="url_id")Long urlId,HttpServletRequest request){

        String jwtToken=request.getHeader("token");
        Map<String, Object> claims = userService.decodeJwt(jwtToken);
        String userIdStr=claims.get("userId").toString();
        Long userId=Long.valueOf(userIdStr);

        UrlEntity urlDetails=urlService.getUrlDetails(urlId);
        Map<String,Object> response=new HashMap<>();
        response.put("urlName",urlDetails.getUrlName());
        response.put("urlLink",urlDetails.getUrlLink());
        response.put("urlCategory",urlDetails.getUrlCategory());
        response.put("url_id",urlDetails.getUrlId());
        response.put("urlDescription",urlDetails.getUrlDescription());
        response.put("user_id",urlDetails.getUserId().getUserId());
        return response;
    }

    @RequestMapping(value="/get-url",method=RequestMethod.GET)
    public Map<String, Object> getUrlDetailsFromUser(HttpServletRequest request) {
        String jwtToken = request.getHeader("token");
        Map<String, Object> claims = userService.decodeJwt(jwtToken);
        Long userId = Long.valueOf(claims.get("userId").toString());

        List<UrlEntity> urlDetailsList = urlService.getUrlDetailsFromUsers(userId);
        List<Map<String, Object>> responseList = new ArrayList<>();

        for (UrlEntity urlDetails : urlDetailsList) {
            Map<String, Object> response = new HashMap<>();
            response.put("urlName", urlDetails.getUrlName());
            response.put("urlLink", urlDetails.getUrlLink());
            response.put("urlCategory", urlDetails.getUrlCategory());
            response.put("url_id", urlDetails.getUrlId());
            response.put("urlDescription", urlDetails.getUrlDescription());
            response.put("user_id", urlDetails.getUserId().getUserId());
            responseList.add(response);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("urls_list", responseList);
        return result;
    }

}
