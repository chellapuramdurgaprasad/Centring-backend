package com.centring.master.repository;

import com.centring.master.entity.State;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StateRepository extends JpaRepository<State, Long> {
    List<State> findAllByOrderByStateNameAsc();
}