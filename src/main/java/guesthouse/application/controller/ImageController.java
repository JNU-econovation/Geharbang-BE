package guesthouse.application.controller;

import guesthouse.application.dto.response.ApplicationImageSaveResponse;
import guesthouse.application.dto.response.ImagesSaveResponse;
import guesthouse.application.service.ImageService;
import guesthouse.common.annotation.UserId;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 지원서 API의 입력을 받고 처리 결과를 HTTP 응답으로 반환한다.
 */
@RestController
@RequiredArgsConstructor
public class ImageController {

    private final ImageService imageService;

    @PostMapping("/api/v1/application/images")
    @io.swagger.v3.oas.annotations.Operation(summary = "이미지 한 장 업로드", description = "multipart의 image 파일을 전송한 뒤 반환된 imageUrl을 지원서·프로필·게시글에 사용합니다.")
    public ResponseEntity<ApplicationImageSaveResponse> saveApplicationImage(
            @RequestParam MultipartFile image,
            @UserId Long userId
    ) {
        String imageUrl = imageService.saveImage(image, userId);
        return ResponseEntity.ok(new ApplicationImageSaveResponse(imageUrl));
    }

    @PostMapping("/api/v1/images")
    @io.swagger.v3.oas.annotations.Operation(summary = "이미지 여러 장 업로드", description = "multipart의 images 필드를 반복하여 여러 파일을 전송합니다. 반환된 URL을 게시글에 사용합니다.")
    public ResponseEntity<ImagesSaveResponse> saveApplicationImages(
            @RequestParam List<MultipartFile> images,
            @UserId Long userId
    ) {
        List<String> imageUrls = imageService.saveImages(images, userId);
        return ResponseEntity.ok(new ImagesSaveResponse(imageUrls));
    }
}
