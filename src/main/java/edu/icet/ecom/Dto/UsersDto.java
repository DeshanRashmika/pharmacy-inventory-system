package edu.icet.ecom.Dto;
import lombok.*;
import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@ToString
@Getter
@Setter

public class UsersDto {
    private int userId;
    private String userName;
    private String password;
    private String role;
    private LocalDate createdAt;

}
