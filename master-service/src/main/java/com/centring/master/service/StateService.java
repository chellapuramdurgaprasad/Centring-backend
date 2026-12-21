package com.centring.master.service;


import com.centring.master.entity.State;
import com.centring.master.repository.StateRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StateService {

    private final StateRepository stateRepository;

    public StateService(StateRepository stateRepository) {
        this.stateRepository = stateRepository;
    }

    public List<State> getAllStates() {
        return stateRepository.findAllByOrderByStateNameAsc();
    }
}
