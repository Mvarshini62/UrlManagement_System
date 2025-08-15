package com.apis.urlstorage.service;

import com.apis.urlstorage.entity.UrlEntity;
import com.apis.urlstorage.entity.UserEntity;
import com.apis.urlstorage.repository.UrlRepository;
import com.apis.urlstorage.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UrlService {
    @Autowired
    private UrlRepository urlRepository;
    @Autowired
    private UserRepository userRepository;
    public UrlEntity insertUrl(Map<String,Object> urlDetails , Long userId){
        UrlEntity urlDetailsRequest=new UrlEntity();
        urlDetailsRequest.setUrlName(urlDetails.get("urlName").toString());
        urlDetailsRequest.setUrlDescription(urlDetails.get("urlDescription").toString());
        urlDetailsRequest.setUrlCategory(urlDetails.get("urlCategory").toString());
        urlDetailsRequest.setUrlLink(urlDetails.get("urlLink").toString());
        UserEntity user = userRepository.findByUserId(userId);
        urlDetailsRequest.setUserId(user);

        return urlRepository.save(urlDetailsRequest);
    }

    public UrlEntity updateUrl(Long urlId,Map<String,Object> updateUrlDetails, Long userId){
        UrlEntity updateUrlRequest=urlRepository.findByUrlId(urlId);
        updateUrlRequest.setUrlName(updateUrlDetails.get("urlName").toString());
        updateUrlRequest.setUrlDescription(updateUrlDetails.get("urlDescription").toString());
        updateUrlRequest.setUrlCategory(updateUrlDetails.get("urlCategory").toString());
        updateUrlRequest.setUrlLink(updateUrlDetails.get("urlLink").toString());
        UrlEntity updateUrlResponse=urlRepository.save(updateUrlRequest);
        return updateUrlResponse;
    }

    public Map<String,Object> deleteUrl(Long urlId){
        urlRepository.deleteById(urlId);
        Map<String,Object> deleteResponse=new HashMap<>();
        deleteResponse.put("message","deleted successfully");
        return deleteResponse;
    }

    public UrlEntity getUrlDetails(Long urlId){
        UrlEntity getUrlDetails=urlRepository.findByUrlId(urlId);
        return getUrlDetails;
    }

    public List<UrlEntity> getUrlDetailsFromUsers(Long userId){
        UserEntity getDetails=userRepository.findByUserId(userId);
        return urlRepository.findByUserId(getDetails);
    }

}
