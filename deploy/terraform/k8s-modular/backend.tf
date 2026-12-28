terraform {
  backend "s3" {
    bucket = "terraform-state"
    key    = "k8s-app/terraform.tfstate"
    region = "ap-northeast-2"

    # 실제 AWS S3 대신 로컬 MinIO로 연결 (Terraform 1.6+ 표준 문법)
    endpoints = {
      s3 = "http://localhost:9000"
    }

    # 로컬 MinIO 호환 옵션 (AWS 계정/메타데이터 검증 건너뛰기 + Path-Style 활성화)
    skip_credentials_validation = true
    skip_metadata_api_check     = true
    skip_region_validation      = true
    skip_requesting_account_id  = true
    use_path_style              = true
  }
}