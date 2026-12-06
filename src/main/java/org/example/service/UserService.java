package org.example.service;

import org.example.entity.UserEntity;

import java.util.List;

public interface UserService {
    UserEntity create(String name, String email, Integer age);
    UserEntity getById(Long id); // read
    UserEntity update(Long id, String name, String email, Integer age);
    void delete(Long id);
    List<UserEntity> getAll();
}
