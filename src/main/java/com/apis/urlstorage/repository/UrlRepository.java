package com.apis.urlstorage.repository;

import com.apis.urlstorage.entity.UrlEntity;
import com.apis.urlstorage.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UrlRepository extends JpaRepository<UrlEntity, Long> {
    UrlEntity findByUrlId(Long urlId);
    List<UrlEntity> findByUserId(UserEntity userId);
}
