package kh.edu.istad.platform.iam.application;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "permissions")
@Builder
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String permission;

    private String description;

    @JsonIgnore
    @ManyToMany(mappedBy = "permissions")
    private List<User> users;

    @JsonIgnore
    @ManyToMany(mappedBy = "permissions")
    private List<Role> roles;

}
