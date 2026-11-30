package guesthouse.user.service;

import jakarta.persistence.*;

/**
 * 탈퇴·AI 대화 삭제가 커밋된 뒤 정리할 파일 URL을 보관한다. 파일 삭제가 끝나면 큐 레코드도 제거한다.
 */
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
