variable "namespace" {
  type        = string
  description = "배포 대상 Kubernetes 네임스페이스"
}

variable "app_name" {
  type        = string
  description = "애플리케이션 이름"
  default     = "my-app"
}

variable "image" {
  type        = string
  description = "컨테이너 이미지"
  default     = "my-app:v1"
}

variable "replicas" {
  type        = number
  description = "Pod 복제본 개수"
  default     = 2
}

variable "app_version" {
  type        = string
  description = "애플리케이션 버전"
  default     = "v1"
}

variable "ingress_host" {
  type        = string
  description = "Ingress 도메인 호스트"
}

variable "db_url" {
  type        = string
  description = "MySQL JDBC 접속 URL"
  default     = "jdbc:mysql://host.minikube.internal:3306/reservation?serverTimezone=Asia/Seoul&characterEncoding=UTF-8"
}

variable "db_username" {
  type        = string
  description = "MySQL 접속 계정"
  default     = "reservation_app"
}

variable "seed_admin_email" {
  type        = string
  description = "초기 시드 관리자 이메일"
  default     = "admin@yion.com"
}

variable "java_tool_options" {
  type        = string
  description = "JVM 메모리 옵션"
  default     = "-Xms128m -Xmx256m"
}

variable "db_password" {
  type        = string
  description = "MySQL 비밀번호"
  sensitive   = true
}

variable "seed_admin_password" {
  type        = string
  description = "초기 시드 관리자 비밀번호"
  sensitive   = true
}

variable "seed_user_password" {
  type        = string
  description = "초기 시드 일반 사용자 비밀번호"
  sensitive   = true
}

variable "jwt_secret" {
  type        = string
  description = "JWT 서명 시크릿 키"
  sensitive   = true
}