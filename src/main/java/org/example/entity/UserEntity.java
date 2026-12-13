package org.example.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "users")
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 200, updatable = true)
    private String name;

    @Column(name = "email", nullable = false, length = 200, unique = true, updatable = true)
    private String email;

    @Column(name = "age", nullable = false, length = 100, updatable = true)
    private int age;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public UserEntity() { }

    public UserEntity(String name, String email, int age) {
        this.name = name;
        this.email = email;
        this.age = age;
    }

    public Long getId() {
        return id;
    }

//    public void setId(Long id) {
//        this.id = id;
//    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public String toString() {
        return String.format("""
                User ID %d инфо:
                Имя: %s
                Возраст: %s
                Email: %s
                Время создания: %s
                """,getId(),getName(),getAge(),getEmail(),getCreatedAt());
    }

//    @Override
//    public boolean equals(Object obj) {
//        if (this == obj) return true;
//        if (!(obj instanceof UserEntity userEntity)) return false;
//        return Objects.equals(id, userEntity.id);
//    }
//
//    @Override
//    public int hashCode() {
//        return Objects.hashCode(id);
//    }

//    @Override
//    public boolean equals(Object obj) {
//        if (obj == null || getClass() != obj.getClass()) return false;
//
//        UserEntity userEntity = (UserEntity) obj;
//        return getId().equals(userEntity.getId());
//    }
//
//    @Override
//    public int hashCode() {
//        return getId().hashCode();
//    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof UserEntity userEntity)) return false;
        return id != null && id.equals(userEntity.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
