package tbricks.escrow.models;


import lombok.Data;
import jakarta.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "users")
@Data
public class User extends BaseEscModel implements Serializable {
    @Column(unique = true, nullable = false)
    private String username;

    @Column(unique = true)
    private String email;

    private String password;

    private boolean enabled = true;

    // Additional fields as needed
    private String firstName;
    private String lastName;

    // Constructors, getters, setters...
}