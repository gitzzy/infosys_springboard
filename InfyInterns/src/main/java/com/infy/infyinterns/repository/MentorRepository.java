package com.infy.infyinterns.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.infy.infyinterns.entity.Mentor;
import java.util.List;


public interface MentorRepository extends JpaRepository<Mentor,Integer>
{
    // add methods if required

    List<Mentor> findByNumberOfProjectsMentored(Integer numberOfProjectsMentored);

    
    
}
