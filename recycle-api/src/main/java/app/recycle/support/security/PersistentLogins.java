package app.recycle.support.security;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

/**
 * Spring Security - Remember me 기능을 위한 엔티티
 */
@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class PersistentLogins {

    @Id
    private String series;

    private String username;

    private String token;

    private Date lastUsed;
}
