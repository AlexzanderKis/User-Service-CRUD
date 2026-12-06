package org.example.service;

import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;
import org.example.dao.UserDAO;
import org.example.entity.UserEntity;
import org.example.exception.UserNotFoundException;

import java.util.List;

public class UserServiceImpl implements UserService{

    private static final Logger log = LogManager.getLogger(UserServiceImpl.class);
//    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);
    private final UserDAO userDAO;

    public UserServiceImpl(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    // lazy validator
    private void validate(String name, String email, Integer age){
        if (name == null || name.isBlank()){
            throw new IllegalArgumentException("Имя не должно быть пустое");
        }

        if (email != null && !email.contains("@")){
            throw new IllegalArgumentException("email должен быть с знаком -> @");
        }

        if (age != null && age < 0){
            throw new IllegalArgumentException("Возраст < 0 не принят");
        }

        if (age == null){
            throw new IllegalArgumentException("Возраст не должен быть пустым");
        }
    }

    @Override
    public UserEntity create(String name, String email, Integer age) {
        validate(name, email, age);

        UserEntity userEntity = new UserEntity(name, email, age);
        return userDAO.save(userEntity);
    }

    @Override
    public UserEntity getById(Long id) {
        return userDAO.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }

    @Override
    public UserEntity update(Long id, String name, String email, Integer age) {
        validate(name, email, age);

        UserEntity existingUserEntity = userDAO.findById(id).orElseThrow(() -> new UserNotFoundException(id));
//        existUserEntity.setId(id);
        existingUserEntity.setName(name);
        existingUserEntity.setAge(age);
        existingUserEntity.setEmail(email);
        return userDAO.update(existingUserEntity);
    }

    @Override
    public void delete(Long id) {
        boolean deletedUserById = userDAO.deleteById(id);
        if (!deletedUserById){
            throw new UserNotFoundException(id);
        }
    }

    @Override
    public List<UserEntity> getAll() {
        return userDAO.findAll();
    }
}
