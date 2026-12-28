# deploy/

이 폴더는 배포 환경 설정과 인프라 매니페스트를 관리하는 공간입니다.

## 권장 구성 예시

- `nginx/`: Nginx 리버스 프록시 및 Blue-Green upstream 설정 파일
- `scripts/`: Blue-Green 자동 배포 및 헬스체크·롤백 스크립트 (PowerShell `.ps1` / Bash `.sh`)
- `docker/`: Blue-Green 구성을 위한 `docker-compose.yml` 파일
- `k8s/`: Minikube용 Kubernetes `Deployment`, `Service`, `Ingress`, Canary 및 Argo Rollouts `Rollout` YAML 매니페스트

실습 진행에 맞춰 하위 폴더를 자유롭게 정리해 커밋하세요.
