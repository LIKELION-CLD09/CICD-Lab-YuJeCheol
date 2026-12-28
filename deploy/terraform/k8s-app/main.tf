resource "kubernetes_namespace" "tf_lab" {
  metadata { name = "tf-lab" }
}

resource "kubernetes_config_map" "app_config" {
  metadata {
    name      = "my-app-config"
    namespace = kubernetes_namespace.tf_lab.metadata[0].name
  }
  data = {
    APP_VERSION       = "v1"
    APP_COLOR         = "blue"
    APP_ENV           = "terraform-local"
    DB_URL            = "jdbc:mysql://host.minikube.internal:3306/reservation?serverTimezone=Asia/Seoul&characterEncoding=UTF-8"
    DB_USERNAME       = "reservation_app"
    JPA_DDL_AUTO      = "update"
    SEED_ADMIN_EMAIL  = "admin@yion.com"
    JAVA_TOOL_OPTIONS = "-Xms128m -Xmx256m"
  }
}

resource "kubernetes_secret" "app_secret" {
  metadata {
    name      = "app-secret"
    namespace = kubernetes_namespace.tf_lab.metadata[0].name
  }
  data = {
    DB_PASSWORD         = var.db_password
    SEED_ADMIN_PASSWORD = var.seed_admin_password
    SEED_USER_PASSWORD  = var.seed_user_password
    JWT_SECRET          = var.jwt_secret
  }
}

resource "kubernetes_deployment" "my_app" {
  metadata {
    name      = "my-app"
    namespace = kubernetes_namespace.tf_lab.metadata[0].name
    labels    = { app = "my-app", managed_by = "terraform" }
  }
  spec {
    replicas = 2
    selector { match_labels = { app = "my-app" } }
    template {
      metadata { labels = { app = "my-app" } }
      spec {
        container {
          name              = "my-app"
          image             = "my-app:v1"
          image_pull_policy = "IfNotPresent"
          port { container_port = 8080 }
          env_from {
            config_map_ref { name = kubernetes_config_map.app_config.metadata[0].name }
          }
          env_from {
            secret_ref { name = kubernetes_secret.app_secret.metadata[0].name }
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

resource "kubernetes_service" "my_app_svc" {
  metadata {
    name      = "my-app-svc"
    namespace = kubernetes_namespace.tf_lab.metadata[0].name
  }
  spec {
    type     = "ClusterIP"
    selector = { app = "my-app" }
    port {
      name        = "http"
      port        = 80
      target_port = 8080
    }
  }
}

resource "kubernetes_ingress_v1" "my_app_ingress" {
  metadata {
    name      = "my-app-ingress"
    namespace = kubernetes_namespace.tf_lab.metadata[0].name
  }
  spec {
    ingress_class_name = "nginx"
    rule {
      host = "tf.localhost"
      http {
        path {
          path      = "/"
          path_type = "Prefix"
          backend {
            service {
              name = kubernetes_service.my_app_svc.metadata[0].name
              port { number = 80 }
            }
          }
        }
      }
    }
  }
}