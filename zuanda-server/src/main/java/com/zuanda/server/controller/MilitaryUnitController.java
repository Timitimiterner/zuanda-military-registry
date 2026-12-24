package com.zuanda.server.controller;

import com.zuanda.common.dto.MilitaryUnitDto;
import com.zuanda.server.service.MilitaryUnitService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/units")
public class MilitaryUnitController {

    private final MilitaryUnitService service;

    public MilitaryUnitController(MilitaryUnitService service) {
        this.service = service;
    }

    @GetMapping
    public List<MilitaryUnitDto> getAll() {
        return service.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MilitaryUnitDto create(@RequestBody MilitaryUnitDto dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    public MilitaryUnitDto update(@PathVariable Long id, @RequestBody MilitaryUnitDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
