package com.zuanda.server.controller;

import com.zuanda.common.dto.ServicemanDto;
import com.zuanda.server.service.ServicemanService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/servicemen")
public class ServicemanController {

    private final ServicemanService service;

    public ServicemanController(ServicemanService service) {
        this.service = service;
    }

    @GetMapping
    public List<ServicemanDto> getAll() {
        return service.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServicemanDto create(@RequestBody ServicemanDto dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    public ServicemanDto update(@PathVariable Long id, @RequestBody ServicemanDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
