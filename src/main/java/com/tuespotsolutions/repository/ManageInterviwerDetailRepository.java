package com.tuespotsolutions.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.tuespotsolutions.entity.ManageInterviwerDetail;
@Repository
public interface ManageInterviwerDetailRepository extends JpaRepository<ManageInterviwerDetail, Long> {

}
