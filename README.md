# DevOps-Lab-YuJeCheol

멋쟁이사자처럼 클라우드 9기 **유제철** 교육생의 DevOps 무중단 배포 및 쿠버네티스 실습 저장소입니다.

## 디렉터리 구조

```text
DevOps-Lab-YuJeCheol/
├── app/       # 기존 Spring Boot 프로젝트(Proj-Part2-YuJeCheol) 이식 영역
├── deploy/    # Nginx 설정, 배포 자동화 스크립트, Kubernetes / Argo Rollouts YAML
├── .gitignore
└── README.md
```

## 시작 가이드

1. 이 저장소를 로컬로 `git clone` 합니다.
2. 기존 Spring Boot 프로젝트(`Proj-Part2-YuJeCheol`)의 소스 코드를 `.git` 폴더를 제외하고 `app/` 폴더 안에 복사합니다.
3. Nginx 설정, Docker Compose, 배포 스크립트, Kubernetes 매니페스트는 `deploy/` 폴더에서 관리합니다.
4. 저장소의 Issues 탭에 등록된 1주차 일일 실습 체크리스트를 진행하며 완료 항목을 체크하고 이슈를 마감합니다.
