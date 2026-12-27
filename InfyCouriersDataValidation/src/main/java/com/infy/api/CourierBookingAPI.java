package com.infy.api;


import javax.validation.Valid;
import javax.validation.constraints.Max;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.infy.dto.BookingDTO;
import com.infy.exception.InfyCourierException;
import com.infy.service.BookingService;


@RestController
@RequestMapping("/infycourier")
@Validated
public class CourierBookingAPI {

	@Autowired
	private BookingService bookingService;

	@Autowired
	private Environment environment;


	@PostMapping("/courier")
	public ResponseEntity<String> bookCourier(@Valid @RequestBody BookingDTO bookingDTO) throws InfyCourierException {
		
		Integer bookingId = bookingService.bookCourier(bookingDTO);

		String message = environment.getProperty("API.BOOKING_SUCCESS");

		return  ResponseEntity.status(HttpStatus.CREATED).body(message+" : "+bookingId);


	}

	@GetMapping("/courier/{bookingId}")
	public ResponseEntity<BookingDTO> getCourierDetails(@PathVariable
		@Max(value = 99999,
			message = "{booking.invalid.bookingId}"
		)		
		Integer bookingId
	) throws InfyCourierException {

		BookingDTO bookingDTO = bookingService.getCourierDetail(bookingId);
		
		return ResponseEntity.ok(bookingDTO);

	}

}
