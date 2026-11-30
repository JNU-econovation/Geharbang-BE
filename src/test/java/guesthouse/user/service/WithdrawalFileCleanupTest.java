package guesthouse.user.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;
import jakarta.persistence.EntityManager;

class WithdrawalFileCleanupTest {
    @TempDir Path root;
    @Test
    void queuesDistinctLocalUrlsAndIgnoresExternalOrUnsafePaths() {
        var em = mock(EntityManager.class);
        var service = new WithdrawalFileCleanup(em, root.toString(), root.toString());
        service.enqueueUrls(java.util.Arrays.asList("/images/application/123_7_photo.jpg",
                "/images/application/123_7_photo.jpg", "https://example.com/image.jpg", "/images/application/../secret", null));
        var captor = org.mockito.ArgumentCaptor.forClass(WithdrawalFileDeletion.class);
        verify(em).persist(captor.capture());
        assertThat(captor.getValue().getUrl()).isEqualTo("/images/application/123_7_photo.jpg");
    }
    @Test
    @SuppressWarnings("unchecked")
    void deletesQueuedFileButPreservesSymlinkTargetAndUnrelatedFiles() throws Exception {
        var em = mock(EntityManager.class);
        var query = mock(jakarta.persistence.TypedQuery.class);
        var metadata = mock(jakarta.persistence.metamodel.Metamodel.class);
        when(em.getMetamodel()).thenReturn(metadata);
        when(metadata.getEntities()).thenReturn(java.util.Set.of());
        when(em.createQuery(anyString(), eq(WithdrawalFileDeletion.class))).thenReturn(query);
        when(query.setMaxResults(anyInt())).thenReturn(query);
        var first = new WithdrawalFileDeletion("/images/application/123_1_photo.png");
        var second = new WithdrawalFileDeletion("/images/application/link.png");
        when(query.getResultList()).thenReturn(java.util.List.of(first, second));
        var own = java.nio.file.Files.writeString(root.resolve("123_1_photo.png"), "owned");
        var unrelated = java.nio.file.Files.writeString(root.resolve("123_2_photo.png"), "other");
        java.nio.file.Files.createSymbolicLink(root.resolve("link.png"), unrelated);
        new WithdrawalFileCleanup(em, root.toString(), root.toString()).cleanup();
        assertThat(own).doesNotExist();
        assertThat(unrelated).exists();
        assertThat(java.nio.file.Files.isSymbolicLink(root.resolve("link.png"))).isTrue();
        verify(em).remove(first);
    }
    @Test
    void restrictsTargetsToDirectLocalUploadFiles() {
        var service = new WithdrawalFileCleanup(mock(EntityManager.class), root.toString(), root.toString());
        assertThat(service.resolve("/images/application/123_4_file.png")).isEqualTo(root.resolve("123_4_file.png"));
        assertThat(service.resolve("/files/certifications/4_doc.pdf")).isEqualTo(root.resolve("4_doc.pdf"));
        for (String url : new String[]{"/images/application/../secret", "/images/application/%2e%2e%2fsecret",
                "/images/application/", "/images/application/..", "https://example.com/file", "/etc/passwd",
                "/images/application/a\\b", "/files/certifications/sub/file"}) {
            assertThat(service.resolve(url)).isNull();
        }
    }
}
