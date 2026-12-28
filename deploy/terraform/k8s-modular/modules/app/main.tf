resource "kubernetes_namespace" "this" {
  metadata { name = var.namespace }
}

resource "kubernetes_config_map" "this" {
  metadata {
    name      = "${var.app_name}-config"
    namespace = kubernetes_namespace.this.metadata[0].name
  }
  data = {
    APP_VERSION       = var.app_version
    APP_ENV           = var.namespace
    DB_URL            = var.db_url
    DB_USERNAME       = var.db_username
    JPA_DDL_AUTO      = "update"
    SEED_ADMIN_EMAIL  = var.seed_admin_email
    JAVA_TOOL_OPTIONS = var.java_tool_options
  }
}

resource "kubernetes_secret" "this" {
  metadata {
    name      = "${var.app_name}-secret"
    namespace = kubernetes_namespace.this.metadata[0].name
  }
  data = {
    DB_PASSWORD         = var.db_password
    SEED_ADMIN_PASSWORD = var.seed_admin_password
    SEED_USER_PASSWORD  = var.seed_user_password
    JWT_SECRET          = var.jwt_secret
  }
}

resource "kubernetes_deployment" "this" {
  metadata {
    name      = var.app_name
    namespace = kubernetes_namespace.this.metadata[0].name
    labels    = { app = var.app_name, managed_by = "terraform-module" }
  }
  spec {
    replicas = var.replicas
    selector { match_labels = { app = var.app_name } }
    template {
      metadata { labels = { app = var.app_name } }
      spec {
        container {
          name              = var.app_name
          image             = var.image
          image_pull_policy = "IfNotPresent"
          port { container_port = 8080 }
          env_from {
            config_map_ref { name = kubernetes_config_map.this.metadata[0].name }
          }
          env_from {
            secret_ref { name = kubernetes_secret.this.metadata[0].name }
          }
          readiness_probe {
            http_get {
              path = "/actuator/health"
              port = 8080
            }
            initial_delay_seconds = 15
            period_seconds        = 5
          }
        }
      }
    }
  }
}

resource "kubernetes_service" "this" {
  metadata {
    name      = "${var.app_name}-svc"
    namespace = kubernetes_namespace.this.metadata[0].name
  }
  spec {
    type     = "ClusterIP"
    selector = { app = var.app_name }
    port {
      port        = 80
      target_port = 8080
    }
  }
}

resource "kubernetes_ingress_v1" "this" {
  metadata {
    name      = "${var.app_name}-ingress"
    namespace = kubernetes_namespace.this.metadata[0].name
  }
  spec {
    ingress_class_name = "nginx"
    rule {
      host = var.ingress_host
      http {
        path {
          path      = "/"
          path_type = "Prefix"
          backend {
            service {
              name = kubernetes_service.this.metadata[0].name
              port { number = 80 }
            }
          }
        }
      }
    }
  }
}