terraform {
  required_version = ">= 1.6.0"

  required_providers {
    helm = {
      source  = "hashicorp/helm"
      version = "~> 2.13"
    }
  }
}

# Helm Provider도 로컬 Minikube kubeconfig를 그대로 사용합니다.
provider "helm" {
  kubernetes {
    config_path    = "~/.kube/config"
    config_context = "minikube"
  }
}

# 1. 클러스터 상태 메트릭을 수집하는 kube-state-metrics 설치
resource "helm_release" "kube_state_metrics" {
  name             = "kube-state-metrics"
  repository       = "https://prometheus-community.github.io/helm-charts"
  chart            = "kube-state-metrics"
  version          = "5.25.1"
  namespace        = "observability"
  create_namespace = true
  timeout          = 600

  set {
    name  = "resources.requests.cpu"
    value = "50m"
  }

  set {
    name  = "resources.requests.memory"
    value = "64Mi"
  }
}

# 2. 시각화 대시보드 Grafana 설치 (경량 설정)
resource "helm_release" "grafana" {
  name             = "grafana"
  repository       = "https://grafana.github.io/helm-charts"
  chart            = "grafana"
  version          = "8.4.5"
  namespace        = "observability"
  create_namespace = true
  timeout          = 600

  # 학습용 고정 관리자 비밀번호 설정 (실무에서는 변수/시크릿 매니저 사용)
  set_sensitive {
    name  = "adminPassword"
    value = "grafana1234"
  }

  set {
    name  = "resources.requests.cpu"
    value = "100m"
  }

  set {
    name  = "resources.requests.memory"
    value = "128Mi"
  }

  set {
    name  = "persistence.enabled"
    value = "false"
  }
}

output "grafana_port_forward_cmd" {
  description = "Grafana 웹 대시보드 포트포워딩 명령어"
  value       = "kubectl port-forward svc/grafana 3000:80 -n observability"
}