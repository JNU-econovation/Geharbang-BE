package guesthouse.user.service;

import jakarta.persistence.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.annotation.EnableScheduling;
import java.nio.file.*;
import java.util.*;

/** 탈퇴·대화 삭제와 함께 저장한 작업을 커밋 후 처리한다. 공유 파일과 안전하지 않은 경로는 보존한다. */
@Service
@EnableScheduling
@Slf4j
public class WithdrawalFileCleanup {
    private final EntityManager em;
    private final Path images;
    private final Path certificates;

    public WithdrawalFileCleanup(EntityManager em, @Value("${image.directory.path}") String images,
                                 @Value("${certificate.directory.path}") String certificates) {
        this.em = em;
        this.images = Path.of(images).toAbsolutePath().normalize();
        this.certificates = Path.of(certificates).toAbsolutePath().normalize();
    }

    public void enqueue(Long userId) {
        Set<String> urls = new HashSet<>();
        // All ordinary uploads contain the authenticated owner ID, including drafts
        // that were uploaded but never attached to a DB record.
        if (Files.isDirectory(images)) {
            try (var files = Files.list(images)) {
                files.filter(path -> path.getFileName().toString().matches("[0-9]+_" + userId + "_.+"))
                        .forEach(path -> urls.add("/images/application/" + path.getFileName()));
            } catch (java.io.IOException e) {
                throw new IllegalStateException("Cannot enumerate withdrawal uploads", e);
            }
        }
        urls.addAll(em.createQuery("select c.fileUrl from Certificate c where c.userId = :uid", String.class)
                .setParameter("uid", userId).getResultList());
        if (Files.isDirectory(certificates)) {
            try (var files = Files.list(certificates)) {
                files.filter(path -> path.getFileName().toString().startsWith(userId + "_"))
                        .forEach(path -> urls.add("/files/certifications/" + path.getFileName()));
            } catch (java.io.IOException e) {
                throw new IllegalStateException("Cannot enumerate withdrawal certificates", e);
            }
        }
        enqueueUrls(urls);
    }

    /** 호출한 삭제 트랜잭션과 함께 확정해 롤백된 파일은 지우지 않는다. */
    public void enqueueUrls(Collection<String> urls) {
        for (String url : new HashSet<>(urls)) {
            if (resolve(url) != null) em.persist(new WithdrawalFileDeletion(url));
        }
    }

    @Scheduled(fixedDelayString = "${withdrawal.file-cleanup-delay-ms:60000}")
    @Transactional
    public void cleanup() {
        var tasks = em.createQuery("select t from WithdrawalFileDeletion t order by t.id", WithdrawalFileDeletion.class)
                .setMaxResults(100).getResultList();
        for (var task : tasks) {
            Path file = resolve(task.getUrl());
            if (file == null) { em.remove(task); continue; }
            try {
                if (isReferenced(task.getUrl())) { em.remove(task); continue; }
                // Refuse symlinks and directories. Only direct children of the
                // configured upload roots are eligible; no recursive deletion.
                if (Files.isSymbolicLink(file) || Files.isDirectory(file, LinkOption.NOFOLLOW_LINKS)) {
                    log.warn("Skipped unsafe withdrawal file task {}", task.getId());
                    em.remove(task);
                    continue;
                }
                Files.deleteIfExists(file);
                em.remove(task);
            } catch (java.io.IOException e) {
                log.warn("Withdrawal file deletion will retry, task {}", task.getId());
            }
        }
    }

    @Transactional(propagation = org.springframework.transaction.annotation.Propagation.REQUIRES_NEW)
    public void cleanupAfterCommit() {
        cleanup();
    }

    private boolean isReferenced(String url) {
        String name = url.substring(url.lastIndexOf('/') + 1);
        for (var entity : em.getMetamodel().getEntities()) {
            if (entity.getJavaType() == WithdrawalFileDeletion.class) continue;
            for (var attribute : entity.getAttributes()) {
                String property = attribute.getName();
                if (attribute.getJavaType() != String.class ||
                        !(property.toLowerCase(Locale.ROOT).endsWith("url") || property.equals("applicationSnapShot"))) continue;
                // Snapshot JSON and absolute URLs may also reference the file.
                var values = em.createQuery("select e." + property + " from " + entity.getName() + " e", String.class)
                        .getResultStream();
                try (values) {
                    if (values.anyMatch(value -> value != null && value.contains(name))) return true;
                }
            }
        }
        return false;
    }

    Path resolve(String url) {
        if (url == null) return null;
        Path root;
        String name;
        if (url.startsWith("/images/application/")) {
            root = images; name = url.substring("/images/application/".length());
        } else if (url.startsWith("/files/certifications/")) {
            root = certificates; name = url.substring("/files/certifications/".length());
        } else return null;
        if (name.isBlank() || name.contains("/") || name.contains("\\") || name.contains("%") || name.equals(".") || name.equals("..")) return null;
        Path target = root.resolve(name).normalize();
        return root.equals(target.getParent()) ? target : null;
    }
}
