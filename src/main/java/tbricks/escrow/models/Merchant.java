package tbricks.escrow.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import tbricks.escrow.enums.BusinessType;

import java.io.Serializable;
import java.util.Collection;
import java.util.Date;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "merchants")
@Data
public class Merchant  extends BaseEscModel implements UserDetails,Serializable {
    @Column()
    private String merchantKey;

    @Column
    private String merchantSecret;

    @Column
    private String businessName;

    @Column
    private BusinessType businessType;

    @Column
    private String countryCode;

    @Column
    private String primaryMobileNumber;

    @Column
    private String secondaryMobileNumber;

    @Column
    private String registrationNumber;

    @Column
    private Boolean isActive;

    @Column
    private Date lastLogin;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of();
    }

    @Override
    public @Nullable String getPassword() {
        return "";
    }

    @Override
    public String getUsername() {
        return "";
    }
}
