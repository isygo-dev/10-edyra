package eu.isygoit.ui.edyra.studio.views.students;

import eu.isygoit.dto.data.StudentDto;
import eu.isygoit.edyra.feign.pilot.StudentFacadeFeignService;
import feign.FeignException;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;

import java.io.IOException;

public final class StudentImageSupport {

    private StudentImageSupport() {
    }

    public static byte[] download(StudentFacadeFeignService studentService, String studentCode) throws IOException {
        if (studentService == null || !StringUtils.hasText(studentCode)) {
            return null;
        }
        try {
            ResponseEntity<StudentDto> studentResponse = studentService.findByCode(studentCode);
            if (studentResponse == null || !studentResponse.getStatusCode().is2xxSuccessful()
                    || studentResponse.getBody() == null || studentResponse.getBody().getId() == null) {
                return null;
            }
            ResponseEntity<Resource> imageResponse =
                    studentService.downloadImage(studentResponse.getBody().getId());
            if (imageResponse == null || !imageResponse.getStatusCode().is2xxSuccessful()
                    || imageResponse.getBody() == null) {
                return null;
            }
            byte[] bytes = imageResponse.getBody().getContentAsByteArray();
            return bytes.length == 0 ? null : bytes;
        } catch (FeignException failure) {
            if (failure.status() == 404) {
                return null;
            }
            throw failure;
        }
    }
}
