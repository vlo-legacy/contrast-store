package vn.f19.contrast.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CurrentUserDto {
    private String id;
    private String username;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String storeId;
    private LocalDate birthDate;
}
