package com.example.myProject.domain.global.exception;

import com.example.myProject.domain.member.DuplicateUsernameException;
import com.example.myProject.domain.post.PostNotFoundException;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice  // ← 모든 Controller에 적용
public class GlobalExceptionHandler {
// 역할: { 자바 예외 객체 -> JSON 형식의 응답 바디 + HTTP 상태 코드 (500) } 변환

    @ExceptionHandler(IllegalArgumentException.class)  // <- 어떤 예외를 처리할지 지정
    // .class: 하단부 참조
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException e) { // 예외를 HTTP 응답으로 변환
        // ResponseEntity: Spring에서 제공하는 HTTP 응답을 나타내는 클래스이며, HTTP 상태 코드, 헤더, 바디로 이루어져 있음
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)  // 500 상태 코드
                .body(new ErrorResponse(e.getMessage()));  // 응답 본문에 ErrorResponse 객체 저장
    }

    @ExceptionHandler(PostNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlePostNotFoundException(PostNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)  // 404 상태 코드
                .body(new ErrorResponse(e.getMessage()));
    }

    @ExceptionHandler(DuplicateUsernameException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateUsernameException(DuplicateUsernameException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT)  // 409 상태 코드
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
* ~.class: ~ 클래스가 어떻게 생겼는지 정의하고 있는 '메타 데이터(설계도) 객체
* 어노테이션은 컴파일 타임에 처리되므로, 어노테이션 어트리뷰트로 컴파일 타임 상수 혹은 클래스 정보 자체(.class)를 필요로 함
* .class는 타입을 객체화(reify)해서 런타임에 접근 가능하도록 만드는 메커니즘
*
┌─────────────────────────────────────────────┐
│        ResponseEntity<ErrorResponse>        │
├─────────────────────────────────────────────┤
│                                             │
│  ┌─ HTTP Status (상태 코드)                   │
│  │  └─→ INTERNAL_SERVER_ERROR (500)         │
│  │                                          │
│  ├─ Headers (응답 헤더)                       │
│  │  └─→ Content-Type: application/json      │
│  │                                          │
│  └─ Body (응답 본문)                          │
│     └─→ ErrorResponse 객체                   │
│        { "message": "예외 메시지" }           │
│                                             │
└─────────────────────────────────────────────┘
                      ↓
         HTTP 응답으로 클라이언트에 전송
*
*/