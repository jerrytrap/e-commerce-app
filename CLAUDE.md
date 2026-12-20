# 프로젝트 개요
온라인 쇼핑몰 서비스

## 기술 스택
- Spring Boot
- Kotlin
- MySQL
- JUnit 5

## 빌드/테스트 명령어
- `./gradlew bootRun` -- 개발 서버 실행
- `./gradlew test` -- 단위/통합 테스트 실행
- `./gradlew spotlessCheck` -- 코드 포맷 검사
- `./gradlew spotlessApply` -- 코드 포맷 자동 적용

## 코드 규칙
- 코드는 ktlint 스타일로 작성, Spotless로 검사한다.
- 각 도메인 패키지 안에는 해당 도메인의 Entity, Repository, Service, Controller를 함께 둔다. DTO는 도메인 패키지 하위 `dto/` 서브패키지에 둔다.
- DTO는 Kotlin data class로 작성, 요청 DTO에 jakarta.validation 어노테이션으로 검증한다. 어노테이션은 반드시 `@field:` 유즈사이트 타겟을 붙인다(생성자 파라미터 타겟에만 붙으면 검증이 적용되지 않음). 필수값이라도 누락된 JSON에서 역직렬화 에러(500) 대신 검증 에러(400)가 나도록 DTO 필드 타입은 nullable로 선언한다.
- 모든 비즈니스 예외는 ErrorCode enum + BusinessException 하나로 통일한다.
- Entity는 JPA가 프록시를 생성할 수 있도록 `build.gradle.kts`의 `allOpen` 설정(@Entity, @MappedSuperclass, @Embeddable)으로 open 처리한다. 변경 가능한 프로퍼티는 `var ... protected set`으로 선언한다(open 프로퍼티에는 `private set`을 쓸 수 없음).
- Lombok은 사용하지 않는다.

## 커밋, PR
- 한국어로 작성하고 `<prefix>: <내용>` 형식을 쓴다.
- prefix: feat, fix, refactor, test, docs, chore
- 제목은 50자 이내, 명사형으로 끝낸다.
- 한 커밋에는 한 가지 변경만 담는다.
- PR 리뷰 코멘트를 수정한 뒤에는 커밋만 올리지 말고, 수정한 리뷰 코멘트마다 어떤 커밋에서 어떻게 고쳤는지 답글을 단다.

## 브랜치
- 영어로 작성하고 `<prefix>/<기능>` 형식을 쓴다.
- prefix: feat, fix, refactor, test, docs, chore
