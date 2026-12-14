import com.getscol.feature.application.data.dto.request.ApplicationCreateRequestBodyDto
import com.getscol.feature.application.data.dto.request.IntakeRequestDto
import com.getscol.feature.application.domain.model.request.ApplicationCreateRequestBody
import com.getscol.feature.application.domain.model.request.IntakeRequest

fun ApplicationCreateRequestBody.toDto(): ApplicationCreateRequestBodyDto {
    return ApplicationCreateRequestBodyDto(
        universityId = universityId,
        courseId = courseId,
        intake = intake?.toDto()
    )
}

fun IntakeRequest.toDto(): IntakeRequestDto {
    return IntakeRequestDto(
        intakeMonth = intakeMonth,
        intakeYear = intakeYear
    )
}