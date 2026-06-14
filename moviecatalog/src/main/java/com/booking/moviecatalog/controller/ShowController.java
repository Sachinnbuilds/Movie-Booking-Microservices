package com.booking.moviecatalog.controller;
import com.booking.moviecatalog.entity.Show;
import com.booking.moviecatalog.service.ShowService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/shows")
public class ShowController {
    private final ShowService showService;
    public ShowController(ShowService showService) {
        this.showService = showService;
    }
    @GetMapping("/{id}")
    public ResponseEntity<Show> getShowById(@PathVariable Long id) {
        Show show = showService.getShowById(id);
        return ResponseEntity.ok(show);
    }
}