package com.tecnocampus.stickercollectionapp.util;

import com.tecnocampus.stickercollectionapp.application.exceptions.NotFoundException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

@Component
public class ServiceHelper {

    public ServiceHelper() {
    }

    public <T,ID> T findEntityOrThrow(ID id, JpaRepository<T, ID> repository, String name) throws NotFoundException {
        return repository.findById(id).orElseThrow(() -> new NotFoundException(name +" not found"));
    }
}
