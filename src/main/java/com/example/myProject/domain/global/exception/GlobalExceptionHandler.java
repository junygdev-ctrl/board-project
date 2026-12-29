package com.example.myProject.domain.global.exception;

import com.example.myProject.domain.auth.exception.InvalidRefreshTokenException;
import com.example.myProject.domain.member.exception.DuplicateUsernameException;
import com.example.myProject.domain.member.exception.MemberNotFoundException;
import com.example.myProject.domain.post.exception.PostAccessDeniedException;
import com.example.myProject.domain.post.exception.PostNotFoundException;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice  // ← 모든 Controller에 적용
public class GlobalExceptionHandler {
    @ExceptionHandler(IllegalArgumentException.class)  // <- 어떤 예외를 처리할지 지정
    // .class: 하단부 참조
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException e) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)  // 500 상태 코드
                .body(new ErrorResponse(e.getMessage()));  // 응답 본문에 ErrorResponse 객체 저장
    }

    @ExceptionHandler(PostNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlePostNotFoundException(PostNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)  // 404 상태 코드
                .body(new ErrorResponse(e.getMessage()));
    }

    @ExceptionHandler(MemberNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleMemberNotFoundException(MemberNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)  // 404 상태 코드
                .body(new ErrorResponse(e.getMessage()));
    }

    @ExceptionHandler(PostAccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handlePostAccessDeniedException(PostAccessDeniedException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)  // 403 상태 코드
                .body(new ErrorResponse(e.getMessage()));
    }

    @ExceptionHandler(DuplicateUsernameException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateUsernameException(DuplicateUsernameException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)  // 409 상태 코드
                .body(new ErrorResponse(e.getMessage()));
    }

    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRefreshTokenException(InvalidRefreshTokenException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)  // 401 상태 코드
                .body(new ErrorResponse(e.getMessage()));
    }

    // 따로 핸들러를 설정하지 않아도 스프링이 알아서 400 에러를 반환하지만, 일관적으로 에러 메시지를 출력하도록 따로 설정.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        // 검증 실패 항목 중 첫 번째 에러의 메시지(DTO 어노테이션의 message 값)를 응답에 담음
        String message = e.getBindingResult().getAllErrors().get(0).getDefaultMessage();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)  // 400 상태 코드
                .body(new ErrorResponse(message));
    }
}

@Getter
class ErrorResponse {
// HttpMessageConverter가 이 객체를 확인하여 JSON 포맷으로 변환
    private final String message;

    public ErrorResponse(String message) {
        this.message = message;
    }
}

/*
 * XxxException.class: 해당 타입의 메타데이터(설계도) 객체인 .Class 객체를 가리키는 클래스 리터럴
 * 어노테이션 속성값은 컴파일 시점에 클래스 파일에 그대로 기록되므로, 컴파일 타임 상수나 .class 같은 리터럴만 사용 가능
 * (참고: 제네릭은 소거되므로 List<String>.class는 사용 불가)
 */

/*
 * ResponseEntity<ErrorResponse>: 상태 코드, 헤더, 본문을 한 번에 담는 HTTP 응답 객체
 *
 * ResponseEntity<ErrorResponse>
 * ├─ HTTP Status (상태 코드)
 * │   └─ INTERNAL_SERVER_ERROR (500)
 * ├─ Headers (응답 헤더)
 * │   └─ Content-Type: 직접 지정이 없으면 Accept 헤더와 메시지 컨버터의 협상 결과
 * │                    (JSON 변환이 선택되면 application/json)
 * └─ Body (응답 본문)
 *     └─ ErrorResponse 객체
 *        { "message": "예외 메시지" }
 *
 *               ↓
 *   HTTP 응답으로 클라이언트에 전송
 */

// ResponseEntity.status(...).body(...): 상태 코드를 지정하고 본문을 담아 응답 객체를 생성하는 메서드 체이닝
// "상태 코드를 정하고, 본문을 채워서, 응답 객체를 만들어 달라"의 의미.