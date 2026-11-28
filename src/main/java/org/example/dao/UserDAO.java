package org.example.dao;

import org.example.entity.UserEntity;

import java.util.List;
import java.util.Optional;

public interface UserDAO {
    UserEntity save(UserEntity userEntity);
    Optional<UserEntity> findById(Long id);
    List<UserEntity> findAll();
    UserEntity update(UserEntity userEntity);
    boolean deleteById(Long id);
}
