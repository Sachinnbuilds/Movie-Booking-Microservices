package com.booking.bookingservice.client;
import com.booking.bookingservice.dto.ShowDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

// name: Can be anything unique
// url: Point it exactly to where your Movie Catalog Service is running
@FeignClient(name = "movie-catalog-service", url = "http://localhost:8083")
public interface MovieCatalogClient {
    // This must match the exact mapping and path variable of the target service
    @GetMapping("/shows/{id}")
    ShowDTO getShowById(@PathVariable("id") Long id);
}