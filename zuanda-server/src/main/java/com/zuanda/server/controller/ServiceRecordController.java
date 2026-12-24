package com.zuanda.server.controller;

import com.zuanda.common.dto.ServiceRecordDto;
import com.zuanda.server.service.ServiceRecordService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/records")
public class ServiceRecordController {

    private final ServiceRecordService service;

    public ServiceRecordController(ServiceRecordService service) {
        this.service = service;
    }

    @GetMapping
    public List<ServiceRecordDto> getAll() {
        return service.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ServiceRecordDto create(@RequestBody ServiceRecordDto dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    public ServiceRecordDto update(@PathVariable Long id, @RequestBody ServiceRecordDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
