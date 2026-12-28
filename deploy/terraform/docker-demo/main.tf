terraform {
  required_version = ">= 1.5.0"

  required_providers {
    docker = {
      source  = "kreuzwerker/docker"
      version = "~> 3.0.2"
    }
  }
}

# Windows Docker Desktop은 Named Pipe 경로를 명시해야 안정적으로 연결됩니다.
provider "docker" {
  host = "npipe:////./pipe/docker_engine"
}

# 1. 전용 Docker 네트워크 생성
resource "docker_network" "lab_net" {
  name = "tf-docker-demo-net"
}

# 2. Nginx 이미지 풀(Pull)
resource "docker_image" "nginx" {
  name         = "nginx:1.27-alpine"
  keep_locally = true
}

# 3. Nginx 컨테이너 실행
resource "docker_container" "web" {
  name  = "tf-nginx-demo"
  image = docker_image.nginx.image_id

  ports {
    internal = 80
    external = 8089
  }

  networks_advanced {
    name = docker_network.lab_net.name
  }
}

output "container_id" {
  description = "생성된 Nginx 컨테이너 ID"
  value       = docker_container.web.id
}

output "service_url" {
  description = "브라우저 접속 주소"
  value       = "http://localhost:8089"
}