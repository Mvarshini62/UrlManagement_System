package com.apis.urlstorage.service;


import com.apis.urlstorage.entity.UserEntity;
import com.apis.urlstorage.repository.UserRepository;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.spec.SecretKeySpec;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import javax.xml.bind.DatatypeConverter;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public UserEntity registerUser(Map<String, Object> userDetails){

        BCryptPasswordEncoder passwordEncoder=new BCryptPasswordEncoder();
        String hashedPassword=passwordEncoder.encode(userDetails.get("password").toString());

        UserEntity userRequestDetails=new UserEntity();
        userRequestDetails.setEmail(userDetails.get("email").toString());
        userRequestDetails.setPassword(hashedPassword);
        userRequestDetails.setDob(userDetails.get("dob").toString());
        userRequestDetails.setProfession(userDetails.get("profession").toString());
        userRequestDetails.setMobile_number(userDetails.get("mobile_number").toString());
        UserEntity userResponseDetails=userRepository.save(userRequestDetails);
        return userResponseDetails;
    }

    public UserEntity updateUser(Long userId,Map<String ,Object> updateUserDetails){
        UserEntity updateUserDetailsRequest=userRepository.findByUserId(userId);
        updateUserDetailsRequest.setEmail(updateUserDetails.get("email").toString());
        updateUserDetailsRequest.setDob(updateUserDetails.get("dob").toString());
//        updateUserDetailsRequest.setPassword(updateUserDetails.get("password").toString());
        updateUserDetailsRequest.setProfession(updateUserDetails.get("profession").toString());
        updateUserDetailsRequest.setMobile_number(updateUserDetails.get("mobile_number").toString());
        UserEntity upadteUserDetailsResponse=userRepository.save(updateUserDetailsRequest);
        return upadteUserDetailsResponse;
    }

    public UserEntity loginUser(String email,String password){
        UserEntity loginUserCredentials=userRepository.findByEmail(email);
        String hashedDBPassword=loginUserCredentials.getPassword();

        BCryptPasswordEncoder bCryptPasswordEncoder=new BCryptPasswordEncoder();
        boolean passwordValidationStatus=bCryptPasswordEncoder.matches(password,hashedDBPassword);
        if(passwordValidationStatus){
            return loginUserCredentials;
        }else {
            return null;
        }
    }

    public Map<String, Object> deleteUser(Long userId){
        userRepository.deleteById(userId);
        Map<String, Object> deleteResponse=new HashMap<>();
        deleteResponse.put("status",true);
        deleteResponse.put("message","deleted successfully");
        return deleteResponse;
    }


    public UserEntity retrieveUser(Long userId){
        UserEntity getUser = userRepository.findByUserId(userId);
        return getUser;
    }

    public String createJwt(String email, Long userId, long ttlMillis) {
        SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HS256;
        long nowMillis = System.currentTimeMillis();
        Date now = new Date(nowMillis);

        // Secret key
        byte[] apiKeySecretBytes = DatatypeConverter.parseBase64Binary(
                "This is a secret key This is a secret key This is a secret key This is a secret key"
        );
        Key signingKey = new SecretKeySpec(apiKeySecretBytes, signatureAlgorithm.getJcaName());

        // Set claims
        Map<String, Object> claims = new HashMap<>();
        claims.put("email", email);
        claims.put("userId", userId.toString());

        // Build JWT
        JwtBuilder builder = Jwts.builder()
                .setId(email)
                .setIssuedAt(now)
                .setClaims(claims)
                .signWith(signatureAlgorithm, signingKey);

        if (ttlMillis > 0) {
            long expMillis = nowMillis + ttlMillis;
            Date exp = new Date(expMillis);
            builder.setExpiration(exp);
        }

        return builder.compact();
    }


    public Map<String, Object> decodeJwt(String jwt) {
        return Jwts.parser()
                .setSigningKey(DatatypeConverter.parseBase64Binary(
                        "This is a secret key This is a secret key This is a secret key This is a secret key"
                ))
                .parseClaimsJws(jwt)
                .getBody();
    }
}
