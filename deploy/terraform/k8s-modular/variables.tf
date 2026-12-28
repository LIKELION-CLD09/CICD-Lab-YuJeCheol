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

variable "db_password" {
  type        = string
  description = "MySQL 애플리케이션 접속 비밀번호"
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