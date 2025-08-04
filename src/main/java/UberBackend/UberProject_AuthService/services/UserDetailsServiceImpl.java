package UberBackend.UberProject_AuthService.services;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import UberBackend.UberProject_AuthService.helpers.AuthPassengerDetails;
import UberBackend.UberProject_AuthService.repositories.PassengerRepository;
import UberBackend.UberProject_EntityService.models.Passenger;

//this class is responsible for loading the user in the form of userdetails object for auth
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

	@Autowired
	private  PassengerRepository passengerRepository;
	
	
	@Override
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		
     Optional<Passenger> passenger = passengerRepository.findPassengerByEmail(email);//email is unique identifier
		
     if(passenger.isPresent()) {
    	 return new AuthPassengerDetails(passenger.get());
     }
     else {
    	 throw new UsernameNotFoundException("Cannot found Passenger by given email");
     }
	}

}
