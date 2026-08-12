package com.tech.project.talkmate_ai.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tech.project.talkmate_ai.entity.User;

public interface UserRepository extends JpaRepository<User,Long>{
    
}
