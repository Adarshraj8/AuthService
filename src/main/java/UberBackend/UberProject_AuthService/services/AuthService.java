package UberBackend.UberProject_AuthService.services;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import UberBackend.UberProject_AuthService.dto.PassengerDto;
import UberBackend.UberProject_AuthService.dto.PassengerSignupRequestDto;
import UberBackend.UberProject_AuthService.repositories.PassengerRepository;
import UberBackend.UberProject_EntityService.models.Passenger;

@Service
public class AuthService {
   
	  private final PassengerRepository passengerRepository;
	  private final PasswordEncoder passwordEncoder;  // Changed to PasswordEncoder
  
		public AuthService(PassengerRepository passengerRepository,
				PasswordEncoder passwordEncoder) {
			  this.passengerRepository=passengerRepository;
			  this.passwordEncoder=passwordEncoder;
		}
		
	public PassengerDto signupPassenger(PassengerSignupRequestDto passengerSignupRequestDto) {
		
		Passenger passenger = Passenger.builder()
				.email(passengerSignupRequestDto.getEmail())
				.name(passengerSignupRequestDto.getName())
				.password(passwordEncoder.encode(passengerSignupRequestDto.getPassword()))
				.phoneNumber(passengerSignupRequestDto.getPhoneNumber())
				.build();
		Passenger newPassenger = passengerRepository.save(passenger);
		return PassengerDto.from(newPassenger);
		
	}
}
