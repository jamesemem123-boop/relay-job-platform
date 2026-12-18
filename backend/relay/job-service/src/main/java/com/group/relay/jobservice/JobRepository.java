package com.group.relay.jobservice;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByRecruiterIdOrderByCreatedAtDesc(Long recruiterId);

    // An empty text parameter means "do not filter on this".
    @Query("""
            select j from Job j
            where j.status = :status
              and (:keyword = '' or lower(j.title) like concat('%', :keyword, '%')
                   or lower(j.company) like concat('%', :keyword, '%')
                   or lower(j.description) like concat('%', :keyword, '%'))
              and (:location = '' or lower(j.location) like concat('%', :location, '%'))
              and (:skill = '' or lower(j.skills) like concat('%', :skill, '%'))
              and j.experienceYears <= :maxExperience
              and j.salary >= :minSalary
            """)
    Page<Job> search(@Param("status") JobStatus status,
                     @Param("keyword") String keyword,
                     @Param("location") String location,
                     @Param("skill") String skill,
                     @Param("maxExperience") int maxExperience,
                     @Param("minSalary") long minSalary,
                     Pageable pageable);
}
