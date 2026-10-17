package ar.edu.utn.frba.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String tokenId;
    @Column(nullable = false)
    private String username;
    @Column(nullable = false)
    private Instant expiraEn;
    @Column(nullable = false)
    private boolean revocado;

    protected RefreshToken() { }

    public RefreshToken(String tokenId, String username, Instant expiraEn) {
        this.tokenId = tokenId;
        this.username = username;
        this.expiraEn = expiraEn;
    }

    public String getTokenId() { return tokenId; }
    public String getUsername() { return username; }
    public Instant getExpiraEn() { return expiraEn; }
    public boolean isRevocado() { return revocado; }
    public void revocar() { this.revocado = true; }
}
