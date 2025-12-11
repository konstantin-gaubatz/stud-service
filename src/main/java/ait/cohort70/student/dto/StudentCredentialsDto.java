package ait.cohort70.student.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class StudentCredentialsDto {

    private Long id;
    private String name;
    private String password;
}
