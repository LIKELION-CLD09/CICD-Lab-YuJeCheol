variable "db_password" {
  type        = string
  description = "MySQL 애플리케이션 접속 비밀번호"
  sensitive   = true
}

variable "seed_admin_password" {
  type        = string
  description = "초기 시드 관리자 계정 비밀번호"
  sensitive   = true
}

variable "seed_user_password" {
  type        = string
  description = "초기 시드 일반 사용자 계정 비밀번호"
  sensitive   = true
}

variable "jwt_secret" {
  type        = string
  description = "JWT 서명용 시크릿 키 (최소 32바이트)"
  sensitive   = true
}