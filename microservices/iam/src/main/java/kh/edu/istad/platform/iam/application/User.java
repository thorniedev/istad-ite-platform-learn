package kh.edu.istad.platform.iam.application;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "users")
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String uuid;

    private String username;

    private String email;

    @JsonProperty("emailVerified")
    @JsonAlias({"emailVerified", "isEmailVerified"})
    private boolean emailVerified;

    private String familyName;

    private String givenName;

    private String gender;

    private String picture;

    private String cover;

    private LocalDate birthdate;

    private String phoneNumber;

    @JsonIgnore
    private String password;

    @JsonProperty("phoneNumberVerified")
    @JsonAlias({"phoneNumberVerified", "isPhoneNumberVerified"})
    private boolean phoneNumberVerified;

    @JsonProperty("isAccountNonExpired")
    @JsonAlias({"accountNonExpired", "isAccountNonExpired"})
    @Builder.Default
    private boolean isAccountNonExpired = true;

    @JsonProperty("isAccountNonLocked")
    @JsonAlias({"accountNonLocked", "isAccountNonLocked"})
    @Builder.Default
    private boolean isAccountNonLocked = true;

    @JsonProperty("isCredentialsNonExpired")
    @JsonAlias({"credentialsNonExpired", "isCredentialsNonExpired"})
    @Builder.Default
    private boolean isCredentialsNonExpired = true;

    @JsonProperty("isEnabled")
    @JsonAlias({"enabled", "isEnabled"})
    @Builder.Default
    private boolean isEnabled = true;

    @JsonIgnore
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "users_permissions",
            joinColumns = @JoinColumn(name = "user_id", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "permission_id", referencedColumnName = "id")
    )
    private Set<Permission> permissions;

    @JsonIgnore
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "users_roles",
            joinColumns = @JoinColumn(name = "user_id", referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name = "role_id", referencedColumnName = "id")
    )
    private Set<Role> roles;

}
