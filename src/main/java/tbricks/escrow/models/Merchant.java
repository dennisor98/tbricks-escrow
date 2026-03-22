package tbricks.escrow.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import tbricks.escrow.enums.BusinessType;

import java.io.Serializable;
import java.util.Date;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "merchants")
@Data
public class Merchant  extends BaseEscModel implements Serializable {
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

}
