package UberBackend.UberProject_AuthService.dto;


import java.util.Date;

import UberBackend.UberProject_EntityService.models.Passenger;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PassengerDto {

	private String id;
	private String name;
	private String email;
	private String password;    //encrypted pass
	private String phoneNumber;
	private Date createdAt;
	
	public static PassengerDto from(Passenger p) {
		return  PassengerDto.builder()
				.id(p.getId().toString())
				.name(p.getName())
				.email(p.getEmail())
				.password(p.getPassword())
				.phoneNumber(p.getPhoneNumber())
				.createdAt(p.getCreateAt())
				.build();
		
						
	}
}
