package guesthouse.user.service;

import jakarta.persistence.*;

@Entity
@Table(name = "withdrawal_file_deletion")
public class WithdrawalFileDeletion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 2048)
    private String url;
    protected WithdrawalFileDeletion() {}
    public WithdrawalFileDeletion(String url) { this.url = url; }
    public Long getId() { return id; }
    public String getUrl() { return url; }
}
