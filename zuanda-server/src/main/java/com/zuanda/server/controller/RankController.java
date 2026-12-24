package com.zuanda.server.controller;

import com.zuanda.common.dto.RankDto;
import com.zuanda.server.service.RankService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ranks")
public class RankController {

    private final RankService service;

    public RankController(RankService service) {
        this.service = service;
    }

    @GetMapping
    public List<RankDto> getAll() {
        return service.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RankDto create(@RequestBody RankDto dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    public RankDto update(@PathVariable Long id, @RequestBody RankDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
