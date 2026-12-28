# app/

이 폴더는 기존 Spring Boot 프로젝트(`Proj-Part2-YuJeCheol`)를 이식하는 공간입니다.

## 이식 방법

1. 기존 `Proj-Part2-YuJeCheol` 프로젝트의 파일들을 이 `app/` 폴더 안으로 복사합니다.
2. **주의**: 기존 프로젝트 내부의 숨김 폴더 `.git`은 **반드시 제외**하고 복사하세요. (이 저장소 자체의 Git 이력과 충돌할 수 있습니다.)
3. `app/build.gradle`(또는 `pom.xml`), `app/src/`, `app/Dockerfile` 등이 이 폴더 바로 아래에 위치하도록 정리한 뒤 커밋·푸시합니다.
4. DB 비밀번호나 시크릿 키가 담긴 `.env` 파일은 Git에 커밋하지 말고 `.env.example`만 포함하세요.
