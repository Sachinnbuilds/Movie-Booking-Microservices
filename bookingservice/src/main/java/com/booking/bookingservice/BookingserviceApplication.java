package com.booking.bookingservice;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;
// Import this

@SpringBootApplication
@EnableFeignClients
@EnableScheduling
public class BookingserviceApplication {
	public static void main(String[] args) {
		SpringApplication.run(BookingserviceApplication.class, args);
	}
}